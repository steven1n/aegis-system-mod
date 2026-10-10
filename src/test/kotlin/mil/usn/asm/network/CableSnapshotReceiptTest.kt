package mil.usn.asm.network

import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.serializer.CableConnectionSyncClient
import mil.usn.asm.cable.serializer.CableStateCodec
import mil.usn.asm.cable.serializer.CableWireFormat
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQ21Mode
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CableSnapshotReceiptTest {
    @AfterEach fun cleanup() {
        CableConnectionSyncClient.reset()
        TickEventManager.resetCableTickUpdate(true)
        TickEventManager.resetCableTickUpdate(false)
    }

    private data class Route(val world: UYQTestWorld, val console: TileUYQ21,
                             val ads: TileUYK43_ADS, val cd: TileUYK43_CD) {
        val devices: List<CableDevice> get() = listOf(console, ads, cd)
    }

    private fun route(remote: Boolean, connected: Boolean): Route {
        val world = UYQTestWorld(remote)
        val console = TileUYQ21().apply { mode = UYQ21Mode.Missile }
        val ads = TileUYK43_ADS(); val cd = TileUYK43_CD()
        world.installLogical(0,64,0,console)
        world.installLogical(2,64,0,ads)
        world.installLogical(4,64,0,cd)
        if (connected) {
            Connection(console.adsPort, ads.uyq21Ports.availablePort(), SignalKind.Gray)
            Connection(cd.adsPort, ads.cdPort, SignalKind.Gray)
        }
        return Route(world,console,ads,cd)
    }

    @Test fun `old World fragments cannot enter new World accumulator or replay a route`() {
        val server = route(remote = false, connected = true)
        assertSame(server.cd, server.console.tileCD)
        val compressed = CableWireFormat.encode(CableStateCodec.encode(server.devices)).single()
        val split = compressed.size / 2
        val first = compressed.copyOfRange(0, split)
        val last = compressed.copyOfRange(split, compressed.size)
        val old = route(remote = true, connected = false)
        val current = route(remote = true, connected = false)

        assertFalse(CableConnectionSyncClient.receiveForWorld(old.world, old.world, 7, first, old.devices))
        CableConnectionSyncClient.reset() // existing WorldUnload callback
        assertFalse(CableConnectionSyncClient.receiveForWorld(old.world, current.world, 7.inv(), last,
            old.devices))
        assertNull(current.console.tileCD)
        assertFalse(CableConnectionSyncClient.receiveForWorld(current.world, current.world, 7,
            first, current.devices))
        assertTrue(CableConnectionSyncClient.receiveForWorld(current.world, current.world, 7.inv(),
            last, current.devices))
        assertSame(current.cd, current.console.tileCD)
    }

    @Test fun `unloaded or missing live peer cannot be restored from snapshot`() {
        val server = route(remote = false, connected = true)
        val bytes = CableWireFormat.encode(CableStateCodec.encode(server.devices)).single()
        val client = route(remote = true, connected = false)
        client.world.chunkLoaded = false
        assertTrue(CableConnectionSyncClient.receiveForWorld(client.world, client.world, 9.inv(), bytes,
            client.devices))
        assertNull(client.console.tileCD)
        client.world.chunkLoaded = true
        client.world.remove(4,64,0)
        assertTrue(CableConnectionSyncClient.receiveForWorld(client.world, client.world, 10.inv(), bytes,
            client.devices))
        assertNull(client.console.tileCD)
    }

    @Test fun `mode before Packet96 converges and intentional disconnect then reconnect follows newest graph`() {
        val server = route(remote = false, connected = true)
        val client = route(remote = true, connected = false)
        val connected = CableWireFormat.encode(CableStateCodec.encode(server.devices)).single()
        assertTrue(CableConnectionSyncClient.receiveForWorld(client.world, client.world, 20.inv(),
            connected, client.devices))
        assertSame(client.cd, client.console.tileCD)

        server.console.adsPort.restoreConnection(true, null)
        val disconnected = CableWireFormat.encode(CableStateCodec.encode(server.devices)).single()
        assertTrue(CableConnectionSyncClient.receiveForWorld(client.world, client.world, 21.inv(),
            disconnected, client.devices))
        assertNull(client.console.tileCD)

        Connection(server.console.adsPort, server.ads.uyq21Ports.availablePort(), SignalKind.Gray)
        val reconnected = CableWireFormat.encode(CableStateCodec.encode(server.devices)).single()
        assertTrue(CableConnectionSyncClient.receiveForWorld(client.world, client.world, 22.inv(),
            reconnected, client.devices))
        assertSame(client.cd, client.console.tileCD)
    }
}
