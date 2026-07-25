package mil.usn.asm.coreMod

import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type

/**
 * 在 `TextureMap.registerIcons()` 的**每个 RETURN 之前**插入
 * `TextureMapKt.fireRegisterIconsEvent(this)`，让 mod 能在原版登记完图标之后补登记
 * 自己的纹理。
 *
 * 之所以挂在 RETURN 前而不是方法开头：必须等原版把图集准备好，注册才有效。
 */
class TextureMapHookVisitor(cv: ClassVisitor) : ClassVisitor(Opcodes.ASM5, cv) {

    override fun visitMethod(
        access: Int,
        name: String?,
        desc: String?,
        signature: String?,
        exceptions: Array<out String>?,
    ): MethodVisitor {
        val mv = super.visitMethod(access, name, desc, signature, exceptions)
        return if (name == TextureMap_registerIcons && desc == "()${Type.VOID_TYPE}") {
            logTransform("transformed TextureMap $TextureMap_registerIcons")
            RegisterIconsVisitor(mv)
        } else {
            mv
        }
    }

    private class RegisterIconsVisitor(mv: MethodVisitor) : MethodVisitor(Opcodes.ASM5, mv) {
        override fun visitInsn(opcode: Int) {
            if (opcode == Opcodes.RETURN) {
                super.visitVarInsn(Opcodes.ALOAD, 0)
                super.visitMethodInsn(
                    Opcodes.INVOKESTATIC,
                    TextureMapKt.internalName,
                    "fireRegisterIconsEvent",
                    "($TextureMap)${Type.VOID_TYPE}",
                    false,
                )
            }
            super.visitInsn(opcode)
        }

        /**
         * RETURN 处栈是空的，注入代码要压 1 个 `this`。理由同 [EntityAttackEventVisitor]，
         * 同为对原 mod 的修正。
         */
        override fun visitMaxs(maxStack: Int, maxLocals: Int) {
            super.visitMaxs(maxOf(maxStack, 1), maxLocals)
        }
    }
}
