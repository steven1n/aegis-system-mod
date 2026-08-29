package mil.usn.asm.cable.serializer

import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.ICableUpdateTile
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.CableConnectionDataPacketMessage
import mil.usn.asm.vector.Vec3I
import net.minecraft.client.Minecraft
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.world.World
import java.util.Collections

/** Server authority for the complete Packet 96 connection snapshot. */
object CableConnectionSyncServer {
    private var nextPacketId = 0
    private val requestedPlayers = Collections.synchronizedSet(linkedSetOf<EntityPlayerMP>())

    @Volatile
    private var cachedPackets: List<CableConnectionDataPacketMessage> = emptyList()

    fun publish(tiles: List<ICableUpdateTile>) {
        val packets = createPackets(tiles.filterIsInstance<CableDevice>())
        cachedPackets = packets
        packets.forEach(PacketHandlerASM::sendPacketAll)
    }

    fun sendTo(player: EntityPlayerMP) {
        val packets = cachedPackets.ifEmpty {
            createPackets(TickEventManager.serverParts.snapshotCableDevices()).also { cachedPackets = it }
        }
        packets.forEach { PacketHandlerASM.sendPacketEPM(it, player) }
    }

    fun request(player: EntityPlayerMP) {
        requestedPlayers.add(player)
    }

    fun flushRequests() {
        val players = synchronized(requestedPlayers) {
            requestedPlayers.toList().also { requestedPlayers.clear() }
        }
        players.forEach(::sendTo)
    }

    /** A snapshot is world-bound and must never survive that world unloading. */
    fun onWorldUnload(world: World) {
        cachedPackets = emptyList()
        synchronized(requestedPlayers) {
            requestedPlayers.removeAll { it.worldObj === world }
        }
    }

    internal fun createPackets(devices: Iterable<CableDevice>): List<CableConnectionDataPacketMessage> {
        val id = synchronized(this) {
            val value = nextPacketId
            nextPacketId = if (nextPacketId == Int.MAX_VALUE) 0 else nextPacketId + 1
            value
        }
        val chunks = CableWireFormat.encode(CableStateCodec.encode(devices))
        return chunks.mapIndexed { index, chunk ->
            CableConnectionDataPacketMessage(if (index == chunks.lastIndex) id.inv() else id, chunk)
        }
    }
}

/** Client receiver and exact-coordinate D1 graph restoration. */
object CableConnectionSyncClient {
    private val accumulator = ChunkedPacketAccumulator()

    fun receive(signedPacketId: Int, data: ByteArray) {
        val decoded = accumulator.receive(signedPacketId, data) ?: return
        val world = Minecraft.getMinecraft().theWorld ?: return
        CableStateCodec.apply(
            decoded,
            TickEventManager.clientParts.snapshotCableDevices(),
        ) { position: Vec3I ->
            world.getTileEntity(position.x, position.y, position.z) as? CableDevice
        }
    }

    fun reset() {
        accumulator.clear()
    }
}
