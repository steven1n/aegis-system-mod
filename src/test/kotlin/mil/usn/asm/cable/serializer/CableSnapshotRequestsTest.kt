package mil.usn.asm.cable.serializer

import com.mojang.authlib.GameProfile
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyk43.UYK43ClientSync
import mil.usn.asm.machineI.uyk43.UYK43RejoinInitializationTest
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQ21Mode
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.network.ServerPacketRateLimits
import mil.usn.asm.network.tileSync.CableConnectionDataPacketMessage
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.server.MinecraftServer
import net.minecraft.server.management.ItemInWorldManager
import net.minecraft.world.World
import net.minecraft.world.WorldServer
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.NetworkManager
import net.minecraft.network.NetHandlerPlayServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import sun.misc.Unsafe
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

class CableSnapshotRequestsTest {
    companion object { private val nextId = AtomicInteger(2_000_000) }
    private class MP : EntityPlayerMP(null as MinecraftServer?, null as WorldServer?,
        GameProfile(UUID.randomUUID(), "pending99"), null as ItemInWorldManager?)

    private fun player(world: World): MP {
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }
            .get(null) as Unsafe
        return (unsafe.allocateInstance(MP::class.java) as MP).also {
            it.worldObj = world
            it.entityId = nextId.incrementAndGet()
        }
    }

    @AfterEach fun cleanup() {
        CableConnectionSyncServer.sendPacketTo = mil.usn.asm.network.PacketHandlerASM::sendPacketEPM
        CableConnectionSyncServer.broadcastPacket = mil.usn.asm.network.PacketHandlerASM::sendPacketAll
        CableConnectionSyncServer.serverStopped()
        TickEventManager.resetCableTickUpdate(false)
        TickEventManager.resetCableTickUpdate(true)
    }

    @Test fun `pending is identity bound coalesced and retired at boundaries`() {
        val worldA = Any(); val worldB = Any()
        data class EqualKey(val id: Int)
        val one = EqualKey(1); val two = EqualKey(1)
        assertEquals(one, two)
        assertNotSame(one, two)
        val requests = CableSnapshotRequests<Any, Any>()
        assertTrue(requests.request(one, worldA) { _, _ -> true })
        assertTrue(requests.request(one, worldA) { _, _ -> true })
        assertTrue(requests.request(two, worldB) { _, _ -> true })
        assertEquals(2, requests.size)
        var sent = 0
        requests.flush({ p, _ -> p !== two }, { false }, { sent++ })
        assertEquals(1, requests.size)
        assertEquals(0, sent)
        requests.removeWorld(worldA)
        assertEquals(0, requests.size)
        requests.request(one, worldB) { _, _ -> true }
        requests.clear()
        assertEquals(0, requests.size)
    }

    @Test fun `unchanged limiter retains mode request until forty and sends latest encoded graph`() {
        val serverWorld = UYQTestWorld(remote = false)
        val serverConsole = TileUYQ21().apply { mode = UYQ21Mode.Missile }
        val serverAds = TileUYK43_ADS(); val serverCd = TileUYK43_CD()
        serverWorld.installLogical(0, 64, 0, serverConsole)
        serverWorld.installLogical(2, 64, 0, serverAds)
        serverWorld.installLogical(4, 64, 0, serverCd)
        Connection(serverConsole.adsPort, serverAds.uyq21Ports.availablePort(), SignalKind.Gray)
        Connection(serverCd.adsPort, serverAds.cdPort, SignalKind.Gray)
        assertSame(serverCd, serverConsole.tileCD)
        val serverDevices = listOf<CableDevice>(serverConsole, serverAds, serverCd)
        val clientWorld = UYK43RejoinInitializationTest.TileWorld()
        val clientConsole = TileUYQ21().apply { mode = UYQ21Mode.Missile }
        val baseAds = TileUYK43()
        val baseCd = TileUYK43()
        clientWorld.setTileEntity(0, 64, 0, clientConsole)
        clientWorld.setTileEntity(2, 64, 0, baseAds)
        clientWorld.setTileEntity(4, 64, 0, baseCd)
        val player = player(serverWorld)
        var active = true
        val pending = CableSnapshotRequests<EntityPlayerMP, World>()
        val live: (EntityPlayerMP, World) -> Boolean = { p, w -> active && p.worldObj === w }
        val sent = mutableListOf<CableConnectionDataPacketMessage>()
        CableConnectionSyncServer.sendPacketTo = { packet, target -> if (target === player) sent.add(packet) }
        CableConnectionSyncServer.broadcastPacket = {}

        fun applySent(): ByteArray {
            val accumulator = ChunkedPacketAccumulator()
            var decoded: ByteArray? = null
            sent.forEach { packet -> decoded = accumulator.receive(packet.packetId, packet.data) ?: decoded }
            val bytes = decoded ?: error("no complete encoded Packet 96 reply")
            val devices = listOfNotNull(clientWorld.getTileEntity(0,64,0) as? CableDevice,
                clientWorld.getTileEntity(2,64,0) as? CableDevice,
                clientWorld.getTileEntity(4,64,0) as? CableDevice)
            sent.forEach { packet ->
                CableConnectionSyncClient.receiveForWorld(clientWorld, clientWorld, packet.packetId,
                    packet.data, devices)
            }
            sent.clear()
            return bytes
        }

        serverWorld.func_82738_a(0L)
        CableConnectionSyncServer.publish(serverDevices)
        assertTrue(pending.request(player, serverWorld, live))
        pending.flush(live, ServerPacketRateLimits::allowCableSnapshot, CableConnectionSyncServer::sendTo)
        assertEquals(0, pending.size)
        applySent()
        assertNull(clientConsole.tileCD, "early Packet96 sees base endpoint classes")
        val adsTag = (serverAds.descriptionPacket as net.minecraft.network.play.server.S35PacketUpdateTileEntity)
            .func_148857_g()
        val cdTag = (serverCd.descriptionPacket as net.minecraft.network.play.server.S35PacketUpdateTileEntity)
            .func_148857_g()
        assertTrue(UYK43ClientSync.apply(baseAds, clientWorld, clientWorld, 2, 64, 0, 0, adsTag) {
            pending.request(player, serverWorld, live)
        })
        assertTrue(UYK43ClientSync.apply(baseCd, clientWorld, clientWorld, 4, 64, 0, 0, cdTag) {
            pending.request(player, serverWorld, live)
        })
        assertEquals(1, pending.size, "both S35 installations coalesce one pending player refresh")
        val installedCd = clientWorld.getTileEntity(4,64,0)
        assertTrue(installedCd is TileUYK43_CD)
        for (tick in 1L..39L) {
            serverWorld.func_82738_a(tick)
            assertTrue(pending.request(player, serverWorld, live))
            pending.flush(live, ServerPacketRateLimits::allowCableSnapshot, CableConnectionSyncServer::sendTo)
            assertEquals(1, pending.size)
            assertTrue(sent.isEmpty())
        }
        // Publication may replace the cache while a request waits; only the last graph is sent.
        serverConsole.adsPort.restoreConnection(true, null)
        CableConnectionSyncServer.publish(serverDevices)
        Connection(serverConsole.adsPort, serverAds.uyq21Ports.availablePort(), SignalKind.Gray)
        CableConnectionSyncServer.publish(serverDevices)
        serverWorld.func_82738_a(40L)
        pending.flush(live, ServerPacketRateLimits::allowCableSnapshot, CableConnectionSyncServer::sendTo)
        assertEquals(0, pending.size)
        assertArrayEquals(CableStateCodec.encode(serverDevices), applySent())
        assertSame(installedCd, clientConsole.tileCD)
        active = false
        pending.request(player, serverWorld, live)
        assertEquals(0, pending.size)
    }

    @Test fun `server owner admits connected player once and clears pending at lifecycle boundaries`() {
        val world = UYQTestWorld(remote = false)
        val player = player(world)
        var channelOpen = true
        val network = object : NetworkManager(false) {
            override fun isChannelOpen(): Boolean = channelOpen
        }
        NetHandlerPlayServer(null, network, player)
        world.playerEntities.add(player)
        val sent = mutableListOf<CableConnectionDataPacketMessage>()
        CableConnectionSyncServer.sendPacketTo = { packet, target -> if (target === player) sent.add(packet) }
        world.func_82738_a(0L)
        CableConnectionSyncServer.requestPacket99(player, world)
        CableConnectionSyncServer.flushRequests()
        assertTrue(sent.isNotEmpty())
        assertEquals(0, CableConnectionSyncServer.pendingPacket99Count)
        sent.clear()

        world.func_82738_a(1L)
        repeat(3) { CableConnectionSyncServer.requestPacket99(player, world) }
        assertEquals(1, CableConnectionSyncServer.pendingPacket99Count)
        CableConnectionSyncServer.flushRequests()
        assertEquals(1, CableConnectionSyncServer.pendingPacket99Count)
        assertTrue(sent.isEmpty())

        channelOpen = false
        CableConnectionSyncServer.flushRequests()
        assertEquals(0, CableConnectionSyncServer.pendingPacket99Count)
        channelOpen = true
        CableConnectionSyncServer.requestPacket99(player, world)
        assertEquals(1, CableConnectionSyncServer.pendingPacket99Count)
        CableConnectionSyncServer.onWorldUnload(world)
        assertEquals(0, CableConnectionSyncServer.pendingPacket99Count)

        CableConnectionSyncServer.requestPacket99(player, world)
        assertEquals(1, CableConnectionSyncServer.pendingPacket99Count)
        val otherWorld = UYQTestWorld(remote = false)
        player.worldObj = otherWorld
        CableConnectionSyncServer.flushRequests()
        assertEquals(0, CableConnectionSyncServer.pendingPacket99Count)
        player.worldObj = world
        CableConnectionSyncServer.requestPacket99(player, world)
        CableConnectionSyncServer.serverStopped()
        assertEquals(0, CableConnectionSyncServer.pendingPacket99Count)
    }
}
