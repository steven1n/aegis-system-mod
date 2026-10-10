package mil.usn.asm.cable.serializer

import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.ICableUpdateTile
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.CableConnectionDataPacketMessage
import mil.usn.asm.vector.Vec3I
import mil.usn.asm.network.ServerPacketRateLimits
import net.minecraft.client.Minecraft
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.world.World
import java.util.Collections

/** Server authority for the complete Packet 96 connection snapshot. */
object CableConnectionSyncServer {
    private var nextPacketId = 0
    private val requestedPlayers = Collections.synchronizedSet(linkedSetOf<EntityPlayerMP>())
    private val pendingPacket99 = CableSnapshotRequests<EntityPlayerMP, World>()
    internal val pendingPacket99Count: Int get() = pendingPacket99.size

    @Volatile
    private var cachedPackets: List<CableConnectionDataPacketMessage> = emptyList()
    internal var sendPacketTo: (CableConnectionDataPacketMessage, EntityPlayerMP) -> Unit =
        PacketHandlerASM::sendPacketEPM
    internal var broadcastPacket: (CableConnectionDataPacketMessage) -> Unit = PacketHandlerASM::sendPacketAll

    fun publish(tiles: List<ICableUpdateTile>) {
        val packets = createPackets(tiles.filterIsInstance<CableDevice>())
        cachedPackets = packets
        packets.forEach(broadcastPacket)
    }

    fun sendTo(player: EntityPlayerMP) {
        val packets = cachedPackets.ifEmpty {
            createPackets(TickEventManager.serverParts.snapshotCableDevices()).also { cachedPackets = it }
        }
        packets.forEach { sendPacketTo(it, player) }
    }

    fun request(player: EntityPlayerMP) {
        requestedPlayers.add(player)
    }

    private fun livePacket99(player: EntityPlayerMP, world: World): Boolean =
        !world.isRemote && player.worldObj === world && !player.isDead &&
            world.playerEntities.any { it === player } &&
            player.playerNetServerHandler?.netManager?.isChannelOpen == true

    internal fun requestPacket99(player: EntityPlayerMP, receiptWorld: World) {
        pendingPacket99.request(player, receiptWorld, ::livePacket99)
    }

    fun flushRequests() {
        val players = synchronized(requestedPlayers) {
            requestedPlayers.toList().also { requestedPlayers.clear() }
        }
        players.forEach(::sendTo)
        pendingPacket99.flush(::livePacket99, ServerPacketRateLimits::allowCableSnapshot, ::sendTo)
    }

    /** A snapshot is world-bound and must never survive that world unloading. */
    fun onWorldUnload(world: World) {
        cachedPackets = emptyList()
        synchronized(requestedPlayers) {
            requestedPlayers.removeAll { it.worldObj === world }
        }
        pendingPacket99.removeWorld(world)
    }

    internal fun serverStopped() {
        cachedPackets = emptyList()
        synchronized(requestedPlayers) { requestedPlayers.clear() }
        pendingPacket99.clear()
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
    private var receivingWorld: World? = null

    fun receive(signedPacketId: Int, data: ByteArray) {
        // Keep the original public receiver's accumulation order. The actual
        // Packet 96 handler uses the captured-World overload below.
        val decoded = accumulator.receive(signedPacketId, data) ?: return
        val world = Minecraft.getMinecraft().theWorld ?: return
        applyDecoded(world, decoded, TickEventManager.clientParts.snapshotCableDevices())
    }

    internal fun receive(receiptWorld: World, signedPacketId: Int, data: ByteArray) {
        receiveForWorld(receiptWorld, Minecraft.getMinecraft().theWorld, signedPacketId, data,
            TickEventManager.clientParts.snapshotCableDevices())
    }

    internal fun receiveForWorld(receiptWorld: World, currentWorld: World?, signedPacketId: Int,
                                 data: ByteArray, registered: Iterable<CableDevice>): Boolean {
        if (currentWorld !== receiptWorld || !receiptWorld.isRemote) return false
        if (receivingWorld !== receiptWorld) {
            accumulator.clear()
            receivingWorld = receiptWorld
        }
        val decoded = accumulator.receive(signedPacketId, data) ?: return false
        applyDecoded(receiptWorld, decoded, registered)
        return true
    }

    private fun applyDecoded(receiptWorld: World, decoded: ByteArray, registered: Iterable<CableDevice>) {
        CableStateCodec.apply(
            decoded,
            registered.filter { device ->
                val tile = device as? net.minecraft.tileentity.TileEntity ?: return@filter false
                tile.worldObj === receiptWorld && !tile.isInvalid &&
                    receiptWorld.blockExists(tile.xCoord, tile.yCoord, tile.zCoord) &&
                    receiptWorld.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) === tile
            },
        ) { position: Vec3I ->
            if (!receiptWorld.blockExists(position.x, position.y, position.z)) null
            else (receiptWorld.getTileEntity(position.x, position.y, position.z) as? CableDevice)
                ?.takeIf { device ->
                    val tile = device as? net.minecraft.tileentity.TileEntity
                    tile != null && tile.worldObj === receiptWorld && !tile.isInvalid &&
                        receiptWorld.getTileEntity(position.x, position.y, position.z) === tile
                }
        }
    }

    fun reset() {
        accumulator.clear()
        receivingWorld = null
    }
}
