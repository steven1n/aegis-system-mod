package mil.usn.asm.coreMod

import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * coreMod 字节码注入的验证。
 *
 * 手写 `visitFrame`/`visitMaxs` 是这个模块最容易出错、而且**编译期完全查不出来**的
 * 部分——错了要到游戏真正加载那个类时才炸。所以这里不满足于"结构对不对"：合成一套
 * `net.minecraft.*` 桩类，把转换结果真正 `Class.forName` 加载进 JVM，
 * **让 JVM 自己的字节码校验器去验帧和栈深**，校验不过会直接抛 VerifyError。
 *
 * 桩类的 `maxStack` 刻意压到注入所需之下（Entity=1、TextureMap=0），这正是当初
 * 抓出"原 mod 未覆写 visitMaxs"那个隐患的用例，必须保持。
 *
 * 因为 MC 类型全部由桩类提供，本测试不依赖真实的 Minecraft 类。
 *
 * 由 `src/main` 里的 `CoreModSmokeTest.kt` 迁移而来，断言逐条保留。
 */
class CoreModTest {

    private val transformer = ASMClassTransformer()

    private fun transform(internalName: String, bytes: ByteArray): ByteArray =
        assertNotNull(
            transformer.transform(internalName, internalName.replace('/', '.'), bytes),
            "transform() 不应返回 null",
        )

    // ── EntityAttackEventVisitor ──────────────────────────────────────────

    @Test
    fun `attackEntityFrom 被注入 fireLivingAttackEvent`() {
        val methods = analyze(transform(ENTITY_SUB, entitySubclass())).methods

        assertTrue(
            methods["attackEntityFrom(L$DAMAGE_SOURCE;F)Z"]
                ?.any { it.startsWith("CALL mil/usn/asm/hooks/EntityAttackEventKt.fireLivingAttackEvent") } == true,
        )
        assertTrue(
            methods["attackEntityFrom(L$DAMAGE_SOURCE;F)Z"]
                ?.any { it.startsWith("CALL mil/usn/asm/hooks/EntityAttackEventKt.finishLivingAttackEvent") } == true,
            "每条原方法退出路径都必须关闭本次攻击调用链作用域",
        )
    }

    @Test
    fun `签名不匹配的方法不会被注入`() {
        val methods = analyze(transform(ENTITY_SUB, entitySubclass())).methods

        val overload = assertNotNull(methods["attackEntityFrom(I)Z"], "重载方法本身应仍存在")
        assertTrue(overload.isEmpty(), "重载但签名不同的方法不该被注入任何调用")
        assertTrue(
            methods["<init>()V"]?.none { it.contains("fireLivingAttackEvent") } == true,
            "构造函数不该被注入",
        )
    }

    // ── PlayerInstanceHookVisitor ─────────────────────────────────────────

    @Test
    fun `PlayerInstance 新增返回 playersWatchingChunk 的 hook 方法`() {
        val methods = analyze(transform(PLAYER_INSTANCE, playerInstanceStub())).methods
        val hook = methods["$getLoadingPlayersHookMethodName()Ljava/util/List;"]

        assertNotNull(hook, "应新增描述符为 ()Ljava/util/List; 的 hook 方法")
        assertTrue(
            hook.any { it == "FIELD $PLAYER_INSTANCE.playersWatchingChunk" },
            "hook 方法应读取私有字段 playersWatchingChunk",
        )
    }

    @Test
    fun `PlayerInstance addPlayer 被注入 playerInstanceAddPlayer`() {
        val methods = analyze(transform(PLAYER_INSTANCE, playerInstanceStub())).methods

        assertTrue(
            methods["addPlayer(L$PLAYER_MP;)V"]
                ?.any { it.startsWith("CALL mil/usn/asm/hooks/PlayerLoadChunkEventKt.playerInstanceAddPlayer") } == true,
        )
    }

    // ── PlayerManagerHookVisitor ──────────────────────────────────────────

    @Test
    fun `PlayerManager 新增的 hook 方法先查 watcher 再委托下去`() {
        val methods = analyze(transform(PLAYER_MANAGER, playerManagerStub())).methods
        val hook = methods["$getLoadingPlayersHookMethodName(II)Ljava/util/List;"]

        assertNotNull(hook, "应新增描述符为 (II)Ljava/util/List; 的 hook 方法")
        assertTrue(
            hook.any { it == "CALL $PLAYER_MANAGER.getOrCreateChunkWatcher(IIZ)L$PLAYER_INSTANCE;" },
            "应先调 getOrCreateChunkWatcher",
        )
        assertTrue(
            hook.any { it == "CALL $PLAYER_INSTANCE.$getLoadingPlayersHookMethodName()Ljava/util/List;" },
            "再委托给 PlayerInstance 的同名方法",
        )
    }

    // ── TextureMapHookVisitor ─────────────────────────────────────────────

    @Test
    fun `registerIcons 被注入 fireRegisterIconsEvent`() {
        val methods = analyze(transform(TEXTURE_MAP, textureMapStub())).methods

        assertTrue(
            methods["registerIcons()V"]
                ?.any { it.startsWith("CALL mil/usn/asm/hooks/TextureMapKt.fireRegisterIconsEvent") } == true,
        )
    }

    // ── JVM 校验器：手写 frame/maxs 是否真的合法 ──────────────────────────

    @Test
    fun `注入后的类全部通过 JVM 字节码校验`() {
        val entityOut = transform(ENTITY_SUB, entitySubclass())
        val piOut = transform(PLAYER_INSTANCE, playerInstanceStub())
        val pmOut = transform(PLAYER_MANAGER, playerManagerStub())
        val tmOut = transform(TEXTURE_MAP, textureMapStub())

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

        // Class.forName 触发链接 = 触发字节码校验。桩类的 maxStack 刻意偏小，
        // 若注入不抬高栈深上限，这里会抛 VerifyError: Operand stack overflow。
        for (name in listOf(ENTITY_SUB, PLAYER_INSTANCE, PLAYER_MANAGER, TEXTURE_MAP)) {
            val dotted = name.replace('/', '.')
            assertNotNull(Class.forName(dotted, true, loader), "$dotted 应通过校验并加载成功")
        }
    }

    // ── HooksKtVisitor：拿真实编译产物做替换 ──────────────────────────────

    @Test
    fun `HooksKt 的占位方法体被替换为对注入 hook 的调用`() {
        val bytes = assertNotNull(
            javaClass.classLoader.getResourceAsStream("mil/usn/asm/hooks/HooksKt.class")?.readBytes(),
            "读不到 HooksKt.class —— main 的编译产物应在测试类路径上",
        )

        val methods = analyze(
            assertNotNull(
                transformer.transform("mil/usn/asm/hooks/HooksKt", "mil.usn.asm.hooks.HooksKt", bytes),
            ),
        ).methods
        val target = methods["_getLoadingPlayersAt(L$PLAYER_MANAGER;II)Ljava/util/List;"]

        assertNotNull(target, "描述符必须与 HooksKtVisitor 的匹配串一致，否则注入静默失效")
        assertTrue(
            target.any { it == "CALL $PLAYER_MANAGER.$getLoadingPlayersHookMethodName(II)Ljava/util/List;" },
            "方法体应换成对注入 hook 的调用",
        )
        assertTrue(
            target.none { it.contains("IllegalStateException") },
            "原本的 throw 占位实现应被丢弃",
        )
        assertTrue(
            methods["getLoadingPlayersAt(L$PLAYER_MANAGER;II)Ljava/util/List;"]
                ?.any { it.contains("_getLoadingPlayersAt") } == true,
            "同文件的公开包装函数不该被动",
        )
    }

    @Test
    fun `无关的类原样通过 transformer`() {
        val original = emptyClass("some/unrelated/Thing")
        val out = assertNotNull(transformer.transform("some/unrelated/Thing", "some.unrelated.Thing", original))

        val ctor = assertNotNull(analyze(out).methods["<init>()V"], "构造函数应仍存在")
        assertTrue(ctor.none { it.contains("mil/usn/asm/hooks") }, "不该被注入任何 hooks 调用")
    }

    @Test
    fun `transform 对 null 输入返回 null`() {
        assertNull(transformer.transform("whatever", "whatever", null))
    }

    // ── Types 常量表 ──────────────────────────────────────────────────────

    @Test
    fun `开发环境下取 MCP 名而非 SRG 名`() {
        assertEquals("attackEntityFrom", Entity_attackEntityFrom)
        assertEquals("playersWatchingChunk", PlayerInstance_playersWatchingChunk)
    }

    @Test
    fun `hook 方法名是无法与原版或其他 mod 相撞的非法 Java 标识符`() {
        assertTrue(
            !Character.isJavaIdentifierStart(getLoadingPlayersHookMethodName[0]) ||
                getLoadingPlayersHookMethodName.any { !Character.isJavaIdentifierPart(it) },
        )
    }

    @Test
    fun `描述符与泛型签名拼装正确`() {
        assertEquals(
            "Ljava/util/List<+Lnet/minecraft/entity/player/EntityPlayerMP;>;",
            JavaList.parms("+$EntityPlayerMP"),
        )
        assertEquals(
            "(Lnet/minecraft/util/DamageSource;F)Z",
            "($DamageSource${Type.FLOAT_TYPE})${Type.BOOLEAN_TYPE}",
        )
    }
}

// ── 合成桩类 ──────────────────────────────────────────────────────────────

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

/**
 * 带 `attackEntityFrom(DamageSource, float): boolean` 的实体桩。
 * 方法体只 `return false`，**maxStack 刻意只有 1**（注入需要 3）。
 */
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
    // 签名不匹配的重载，用来验证不该被注入的不会被动到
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

/** `registerIcons()` 只有一条 RETURN，**maxStack 刻意为 0**（注入需要 1）。 */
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

// ── 字节码检查工具 ────────────────────────────────────────────────────────

/** 把每个方法体里的调用/字段访问/NEW 收集成可断言的字符串摘要。 */
private class MethodCollector : ClassVisitor(Opcodes.ASM5, null) {
    val methods = mutableMapOf<String, MutableList<String>>() // "name+desc" -> 指令摘要

    override fun visitMethod(
        access: Int, name: String?, desc: String?, signature: String?, exceptions: Array<out String>?,
    ): MethodVisitor {
        val insns = mutableListOf<String>()
        methods["$name$desc"] = insns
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
    ClassLoader(StubLoader::class.java.classLoader) {

    override fun findClass(name: String): Class<*> {
        val bytes = classes[name] ?: throw ClassNotFoundException(name)
        return defineClass(name, bytes, 0, bytes.size)
    }

    override fun loadClass(name: String, resolve: Boolean): Class<*> =
        if (classes.containsKey(name)) findLoadedClass(name) ?: findClass(name)
        else super.loadClass(name, resolve)
}
