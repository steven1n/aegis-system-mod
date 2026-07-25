package mil.usn.asm.coreMod

import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes

/**
 * 把 mod 自己的 [mil.usn.asm.hooks.HooksKt] 里那个占位方法 `_getLoadingPlayersAt`
 * **整个方法体换掉**，改为调用 [PlayerManagerHookVisitor] 注入到 `PlayerManager`
 * 上的钩子方法。
 *
 * 手法：先用 `super.visitMethod` 拿到 MethodVisitor 并写入自己的方法体，然后
 * `visitMethod` 返回 null —— ClassReader 见到 null 就不会再把原方法体（那句
 * `throw IllegalStateException("implement by core mod")`）发送过来，于是原实现被
 * 干净地丢弃。
 *
 * 这样做的意义：Kotlin 侧能以完全类型安全的普通函数调用这个能力，而"它其实是
 * 运行时注入的"这件事被封在这里。
 */
class HooksKtVisitor(cv: ClassVisitor) : ClassVisitor(Opcodes.ASM5, cv) {

    override fun visitMethod(
        access: Int,
        name: String?,
        desc: String?,
        signature: String?,
        exceptions: Array<out String>?,
    ): MethodVisitor? {
        if (name != "_getLoadingPlayersAt" || desc != TARGET_DESC) {
            return super.visitMethod(access, name, desc, signature, exceptions)
        }

        val mv = super.visitMethod(access, name, desc, signature, exceptions)
        mv.visitCode()
        // return playerManager.<hook>(chunkX, chunkZ);
        // 静态扩展函数：槽 0 = receiver(PlayerManager)，槽 1/2 = chunkX/chunkZ
        mv.visitVarInsn(Opcodes.ALOAD, 0)
        mv.visitVarInsn(Opcodes.ILOAD, 1)
        mv.visitVarInsn(Opcodes.ILOAD, 2)
        mv.visitMethodInsn(
            Opcodes.INVOKEVIRTUAL,
            PlayerManager.internalName,
            getLoadingPlayersHookMethodName,
            "(II)$JavaList",
            false,
        )
        mv.visitInsn(Opcodes.ARETURN)
        mv.visitMaxs(3, 3)
        mv.visitEnd()

        logTransform("transformed HooksKt _getLoadingPlayersAt")
        return null
    }

    private companion object {
        val TARGET_DESC = "($PlayerManager" + "II)" + "$JavaList"
    }
}
