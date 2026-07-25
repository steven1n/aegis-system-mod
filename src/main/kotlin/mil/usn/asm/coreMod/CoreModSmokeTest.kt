@file:JvmName("CoreModSmokeTest")

package mil.usn.asm.coreMod

import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type

/**
 * coreMod 字节码注入的最小化验证。
 *
 * 手写 `visitFrame`/`visitMaxs` 是这个模块最容易出错、而且**编译期完全查不出来**的
 * 部分——错了要到游戏真正加载那个类时才炸。所以这里不满足于"结构对不对"，而是
 * 合成一套 `net.minecraft.*` 桩类，把转换结果真正 `Class.forName` 加载进 JVM，
 * **让 JVM 自己的字节码校验器去验帧和栈深**。校验不过会直接抛 VerifyError。
 *
 * 因为 MC 类型全部由桩类提供，本测试不需要 Minecraft/Forge 在类路径上。
 *
 * 运行：
 * ```
 * java -cp build/classes/kotlin/main:<kotlin-stdlib>:<asm-debug-all> \
 *      mil.usn.asm.coreMod.CoreModSmokeTest
 * ```
 */

private var passed = 0
private var failed = 0

private fun check(name: String, condition: Boolean) {
    if (condition) {
        passed++
        println("[PASS] $name")
    } else {
        failed++
        println("[FAIL] $name")
    }
}

private fun <T> checkNoThrow(name: String, block: () -> T) {
    try {
        block()
        passed++
        println("[PASS] $name")
    } catch (t: Throwable) {
        failed++
        println("[FAIL] $name -> ${t::class.java.simpleName}: ${t.message}")
    }
}

// ── 合成桩类 ───────────────────────────────────────────────────────────────

private const val ENTITY = "net/minecraft/entity/Entity"
private const val ENTITY_SUB = "net/minecraft/entity/EntityZombie"
private const val DAMAGE_SOURCE = "net/minecraft/util/DamageSource"
private const val PLAYER_MP = "net/minecraft/entity/player/EntityPlayerMP"
private const val CHUNK_PAIR = "net/minecraft/world/ChunkCoordIntPair"
private const val PLAYER_MANAGER = "net/minecraft/server/management/PlayerManager"
private const val PLAYER_INSTANCE = "net/minecraft/server/management/PlayerManager\$PlayerInstance"
private const val TEXTURE_MAP = "net/minecraft/client/renderer/texture/TextureMap"

/** 空壳类：只有一个默认构造函数。 */
private fun emptyClass(internalName: String, superName: String = "java/lang/Object"): ByteArray {
    val cw = ClassWriter(0)
    cw.visit(Opcodes.V1_7, Opcodes.ACC_PUBLIC, internalName, null, superName, null)
    cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null).apply {
        visitCode()
        visitVarInsn(Opcodes.ALOAD, 0)
        visitMethodInsn(Opcodes.INVOKESPECIAL, superName, "<init>", "()V", false)
        visitInsn(Opcodes.RETURN)
        visitMaxs(1, 1)
        visitEnd()
    }
    return cw.toByteArray()
}

/** 带 `attackEntityFrom(DamageSource, float): boolean` 的实体桩，方法体只 `return false`。 */
private fun entitySubclass(): ByteArray {
    val cw = ClassWriter(0)
    cw.visit(Opcodes.V1_7, Opcodes.ACC_PUBLIC, ENTITY_SUB, null, ENTITY, null)
    cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null).apply {
        visitCode()
        visitVarInsn(Opcodes.ALOAD, 0)
        visitMethodInsn(Opcodes.INVOKESPECIAL, ENTITY, "<init>", "()V", false)
        visitInsn(Opcodes.RETURN)
        visitMaxs(1, 1)
        visitEnd()
    }
    cw.visitMethod(Opcodes.ACC_PUBLIC, "attackEntityFrom", "(L$DAMAGE_SOURCE;F)Z", null, null).apply {
        visitCode()
        visitInsn(Opcodes.ICONST_0)
        visitInsn(Opcodes.IRETURN)
        visitMaxs(1, 3)
        visitEnd()
    }
    // 一个签名不匹配的方法，用来验证不该被注入的不会被动到
    cw.visitMethod(Opcodes.ACC_PUBLIC, "attackEntityFrom", "(I)Z", null, null).apply {
        visitCode()
        visitInsn(Opcodes.ICONST_1)
        visitInsn(Opcodes.IRETURN)
        visitMaxs(1, 2)
        visitEnd()
    }
    return cw.toByteArray()
}

private fun playerInstanceStub(): ByteArray {
    val cw = ClassWriter(0)
    cw.visit(Opcodes.V1_7, Opcodes.ACC_PUBLIC, PLAYER_INSTANCE, null, "java/lang/Object", null)
    cw.visitField(Opcodes.ACC_PUBLIC, "playersWatchingChunk", "Ljava/util/List;", null, null).visitEnd()
    cw.visitField(Opcodes.ACC_PUBLIC, "chunkLocation", "L$CHUNK_PAIR;", null, null).visitEnd()
    cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null).apply {
        visitCode()
        visitVarInsn(Opcodes.ALOAD, 0)
        visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false)
        visitInsn(Opcodes.RETURN)
        visitMaxs(1, 1)
        visitEnd()
    }
    cw.visitMethod(Opcodes.ACC_PUBLIC, "addPlayer", "(L$PLAYER_MP;)V", null, null).apply {
        visitCode()
        visitInsn(Opcodes.RETURN)
        visitMaxs(2, 2)
        visitEnd()
    }
    return cw.toByteArray()
}

/** `registerIcons()` 只有一条 RETURN，maxStack=0 —— 专门用来验证注入会抬高栈深上限。 */
private fun textureMapStub(): ByteArray {
    val cw = ClassWriter(0)
    cw.visit(Opcodes.V1_7, Opcodes.ACC_PUBLIC, TEXTURE_MAP, null, "java/lang/Object", null)
    cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null).apply {
        visitCode()
        visitVarInsn(Opcodes.ALOAD, 0)
        visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false)
        visitInsn(Opcodes.RETURN)
        visitMaxs(1, 1)
        visitEnd()
    }
    cw.visitMethod(Opcodes.ACC_PUBLIC, "registerIcons", "()V", null, null).apply {
        visitCode()
        visitInsn(Opcodes.RETURN)
        visitMaxs(0, 1)
        visitEnd()
    }
    return cw.toByteArray()
}

private fun playerManagerStub(): ByteArray {
    val cw = ClassWriter(0)
    cw.visit(Opcodes.V1_7, Opcodes.ACC_PUBLIC, PLAYER_MANAGER, null, "java/lang/Object", null)
    cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null).apply {
        visitCode()
        visitVarInsn(Opcodes.ALOAD, 0)
        visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false)
        visitInsn(Opcodes.RETURN)
        visitMaxs(1, 1)
        visitEnd()
    }
    cw.visitMethod(
        Opcodes.ACC_PUBLIC, "getOrCreateChunkWatcher", "(IIZ)L$PLAYER_INSTANCE;", null, null,
    ).apply {
        visitCode()
        visitInsn(Opcodes.ACONST_NULL)
        visitInsn(Opcodes.ARETURN)
        visitMaxs(1, 4)
        visitEnd()
    }
    return cw.toByteArray()
}

// ── 字节码检查工具 ─────────────────────────────────────────────────────────

private class MethodCollector : ClassVisitor(Opcodes.ASM5, null) {
    val methods = mutableMapOf<String, MutableList<String>>() // "name+desc" -> 指令摘要
    override fun visitMethod(
        access: Int, name: String?, desc: String?, signature: String?, exceptions: Array<out String>?,
    ): MethodVisitor {
        val key = "$name$desc"
        val insns = mutableListOf<String>()
        methods[key] = insns
        return object : MethodVisitor(Opcodes.ASM5, null) {
            override fun visitMethodInsn(
                opcode: Int, owner: String?, name2: String?, desc2: String?, itf: Boolean,
            ) {
                insns += "CALL $owner.$name2$desc2"
            }
            override fun visitFieldInsn(opcode: Int, owner: String?, name2: String?, desc2: String?) {
                insns += "FIELD $owner.$name2"
            }
            override fun visitTypeInsn(opcode: Int, type: String?) {
                insns += "TYPE ${if (opcode == Opcodes.NEW) "NEW" else "?"} $type"
            }
        }
    }
}

private fun analyze(bytes: ByteArray): MethodCollector =
    MethodCollector().also { ClassReader(bytes).accept(it, 0) }

/** 定义合成类 + 转换结果的类加载器；加载即触发 JVM 校验。 */
private class StubLoader(private val classes: Map<String, ByteArray>) :
    ClassLoader(CoreModSmokeTestMarker::class.java.classLoader) {
    override fun findClass(name: String): Class<*> {
        val bytes = classes[name] ?: throw ClassNotFoundException(name)
        return defineClass(name, bytes, 0, bytes.size)
    }
    override fun loadClass(name: String, resolve: Boolean): Class<*> {
        if (classes.containsKey(name)) {
            return findLoadedClass(name) ?: findClass(name)
        }
        return super.loadClass(name, resolve)
    }
}

private class CoreModSmokeTestMarker

// ── 测试 ───────────────────────────────────────────────────────────────────

fun main() {
    println("=== coreMod 字节码注入烟雾测试 ===\n")
    val transformer = ASMClassTransformer()

    // ── 1. EntityAttackEventVisitor ────────────────────────────────────────
    val entityOut = transformer.transform(ENTITY_SUB, ENTITY_SUB.replace('/', '.'), entitySubclass())!!
    val entityMethods = analyze(entityOut)

    check(
        "attackEntityFrom(DamageSource,float) 被注入 fireLivingAttackEvent",
        entityMethods.methods["attackEntityFrom(L$DAMAGE_SOURCE;F)Z"]
            ?.any { it.startsWith("CALL mil/usn/asm/hooks/EntityAttackEventKt.fireLivingAttackEvent") } == true,
    )
    check(
        "签名不匹配的 attackEntityFrom(int) 未被注入",
        entityMethods.methods["attackEntityFrom(I)Z"]?.isEmpty() == true,
    )
    check(
        "构造函数未被注入",
        entityMethods.methods["<init>()V"]?.none { it.contains("fireLivingAttackEvent") } == true,
    )

    // ── 2. PlayerInstanceHookVisitor ───────────────────────────────────────
    val piOut = transformer.transform(PLAYER_INSTANCE, PLAYER_INSTANCE.replace('/', '.'), playerInstanceStub())!!
    val piMethods = analyze(piOut)

    check(
        "PlayerInstance 新增了 hook 方法且描述符为 ()Ljava/util/List;",
        piMethods.methods.containsKey("$getLoadingPlayersHookMethodName()Ljava/util/List;"),
    )
    check(
        "hook 方法读取 playersWatchingChunk 字段",
        piMethods.methods["$getLoadingPlayersHookMethodName()Ljava/util/List;"]
            ?.any { it == "FIELD $PLAYER_INSTANCE.playersWatchingChunk" } == true,
    )
    check(
        "addPlayer 被注入 playerInstanceAddPlayer",
        piMethods.methods["addPlayer(L$PLAYER_MP;)V"]
            ?.any { it.startsWith("CALL mil/usn/asm/hooks/PlayerLoadChunkEventKt.playerInstanceAddPlayer") } == true,
    )

    // ── 3. PlayerManagerHookVisitor ────────────────────────────────────────
    val pmOut = transformer.transform(PLAYER_MANAGER, PLAYER_MANAGER.replace('/', '.'), playerManagerStub())!!
    val pmMethods = analyze(pmOut)

    check(
        "PlayerManager 新增了 hook 方法且描述符为 (II)Ljava/util/List;",
        pmMethods.methods.containsKey("$getLoadingPlayersHookMethodName(II)Ljava/util/List;"),
    )
    val pmHook = pmMethods.methods["$getLoadingPlayersHookMethodName(II)Ljava/util/List;"].orEmpty()
    check(
        "hook 方法先调 getOrCreateChunkWatcher",
        pmHook.any { it == "CALL $PLAYER_MANAGER.getOrCreateChunkWatcher(IIZ)L$PLAYER_INSTANCE;" },
    )
    check(
        "hook 方法再委托给 PlayerInstance 的同名方法",
        pmHook.any { it == "CALL $PLAYER_INSTANCE.$getLoadingPlayersHookMethodName()Ljava/util/List;" },
    )

    // ── 4. TextureMapHookVisitor ───────────────────────────────────────────
    val tmOut = transformer.transform(TEXTURE_MAP, TEXTURE_MAP.replace('/', '.'), textureMapStub())!!
    val tmMethods = analyze(tmOut)

    check(
        "registerIcons 被注入 fireRegisterIconsEvent",
        tmMethods.methods["registerIcons()V"]
            ?.any { it.startsWith("CALL mil/usn/asm/hooks/TextureMapKt.fireRegisterIconsEvent") } == true,
    )

    // ── 5. JVM 校验器：手写 frame/maxs 是否真的合法 ────────────────────────
    // 桩类的 maxStack 都刻意压到注入所需之下（Entity=1、TextureMap=0），若注入不
    // 抬高栈深上限，这里会直接 VerifyError。
    val loader = StubLoader(
        mapOf(
            "net.minecraft.entity.Entity" to emptyClass(ENTITY),
            "net.minecraft.util.DamageSource" to emptyClass(DAMAGE_SOURCE),
            "net.minecraft.entity.player.EntityPlayerMP" to emptyClass(PLAYER_MP),
            "net.minecraft.world.ChunkCoordIntPair" to emptyClass(CHUNK_PAIR),
            ENTITY_SUB.replace('/', '.') to entityOut,
            PLAYER_INSTANCE.replace('/', '.') to piOut,
            PLAYER_MANAGER.replace('/', '.') to pmOut,
            TEXTURE_MAP.replace('/', '.') to tmOut,
        ),
    )
    checkNoThrow("注入后的 Entity 子类通过 JVM 字节码校验（帧/栈深正确）") {
        Class.forName(ENTITY_SUB.replace('/', '.'), true, loader)
    }
    checkNoThrow("注入后的 PlayerInstance 通过 JVM 字节码校验") {
        Class.forName(PLAYER_INSTANCE.replace('/', '.'), true, loader)
    }
    checkNoThrow("注入后的 PlayerManager 通过 JVM 字节码校验（含 F_NEW 手写帧）") {
        Class.forName(PLAYER_MANAGER.replace('/', '.'), true, loader)
    }
    checkNoThrow("注入后的 TextureMap 通过 JVM 字节码校验（原 maxStack=0）") {
        Class.forName(TEXTURE_MAP.replace('/', '.'), true, loader)
    }

    // ── 6. HooksKtVisitor：拿真实编译产物做替换 ────────────────────────────
    val hooksKtBytes = CoreModSmokeTestMarker::class.java.classLoader
        .getResourceAsStream("mil/usn/asm/hooks/HooksKt.class")?.readBytes()
    if (hooksKtBytes == null) {
        check("能读到 HooksKt.class（需先 compileKotlin）", false)
    } else {
        val hkOut = transformer.transform(
            "mil/usn/asm/hooks/HooksKt", "mil.usn.asm.hooks.HooksKt", hooksKtBytes,
        )!!
        val hkMethods = analyze(hkOut)
        val target = hkMethods.methods["_getLoadingPlayersAt(L$PLAYER_MANAGER;II)Ljava/util/List;"]

        check("_getLoadingPlayersAt 仍然存在（描述符匹配成功）", target != null)
        check(
            "方法体已换成对注入 hook 的调用",
            target?.any { it == "CALL $PLAYER_MANAGER.$getLoadingPlayersHookMethodName(II)Ljava/util/List;" } == true,
        )
        check(
            "原本的 throw IllegalStateException 占位实现已被丢弃",
            target?.none { it.contains("IllegalStateException") } == true,
        )
        check(
            "同文件的 getLoadingPlayersAt 包装函数未被动过",
            hkMethods.methods["getLoadingPlayersAt(L$PLAYER_MANAGER;II)Ljava/util/List;"]
                ?.any { it.contains("_getLoadingPlayersAt") } == true,
        )
    }

    // ── 7. Types 的 MCP/SRG 名切换 ─────────────────────────────────────────
    check(
        "开发环境（isSrgName=false）下取 MCP 名",
        Entity_attackEntityFrom == "attackEntityFrom" &&
            PlayerInstance_playersWatchingChunk == "playersWatchingChunk",
    )
    check(
        "hook 方法名是无法与原版/其他 mod 相撞的非法 Java 标识符",
        !Character.isJavaIdentifierStart(getLoadingPlayersHookMethodName[0]) ||
            getLoadingPlayersHookMethodName.any { !Character.isJavaIdentifierPart(it) },
    )
    check(
        "泛型签名拼装正确",
        JavaList.parms("+$EntityPlayerMP") ==
            "Ljava/util/List<+Lnet/minecraft/entity/player/EntityPlayerMP;>;",
    )
    check(
        "描述符由 Type 拼接得到的形状正确",
        "($DamageSource${Type.FLOAT_TYPE})${Type.BOOLEAN_TYPE}" == "(Lnet/minecraft/util/DamageSource;F)Z",
    )

    println("\n=== $passed 通过 / $failed 失败 ===")
    if (failed > 0) throw AssertionError("$failed 项验证失败")
}
