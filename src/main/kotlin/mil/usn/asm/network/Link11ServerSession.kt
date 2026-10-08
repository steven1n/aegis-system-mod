package mil.usn.asm.network

import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.inventory.Container
import net.minecraft.world.World

/** Only the existing server mode window implements this exact LINK→CD capability. */
interface Link11ServerSession {
    fun authorizeLink11(player: EntityPlayerMP, cd: TileUYK43_CD, mutation: Boolean,
                        requestedMode: Link11Mode? = null): Boolean
}

/** Captured on Netty receipt, checked again on the owning server thread. */
internal class Link11ServerReceipt(player: EntityPlayerMP) {
    private val world: World? = player.worldObj
    private val container: Container? = player.openContainer
    private val windowId: Int? = container?.windowId

    fun permitsExecution(player: EntityPlayerMP): Boolean {
        val captured = container ?: return false
        return player.worldObj === world && player.openContainer === captured &&
            captured !== player.inventoryContainer && captured.windowId == windowId
    }

    fun authorize(player: EntityPlayerMP, cd: TileUYK43_CD, mutation: Boolean,
                  requestedMode: Link11Mode? = null): Boolean {
        val captured = container ?: return false
        if (!permitsExecution(player) || cd.worldObj !== world) return false
        return (captured as? Link11ServerSession)?.authorizeLink11(player, cd, mutation, requestedMode) == true
    }
}
