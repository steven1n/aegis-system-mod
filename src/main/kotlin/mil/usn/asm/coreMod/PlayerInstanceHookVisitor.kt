package mil.usn.asm.coreMod

import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type

/**
 * 给 `PlayerManager$PlayerInstance` 打两个补丁：
 *
 * 1. **新增**一个公开方法（[getLoadingPlayersHookMethodName]），直接返回私有字段
 *    `playersWatchingChunk` —— 这是"查询谁在观察这个区块"能力的最底层一环。
 * 2. **注入** `addPlayer(EntityPlayerMP)` 开头，触发 mod 自己的
 *    [mil.usn.asm.hooks.PlayerLoadChunkEvent]。
 */
class PlayerInstanceHookVisitor(cv: ClassVisitor) : ClassVisitor(Opcodes.ASM5, cv) {

    override fun visitMethod(
        access: Int,
        name: String?,
        desc: String?,
        signature: String?,
        exceptions: Array<out String>?,
    ): MethodVisitor {
        val mv = super.visitMethod(access, name, desc, signature, exceptions)
        return if (name == PlayerInstance_addPlayer && desc == ADD_PLAYER_DESC) {
            logTransform("transformed PlayerManager\$PlayerInstance ${PlayerInstance_addPlayer}")
            AddPlayerVisitor(mv)
        } else {
            mv
        }
    }

    override fun visitEnd() {
        // public List <hook>() { return this.playersWatchingChunk; }
        val mv = super.visitMethod(
            Opcodes.ACC_PUBLIC,
            getLoadingPlayersHookMethodName,
            "()$JavaList",
            // 泛型签名。原 mod 这里写的是 Set<+EntityPlayerMP>，与实际返回的 List
            // 描述符自相矛盾（纯元数据，不影响运行）。此处改正为 List。
            "()${JavaList.parms("+$EntityPlayerMP")}",
            null,
        )
        mv.visitCode()
        mv.visitVarInsn(Opcodes.ALOAD, 0)
        mv.visitFieldInsn(
            Opcodes.GETFIELD,
            PlayerInstance.internalName,
            PlayerInstance_playersWatchingChunk,
            "$JavaList",
        )
        mv.visitInsn(Opcodes.ARETURN)
        mv.visitMaxs(1, 1)
        mv.visitEnd()

        logTransform("added PlayerManager\$PlayerInstance $getLoadingPlayersHookMethodName")
        super.visitEnd()
    }

    private class AddPlayerVisitor(mv: MethodVisitor) : MethodVisitor(Opcodes.ASM5, mv) {
        override fun visitCode() {
            super.visitCode()
            // playerInstanceAddPlayer(this.chunkLocation, player)
            mv.visitVarInsn(Opcodes.ALOAD, 0)
            mv.visitFieldInsn(
                Opcodes.GETFIELD,
                PlayerInstance.internalName,
                PlayerInstance_chunkLocation,
                "$ChunkCoordIntPair",
            )
            mv.visitVarInsn(Opcodes.ALOAD, 1)
            mv.visitMethodInsn(
                Opcodes.INVOKESTATIC,
                PlayerLoadChunkEventKt.internalName,
                "playerInstanceAddPlayer",
                "($ChunkCoordIntPair$EntityPlayerMP)${Type.VOID_TYPE}",
                false,
            )
        }

        /** 注入代码要压 2 个栈位。理由同 [EntityAttackEventVisitor]，同为对原 mod 的修正。 */
        override fun visitMaxs(maxStack: Int, maxLocals: Int) {
            super.visitMaxs(maxOf(maxStack, 2), maxLocals)
        }
    }

    private companion object {
        val ADD_PLAYER_DESC = "($EntityPlayerMP)${Type.VOID_TYPE}"
    }
}
