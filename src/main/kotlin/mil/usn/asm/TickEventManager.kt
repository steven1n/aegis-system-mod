package mil.usn.asm

import cpw.mods.fml.common.eventhandler.SubscribeEvent
import cpw.mods.fml.common.gameevent.TickEvent
import cpw.mods.fml.relauncher.Side
import mil.usn.asm.cable.ICableUpdateTile
import mil.usn.asm.cable.CableConnectionMaker
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableDeviceAlias
import mil.usn.asm.cable.TileCable
import mil.usn.asm.cable.WorldCableConnectionResolver
import mil.usn.asm.cable.serializer.CableConnectionSyncServer
import mil.usn.asm.cable.serializer.CableConnectionSyncClient
import mil.usn.asm.hooks.PlayerLoadChunkEvent
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.RequestCableConnectionDataMessage
import mil.usn.asm.datalink.Link11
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
    val serverParts = SidedParts(Side.SERVER, afterUpdate = CableConnectionSyncServer::publish)

    fun registerCableTickUpdate(tile: ICableUpdateTile) {
        partsFor(tile).registerCableTickUpdate(tile)
    }

    fun unRegisterCableTickUpdate(tile: ICableUpdateTile) {
        partsFor(tile).unRegisterCableTickUpdate(tile)
    }

    fun unRegisterCableTickUpdateCli(x: Int, y: Int, z: Int) {
        clientParts.unRegisterCableTickUpdateWithPos(x, y, z)
    }

    fun registerCable(cable: TileCable) {
        getParts(cable.worldObj?.isRemote ?: false).registerCable(cable)
    }

    fun unRegisterCable(cable: TileCable) {
        getParts(cable.worldObj?.isRemote ?: false).unRegisterCable(cable)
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
        if (event.phase == TickEvent.Phase.END) CableConnectionSyncServer.flushRequests()
    }

    @SubscribeEvent
    fun onWorldLoad(event: WorldEvent.Load) {
        if (!event.world.isRemote) return
        onClientTick { PacketHandlerASM.sendPacketServer(RequestCableConnectionDataMessage()) }
    }

    @SubscribeEvent
    fun onPlayerLoadChunk(event: PlayerLoadChunkEvent) {
        CableConnectionSyncServer.request(event.playerMP)
    }

    @SubscribeEvent
    fun onWorldUnload(event: WorldEvent.Unload) {
        getParts(event.world.isRemote).removeWorld(event.world)
        if (event.world.isRemote) {
            CableConnectionSyncClient.reset()
            AegisSystemMod.proxy.onWorldUnload(event.world)
        } else {
            Link11.clearWorld(event.world)
            CableConnectionSyncServer.onWorldUnload(event.world)
        }
    }

    private fun partsFor(tile: ICableUpdateTile): SidedParts {
        val world = (tile as? TileEntity)?.worldObj
        return if (world != null) getParts(world.isRemote) else serverParts
    }

    class SidedParts internal constructor(
        val side: Side,
        private val afterUpdate: (List<ICableUpdateTile>) -> Unit = {},
        private val tileIsActive: (ICableUpdateTile) -> Boolean = ::isActiveTile,
    ) {
        private val actions = ConcurrentLinkedQueue<() -> Unit>()
        private val cableTickUpdateTiles = linkedSetOf<ICableUpdateTile>()
        private val cables = linkedSetOf<TileCable>()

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

        fun registerCable(cable: TileCable) {
            synchronized(cables) { cables.add(cable) }
            setUpdate()
        }

        fun unRegisterCable(cable: TileCable) {
            synchronized(cables) { cables.remove(cable) }
            setUpdate()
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

            rebuildCableNetworksAndResolvers(snapshot)

            // Keep phase barriers: every old connection is validated before
            // any new connection is created, and business logic runs last.
            snapshot.forEach(ICableUpdateTile::doResetPhase)
            snapshot.forEach(ICableUpdateTile::doConnectPhase)
            snapshot.forEach(ICableUpdateTile::doSomethingPhase)

            afterUpdate(snapshot)

            bCheck += 1
            needUpdate = false
        }

        fun removeWorld(world: World) {
            val removed = synchronized(cableTickUpdateTiles) {
                cableTickUpdateTiles.removeAll { (it as? TileEntity)?.worldObj === world }
            }
            if (removed) setUpdate()
            synchronized(cables) {
                cables.removeAll { it.worldObj === world }
            }
            if (side == Side.CLIENT) actions.clear()
        }

        fun resetCableTickUpdate() {
            synchronized(cableTickUpdateTiles) {
                cableTickUpdateTiles.clear()
            }
            synchronized(cables) { cables.clear() }
            actions.clear()
            needUpdate = false
            bCheck = 0
        }

        fun snapshotCableDevices(): List<CableDevice> = synchronized(cableTickUpdateTiles) {
            cableTickUpdateTiles.filterIsInstance<CableDevice>()
                .filter { it.portContainer != null }
        }

        private fun drainActions() {
            while (true) {
                val action = actions.poll() ?: return
                action()
            }
        }

        private fun rebuildCableNetworksAndResolvers(tiles: List<ICableUpdateTile>) {
            val activeCables = synchronized(cables) {
                cables.removeAll { !isActiveCable(it) }
                cables.toList()
            }
            val remaining = activeCables.toMutableSet()
            while (remaining.isNotEmpty()) {
                val start = remaining.first()
                val world = start.worldObj
                if (world == null) {
                    remaining.remove(start)
                    continue
                }
                val component = CableConnectionMaker.rebuildFrom(start) { position ->
                    world.getTileEntity(position.x, position.y, position.z) as? TileCable
                }
                remaining.removeAll(component)
            }

            tiles.filterIsInstance<CableDevice>().forEach { device ->
                val tile = device as? TileEntity ?: return@forEach
                val world = tile.worldObj ?: return@forEach
                device.portContainer?.resolver = WorldCableConnectionResolver(
                    cableAt = { position -> world.getTileEntity(position.x, position.y, position.z) as? TileCable },
                    deviceAt = { position ->
                        when (val tileAt = world.getTileEntity(position.x, position.y, position.z)) {
                            is CableDevice -> tileAt
                            is CableDeviceAlias -> tileAt.resolveCableDevice()?.takeIf { core ->
                                (core as? TileEntity)?.worldObj === world && world.getTileEntity(core.pos.x, core.pos.y, core.pos.z) === core
                            }
                            else -> null
                        }
                    },
                    networksForSignal = { signal -> activeCables.asSequence().mapNotNull { it.networkFor(signal) }.distinct() },
                )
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

            private fun isActiveCable(cable: TileCable): Boolean {
                val world = cable.worldObj ?: return false
                if (cable.isInvalid) return false
                return world.getTileEntity(cable.xCoord, cable.yCoord, cable.zCoord) === cable
            }
        }
    }
}
