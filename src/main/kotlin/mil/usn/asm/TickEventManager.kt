package mil.usn.asm

import cpw.mods.fml.common.eventhandler.SubscribeEvent
import cpw.mods.fml.common.gameevent.TickEvent
import cpw.mods.fml.relauncher.Side
import mil.usn.asm.cable.ICableUpdateTile
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World
import net.minecraftforge.event.world.WorldEvent
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Owns the client and server cable-update runtimes.
 *
 * Topology work is deliberately coalesced behind [SidedParts.needUpdate]: a
 * burst of block/tile changes produces one ordered reset -> connect ->
 * business cycle at the end of the next tick instead of repeatedly mutating
 * connections during TileEntity callbacks.
 */
object TickEventManager {
    val clientParts = SidedParts(Side.CLIENT)
    val serverParts = SidedParts(Side.SERVER)

    fun registerCableTickUpdate(tile: ICableUpdateTile) {
        partsFor(tile).registerCableTickUpdate(tile)
    }

    fun unRegisterCableTickUpdate(tile: ICableUpdateTile) {
        partsFor(tile).unRegisterCableTickUpdate(tile)
    }

    fun unRegisterCableTickUpdateCli(x: Int, y: Int, z: Int) {
        clientParts.unRegisterCableTickUpdateWithPos(x, y, z)
    }

    fun resetCableTickUpdate(isRemote: Boolean) {
        getParts(isRemote).resetCableTickUpdate()
    }

    /**
     * Mark both views dirty. Callers in shared model code do not always have a
     * world reference (notably during mode changes and unit tests), so side
     * selection here would be fragile. Only the server runs topology search;
     * the client flag is consumed later by the authoritative sync path.
     */
    fun setUpdate() {
        serverParts.setUpdate()
        clientParts.setUpdate()
    }

    /** Mark an explicitly selected world side dirty. */
    fun setUpdateAuto(isRemote: Boolean) {
        getParts(isRemote).setUpdate()
    }

    fun onClientTick(action: () -> Unit) {
        clientParts.onTick(action)
    }

    fun onServerTick(action: () -> Unit) {
        serverParts.onTick(action)
    }

    fun getParts(isRemote: Boolean): SidedParts = if (isRemote) clientParts else serverParts

    fun getBCheck(isRemote: Boolean): Int = getParts(isRemote).bCheck

    fun canBCheck(isRemote: Boolean): Boolean = !getParts(isRemote).needUpdate

    @SubscribeEvent
    fun onClientTick(event: TickEvent.ClientTickEvent) {
        clientParts.onSidedTick(event.phase)
    }

    @SubscribeEvent
    fun onServerTick(event: TickEvent.ServerTickEvent) {
        serverParts.onSidedTick(event.phase)
    }

    @SubscribeEvent
    fun onWorldUnload(event: WorldEvent.Unload) {
        getParts(event.world.isRemote).removeWorld(event.world)
    }

    private fun partsFor(tile: ICableUpdateTile): SidedParts {
        val world = (tile as? TileEntity)?.worldObj
        return if (world != null) getParts(world.isRemote) else serverParts
    }

    class SidedParts internal constructor(
        val side: Side,
        private val tileIsActive: (ICableUpdateTile) -> Boolean = ::isActiveTile,
    ) {
        private val actions = ConcurrentLinkedQueue<() -> Unit>()
        private val cableTickUpdateTiles = linkedSetOf<ICableUpdateTile>()

        @Volatile
        var needUpdate: Boolean = false
            private set

        var bCheck: Int = 0
            private set

        val sideShort: String = if (side == Side.CLIENT) "Cli" else "Ser"

        val cableTickUpdateListSize: Int
            get() = synchronized(cableTickUpdateTiles) { cableTickUpdateTiles.size }

        fun registerCableTickUpdate(tile: ICableUpdateTile) {
            synchronized(cableTickUpdateTiles) {
                cableTickUpdateTiles.add(tile)
            }
            setUpdate()
        }

        fun unRegisterCableTickUpdate(tile: ICableUpdateTile) {
            val removed = synchronized(cableTickUpdateTiles) {
                cableTickUpdateTiles.remove(tile)
            }
            if (removed) setUpdate()
        }

        fun unRegisterCableTickUpdateWithPos(x: Int, y: Int, z: Int) {
            val removed = synchronized(cableTickUpdateTiles) {
                cableTickUpdateTiles.removeAll { tile ->
                    val tileEntity = tile as? TileEntity
                    tileEntity != null && tileEntity.xCoord == x && tileEntity.yCoord == y && tileEntity.zCoord == z
                }
            }
            if (removed) setUpdate()
        }

        fun setUpdate() {
            needUpdate = true
        }

        fun onTick(action: () -> Unit) {
            actions.offer(action)
        }

        /** Execute queued work and, on the server, one coalesced topology cycle. */
        fun onSidedTick(phase: TickEvent.Phase) {
            if (phase != TickEvent.Phase.END) return
            drainActions()
            if (side == Side.SERVER) updateCable()
        }

        fun updateCable() {
            if (!needUpdate) return

            val snapshot = synchronized(cableTickUpdateTiles) {
                cableTickUpdateTiles.removeAll { !tileIsActive(it) }
                cableTickUpdateTiles.toList()
            }

            // Keep phase barriers: every old connection is validated before
            // any new connection is created, and business logic runs last.
            snapshot.forEach(ICableUpdateTile::doResetPhase)
            snapshot.forEach(ICableUpdateTile::doConnectPhase)
            snapshot.forEach(ICableUpdateTile::doSomethingPhase)

            bCheck += 1
            needUpdate = false
        }

        fun removeWorld(world: World) {
            val removed = synchronized(cableTickUpdateTiles) {
                cableTickUpdateTiles.removeAll { (it as? TileEntity)?.worldObj === world }
            }
            if (removed) setUpdate()
            if (side == Side.CLIENT) actions.clear()
        }

        fun resetCableTickUpdate() {
            synchronized(cableTickUpdateTiles) {
                cableTickUpdateTiles.clear()
            }
            actions.clear()
            needUpdate = false
            bCheck = 0
        }

        private fun drainActions() {
            while (true) {
                val action = actions.poll() ?: return
                action()
            }
        }

        companion object {
            private fun isActiveTile(tile: ICableUpdateTile): Boolean {
                val tileEntity = tile as? TileEntity
                    ?: throw IllegalStateException("CableUpdateTile must also be a TileEntity: ${tile.javaClass.name}")
                val world = tileEntity.worldObj ?: return false
                if (tileEntity.isInvalid) return false
                return world.getTileEntity(tileEntity.xCoord, tileEntity.yCoord, tileEntity.zCoord) === tileEntity
            }
        }
    }
}
