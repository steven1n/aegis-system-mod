package mil.usn.asm.radar

import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.PowerMessage
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.ChatComponentText
import net.minecraft.world.World

/** Shared, server-authoritative right-click power control for physical radars. */
object RadarPowerInteraction {
    fun activate(world: World, x: Int, y: Int, z: Int, player: EntityPlayer?): Boolean {
        val tile = world.getTileEntity(x, y, z)
        val power = tile as? IPowerControlledByUser ?: return false
        if (world.isRemote) return true

        val newState = toggle(power) ?: return true
        (tile as TileEntity).markDirty()
        world.markBlockForUpdate(x, y, z)
        PacketHandlerASM.sendPacketPlayersLoadingTheBlock(
            PowerMessage(tile, newState),
            world,
            x,
            z,
        )
        player?.addChatComponentMessage(
            ChatComponentText("${power.powerName}: ${if (newState) "ON" else "OFF"}"),
        )
        return true
    }

    internal fun toggle(power: IPowerControlledByUser): Boolean? {
        if (!runCatching(power::canChangePower).getOrDefault(false)) return null
        val newState = !power.power
        return runCatching {
            power.power = newState
            power.power
        }.getOrNull()
    }
}
