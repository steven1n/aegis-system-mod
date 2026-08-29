package mil.usn.asm.gui

import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.ServerTileAction
import mil.usn.asm.network.TileBoundServerContainer
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.inventory.Container
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World

/**
 * Server-authoritative session for the two mode-selection screens.
 *
 * The container carries no inventory slots; its purpose is to bind a Forge
 * window id to one live TileEntity so C2S mode packets can prove that the
 * player actually opened that machine and is still close enough to use it.
 */
class TileModeContainer(
    override val boundWorld: World,
    override val boundPos: Vec3I,
    private val expectedTileType: Class<out TileEntity>,
    subscriber: EntityPlayerMP? = null,
) : Container(), TileBoundServerContainer {
    override fun permits(action: ServerTileAction): Boolean =
        action == ServerTileAction.MODE_CHANGE || action == ServerTileAction.POWER_CHANGE

    private val launchingItemTile = boundWorld.getTileEntity(
        boundPos.x,
        boundPos.y,
        boundPos.z,
    ) as? TileUYK43_CD

    init {
        if (subscriber != null) {
            launchingItemTile?.requestShareLIData(subscriber)
            launchingItemTile?.erAccess?.radarDataRequestShare(subscriber)
        }
    }

    override fun canInteractWith(player: EntityPlayer): Boolean {
        if (player.worldObj !== boundWorld) return false
        val tile = boundWorld.getTileEntity(boundPos.x, boundPos.y, boundPos.z) ?: return false
        if (tile.isInvalid || !expectedTileType.isInstance(tile)) return false
        return ServerPacketGuard.distanceSquaredToBlockCenter(
            player.posX,
            player.posY,
            player.posZ,
            boundPos,
        ) <= ServerPacketGuard.MAX_TILE_DISTANCE_SQUARED
    }

    override fun onContainerClosed(player: EntityPlayer) {
        if (player is EntityPlayerMP) {
            launchingItemTile?.unRequestLIData(player)
            launchingItemTile?.erAccess?.radarDataUnRequest(player)
        }
        super.onContainerClosed(player)
    }
}
