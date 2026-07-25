@file:JvmName("PlayerLoadChunkEventKt")

package mil.usn.asm.hooks

import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.world.ChunkCoordIntPair
import net.minecraftforge.common.MinecraftForge

/**
 * coreMod 注入到 `PlayerManager$PlayerInstance.addPlayer` 开头的触发器。
 * 签名必须与 [mil.usn.asm.coreMod.PlayerInstanceHookVisitor] 里写死的描述符一致。
 */
fun playerInstanceAddPlayer(chunk: ChunkCoordIntPair, player: EntityPlayerMP) {
    MinecraftForge.EVENT_BUS.post(PlayerLoadChunkEvent(player, chunk))
}
