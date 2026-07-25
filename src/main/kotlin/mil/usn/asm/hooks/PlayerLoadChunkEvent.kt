package mil.usn.asm.hooks

import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.world.ChunkCoordIntPair
import net.minecraftforge.event.entity.player.PlayerEvent

/** 玩家开始观察某个区块时触发（由 coreMod 注入 `PlayerInstance.addPlayer` 触发）。 */
class PlayerLoadChunkEvent(
    val playerMP: EntityPlayerMP,
    val chunk: ChunkCoordIntPair,
) : PlayerEvent(playerMP)
