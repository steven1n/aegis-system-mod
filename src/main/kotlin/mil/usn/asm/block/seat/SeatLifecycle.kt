package mil.usn.asm.block.seat

import cpw.mods.fml.common.eventhandler.SubscribeEvent
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.MSetSeat
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.event.world.WorldEvent

/** Common-side Forge bus owner for late tracking and world-bound seat retirement. */
object SeatLifecycle {
    @SubscribeEvent
    fun onStartTracking(event: PlayerEvent.StartTracking) {
        val player = event.entityPlayer as? EntityPlayerMP ?: return
        val seat = event.target as? EntitySeat ?: return
        val tile = seat.owner ?: return
        if (tile.ownsSeat(seat) && player.worldObj === seat.worldObj) {
            PacketHandlerASM.sendPacketEPM(MSetSeat(tile, seat.entityId), player)
        }
    }

    @SubscribeEvent
    fun onWorldUnload(event: WorldEvent.Unload) {
        if (event.world.isRemote) return
        event.world.loadedTileEntityList.toList().filterIsInstance<TileUYQ21>().forEach(TileUYQ21::retireSeat)
        event.world.loadedEntityList.toList().filterIsInstance<EntitySeat>().forEach { seat ->
            seat.riddenByEntity?.mountEntity(null)
            seat.owner?.let { owner ->
                if (owner.seat === seat) owner.retireSeat() else seat.releaseOwner(owner)
            }
            seat.setDead()
        }
    }
}
