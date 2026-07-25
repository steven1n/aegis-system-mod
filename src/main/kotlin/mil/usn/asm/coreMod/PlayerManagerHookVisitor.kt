package mil.usn.asm.coreMod

import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.Label
import org.objectweb.asm.Opcodes

/**
 * 给 `PlayerManager` **新增**一个公开方法，把"查询区块观察者"能力提到 PlayerManager
 * 这一层（[PlayerInstanceHookVisitor] 负责更底下的那一层）。
 *
 * 注入的方法等价于：
 * ```java
 * public List <hook>(int chunkX, int chunkZ) {
 *     PlayerInstance watcher = this.getOrCreateChunkWatcher(chunkX, chunkZ, false);
 *     if (watcher == null) return null;      // 该区块无人观察
 *     return watcher.<hook>();
 * }
 * ```
 * 返回 null 而非空列表，由 Kotlin 侧的
 * [mil.usn.asm.hooks.getLoadingPlayersAt] 统一兜底成 `emptyList()`。
 */
class PlayerManagerHookVisitor(cv: ClassVisitor) : ClassVisitor(Opcodes.ASM5, cv) {

    override fun visitEnd() {
        val mv = super.visitMethod(
            Opcodes.ACC_PUBLIC,
            getLoadingPlayersHookMethodName,
            "(II)$JavaList",
            // 同 PlayerInstanceHookVisitor：原 mod 写的 Set 与描述符矛盾，改正为 List
            "(II)${JavaList.parms("+$EntityPlayerMP")}",
            null,
        )
        mv.visitCode()

        // this.getOrCreateChunkWatcher(chunkX, chunkZ, false)
        mv.visitVarInsn(Opcodes.ALOAD, 0)
        mv.visitVarInsn(Opcodes.ILOAD, 1)
        mv.visitVarInsn(Opcodes.ILOAD, 2)
        mv.visitInsn(Opcodes.ICONST_0)
        mv.visitMethodInsn(
            Opcodes.INVOKEVIRTUAL,
            PlayerManager.internalName,
            PlayerManager_getOrCreateChunkWatcher,
            "(II${org.objectweb.asm.Type.BOOLEAN_TYPE})$PlayerInstance",
            false,
        )

        // 为 null 直接把这个 null 返回出去
        mv.visitInsn(Opcodes.DUP)
        val nonNull = Label()
        mv.visitJumpInsn(Opcodes.IFNONNULL, nonNull)
        mv.visitInsn(Opcodes.ARETURN)

        // ClassWriter(0) 不自动算帧，这里必须手写：局部变量 this/int/int，栈上留着
        // 那个非 null 的 PlayerInstance
        mv.visitLabel(nonNull)
        mv.visitFrame(
            Opcodes.F_NEW,
            3,
            arrayOf(PlayerManager.internalName, Opcodes.INTEGER, Opcodes.INTEGER),
            1,
            arrayOf(PlayerInstance.internalName),
        )
        mv.visitMethodInsn(
            Opcodes.INVOKEVIRTUAL,
            PlayerInstance.internalName,
            getLoadingPlayersHookMethodName,
            "()$JavaList",
            false,
        )
        mv.visitInsn(Opcodes.ARETURN)
        mv.visitMaxs(4, 3)
        mv.visitEnd()

        logTransform("added PlayerManager $getLoadingPlayersHookMethodName")
        super.visitEnd()
    }
}
