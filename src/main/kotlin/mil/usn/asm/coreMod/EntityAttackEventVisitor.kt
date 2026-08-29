package mil.usn.asm.coreMod

import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.Label
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type

/**
 * 给**所有**实体的 `attackEntityFrom(DamageSource, float)` 开头插入可取消的事件钩子。
 *
 * 注入后等价于：
 * ```java
 * if (EntityAttackEventKt.fireLivingAttackEvent(this, damageSource, amount)) {
 *     return false;          // 事件被取消 => 本次伤害判定直接无效
 * }
 * // ...原方法体继续...
 * EntityAttackEventKt.finishLivingAttackEvent(this, damageSource, amount);
 * ```
 */
class EntityAttackEventVisitor(cv: ClassVisitor) : ClassVisitor(Opcodes.ASM5, cv) {

    private var className: String? = null

    override fun visit(
        version: Int,
        access: Int,
        name: String?,
        signature: String?,
        superName: String?,
        interfaces: Array<out String>?,
    ) {
        className = name
        super.visit(version, access, name, signature, superName, interfaces)
    }

    override fun visitMethod(
        access: Int,
        name: String?,
        desc: String?,
        signature: String?,
        exceptions: Array<out String>?,
    ): MethodVisitor {
        val mv = super.visitMethod(access, name, desc, signature, exceptions)
        return if (name == Entity_attackEntityFrom && desc == ATTACK_DESC) {
            logTransform("transformed EntityAttackEvent for $className")
            AttackEntityFromVisitor(mv)
        } else {
            mv
        }
    }

    private class AttackEntityFromVisitor(mv: MethodVisitor) : MethodVisitor(Opcodes.ASM5, mv) {
        override fun visitCode() {
            super.visitCode()
            // fireLivingAttackEvent(this, damageSource, amount)
            mv.visitVarInsn(Opcodes.ALOAD, 0)
            mv.visitVarInsn(Opcodes.ALOAD, 1)
            mv.visitVarInsn(Opcodes.FLOAD, 2)
            mv.visitMethodInsn(
                Opcodes.INVOKESTATIC,
                EntityAttackEventKt.internalName,
                "fireLivingAttackEvent",
                "($Entity$DamageSource${Type.FLOAT_TYPE})${Type.BOOLEAN_TYPE}",
                false,
            )
            // 返回 false（未取消）就跳过，否则 return false
            val notCancelled = Label()
            mv.visitJumpInsn(Opcodes.IFEQ, notCancelled)
            mv.visitInsn(Opcodes.ICONST_0)
            mv.visitInsn(Opcodes.IRETURN)
            mv.visitLabel(notCancelled)
            mv.visitFrame(Opcodes.F_SAME, 0, null, 0, null)
        }

        override fun visitInsn(opcode: Int) {
            if (opcode == Opcodes.IRETURN || opcode == Opcodes.ATHROW) {
                // Keep the boolean return value / throwable on the operand
                // stack while closing this injected call-chain scope.
                mv.visitVarInsn(Opcodes.ALOAD, 0)
                mv.visitVarInsn(Opcodes.ALOAD, 1)
                mv.visitVarInsn(Opcodes.FLOAD, 2)
                mv.visitMethodInsn(
                    Opcodes.INVOKESTATIC,
                    EntityAttackEventKt.internalName,
                    "finishLivingAttackEvent",
                    "($Entity$DamageSource${Type.FLOAT_TYPE})${Type.VOID_TYPE}",
                    false,
                )
            }
            super.visitInsn(opcode)
        }

        /**
         * 注入的三个入参要占 3 个栈位。因为 [ASMClassTransformer] 用的是
         * `ClassWriter(0)`（不自动重算 maxs），宿主方法原本声明的 maxStack 会被原样
         * 写出——若它小于 3，JVM 校验器会以 "Operand stack overflow" 拒绝加载。
         *
         * The epilogue may keep an `IRETURN` value or throwable below those
         * three arguments, so four slots are required.
         *
         * **这是相对原 mod 的有意修正**：原 mod 没有覆写本方法，等于默认"所有
         * `attackEntityFrom` 实现的 maxStack 天然 ≥ 3"。真实 MC 里恰好都成立，
         * 所以从没暴露，但这让注入的正确性依赖于宿主方法的实现细节。
         * 烟雾测试用一个 maxStack=1 的极简实体正好复现了这个 VerifyError。
         */
        override fun visitMaxs(maxStack: Int, maxLocals: Int) {
            super.visitMaxs(maxOf(maxStack, 4), maxLocals)
        }
    }

    private companion object {
        val ATTACK_DESC = "($DamageSource${Type.FLOAT_TYPE})${Type.BOOLEAN_TYPE}"
    }
}
