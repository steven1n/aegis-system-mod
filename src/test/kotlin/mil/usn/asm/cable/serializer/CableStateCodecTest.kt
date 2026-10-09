package mil.usn.asm.cable.serializer

import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_WCS
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineI.uyk44.TileUYK44CIWS
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQ21Mode
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import mil.usn.asm.radar.ops20.TileOPS20
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.vector.Vec3I
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CableStateCodecTest {
    @Test fun `USC relay Packet96 categories retain original master then finite slave order`() {
        val cd = TileUYK43_CD().apply { xCoord = 0; yCoord = 64 }
        val link = TileUYK43_LINK().apply { xCoord = 2; yCoord = 64 }
        val bridge = TileUYK44DataLINK11().apply { xCoord = 4; yCoord = 64 }
        val usc = TileUSC42().apply { xCoord = 6; yCoord = 64 }
        Connection(cd.linkPort, link.cdPort, SignalKind.Gray)
        Connection(bridge.uyk43Port, link.uyk44Port, SignalKind.Gray)
        Connection(usc.uykPort, bridge.usc42Port, SignalKind.White)
        val devices: List<CableDevice> = listOf(usc, bridge, link, cd)
        val records = parseUYQRecords(CableStateCodec.encode(devices), devices)
        assertEquals(listOf(PortTag(1, bridge.pos)), records[0].masters)
        assertEquals(emptyList<PortTag>(), records[0].slaves)
        assertEquals(listOf(PortTag(1, link.pos)), records[1].masters)
        assertEquals(listOf(PortTag(0)), records[1].slaves)
        assertEquals(emptyList<PortTag>(), records[2].masters)
        assertEquals(listOf(PortTag(0), PortTag(0)), records[2].slaves)
        assertEquals(listOf(PortTag(0), PortTag(0)), records[3].slaves)
        assertEquals(2, records[2].payloadBytes)

        val oneLink = CableStateCodec.encode(listOf(link))
        val input = DataInputStream(ByteArrayInputStream(oneLink))
        assertEquals(-1, input.readByte().toInt())
        assertEquals("TileUYK43_LINK", input.readUTF())
        repeat(3) { input.readInt() }
        assertEquals(0, input.readByte().toInt(), "old one-slot LINK reads cd slave")
        assertEquals(0, input.readByte().toInt(), "new second slave would become old outer tag 0")
        assertEquals(-2, input.readByte().toInt())
    }

    private class Device(override val pos: Vec3I) : CableDevice {
        override val info = CableConnectableInfo(setOf(SignalKind.White))
        val slave = SlavePort<Device, Device>(this)
        val master = MasterPort(this, listOf(Device::class.java), SignalKind.White) { it.slave }
        override val portContainer = PortsContainer(this, master, slave)
    }

    @Test
    fun `full snapshot restores a connection by exact coordinates`() {
        val source = Device(Vec3I(1, 2, 3))
        val target = Device(Vec3I(9, 8, 7))
        source.master.tryConnectTo(sequenceOf(target to target.slave))
        val encoded = CableStateCodec.encode(listOf(source, target))
        source.master.disconnect()

        val devices = listOf(source, target)
        CableStateCodec.apply(encoded, devices, devices.associateBy(Device::pos)::get)

        assertTrue(source.master.hasConnection)
        assertSame(target, source.master.connection?.slaveTile)
        assertTrue(target.slave.hasConnection)
    }

    @Test
    fun `snapshot replaces stale links and preserves disabled ports`() {
        val source = Device(Vec3I(1, 0, 0))
        val target = Device(Vec3I(2, 0, 0))
        source.master.accept = false
        target.slave.accept = false
        val encoded = CableStateCodec.encode(listOf(source, target))

        source.master.accept = true
        target.slave.accept = true
        source.master.tryConnectTo(sequenceOf(target to target.slave))
        CableStateCodec.apply(encoded, listOf(source, target), mapOf(source.pos to source, target.pos to target)::get)

        assertFalse(source.master.accept)
        assertFalse(target.slave.accept)
        assertFalse(source.master.hasConnection)
        assertFalse(target.slave.hasConnection)
    }

    @Test
    fun `unknown tile record is skipped without desynchronizing following records`() {
        val unknown = Device(Vec3I(0, 0, 0))
        val known = Device(Vec3I(3, 0, 0))
        known.master.accept = false
        val encoded = CableStateCodec.encode(listOf(unknown, known))
        known.master.accept = true

        CableStateCodec.apply(encoded, listOf(known)) { if (it == known.pos) known else null }

        assertFalse(known.master.accept)
    }

    @Test
    fun `restore does not depend on target tile record order`() {
        val source = Device(Vec3I(1, 0, 0))
        val target = Device(Vec3I(2, 0, 0))
        source.master.tryConnectTo(sequenceOf(target to target.slave))
        val encoded = CableStateCodec.encode(listOf(source, target))

        source.master.disconnect()
        target.slave.accept = false
        CableStateCodec.apply(encoded, listOf(source, target), mapOf(source.pos to source, target.pos to target)::get)

        assertTrue(target.slave.accept)
        assertSame(target, source.master.connection?.slaveTile)
    }

    @Test
    fun `radar fixed ports exist before a client snapshot touches their getters`() {
        val serverSurface = TileOPS20().apply {
            xCoord = 10
            yCoord = 64
            zCoord = 10
            uykPort.accept = false
        }
        val serverSpy = TileSPY1DV5().apply {
            xCoord = 20
            yCoord = 70
            zCoord = 20
            uykPort.accept = false
        }
        val encoded = CableStateCodec.encode(listOf(serverSurface, serverSpy))

        // Fresh client instances deliberately never access `uykPort` before
        // applying Packet 96. This was the real crash path when the port was lazy.
        val clientSurface = TileOPS20().apply {
            xCoord = 10
            yCoord = 64
            zCoord = 10
        }
        val clientSpy = TileSPY1DV5().apply {
            xCoord = 20
            yCoord = 70
            zCoord = 20
        }
        val clients = listOf(clientSurface, clientSpy)

        CableStateCodec.apply(encoded, clients, clients.associateBy { it.pos }::get)

        assertFalse(clientSurface.uykPort.accept)
        assertFalse(clientSpy.uykPort.accept)
    }

    @Test
    fun `UYQ Packet96 Missile record keeps ADS then WCS and restores mirrored peers in either order`() {
        try {
            val server = uyqPeers()
            server.console.mode = UYQ21Mode.Missile
            Connection(server.console.adsPort, server.ads.uyq21Ports.availablePort(), SignalKind.Gray)
            Connection(server.cd.adsPort, server.ads.cdPort, SignalKind.Gray)

            assertEquals(listOf(2, 0), portShape(server.console))
            assertEquals(listOf(0, 1), portShape(server.ads))
            assertEquals(listOf(1, 0), portShape(server.wcs))
            assertEquals(listOf(5, 2), portShape(server.cd))
            assertEquals(2, server.ads.portContainer.allPorts().third.size, "old LSD plus new UYQ infinity receivers")
            assertEquals(2, server.wcs.portContainer.allPorts().third.size)
            assertEquals(1, server.cd.portContainer.allPorts().third.size)

            for (order in listOf(server.devices, server.devices.reversed())) {
                val encoded = CableStateCodec.encode(order)
                val records = parseUYQRecords(encoded, order)
                val console = records.single { it.name == "TileUYQ21" }
                assertEquals(listOf(PortTag(1, server.ads.pos), PortTag(3)), console.masters,
                    "first master is ADS, second disabled WCS")
                assertEquals(14, console.payloadBytes, "one connected master and one disabled master")
                val ads = records.single { it.name == "TileUYK43_ADS" }
                assertEquals(emptyList<PortTag>(), ads.masters)
                assertEquals(listOf(PortTag(0)), ads.slaves)
                assertEquals(1, ads.payloadBytes, "neither ADS infinity receiver writes bytes")
                val wcs = records.single { it.name == "TileUYK43_WCS" }
                assertEquals(listOf(PortTag(2)), wcs.masters)
                assertEquals(1, wcs.payloadBytes, "new WCS infinity receiver writes no bytes")
                val cd = records.single { it.name == "TileUYK43_CD" }
                assertEquals(listOf(PortTag(2), PortTag(1, server.ads.pos), PortTag(2), PortTag(2), PortTag(2)), cd.masters)
                assertEquals(listOf(PortTag(0), PortTag(0)), cd.slaves)
                assertEquals(19, cd.payloadBytes, "old five masters and two finite slaves only")

                val client = uyqPeers()
                applyUYQ(encoded, client)
                assertSame(client.ads, client.console.adsPort.connection?.slaveTile)
                assertFalse(client.console.wcsPort.accept)
                assertFalse(client.console.wcsPort.hasConnection)
                assertSame(client.cd, client.ads.cdPort.masterTile)
                assertSame(client.console, client.ads.uyq21Ports.connected().single().masterTile)
                assertTrue(client.wcs.uyq21Ports.connected().isEmpty())
                assertEquals(null, client.console.mode, "Packet96 does not invent the separate mode S35 state")
            }
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test
    fun `CIWS Packet96 snapshot restores the exact finite Gray White bridge chain`() {
        try {
            val server = ciwsPeers(remote = false)
            Connection(server.wcs.cdPort, server.cd.wcsPort, SignalKind.Gray)
            Connection(server.bridge.wcsPort, server.wcs.ciwsPorts.availablePort(), SignalKind.Gray)
            Connection(server.ciws.uykPort, server.bridge.ciwsPort, SignalKind.White)
            assertEquals(2, server.wcs.portContainer.allPorts().third.size)

            val encoded = CableStateCodec.encode(server.devices)
            val records = parseUYQRecords(encoded, server.devices)
            assertEquals(14, records.single { it.name == "TileUYK44CIWS" }.payloadBytes,
                "one finite Gray master and one finite White slave; WCS infinity receivers add no bytes")
            assertEquals(13, records.single { it.name == "TileCIWSBlock1B" }.payloadBytes,
                "the CIWS platform retains one finite White master")

            val client = ciwsPeers(remote = true)
            CableStateCodec.apply(encoded, client.devices, client.devices.associateBy(CableDevice::pos)::get)

            assertSame(client.cd, client.wcs.cdPort.connection?.slaveTile)
            assertSame(client.wcs, client.cd.wcsPort.connection?.masterTile)
            assertSame(client.wcs, client.bridge.wcsPort.connection?.slaveTile)
            assertSame(client.bridge, client.wcs.ciwsPorts.connected().single().masterTile)
            assertSame(client.bridge, client.ciws.uykPort.connection?.slaveTile)
            assertSame(client.ciws, client.bridge.ciwsPort.connection?.masterTile)
            assertEquals(2, client.wcs.portContainer.allPorts().third.size)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test
    fun `UYQ Packet96 Gun route then disconnected and empty snapshots clear mirrored links`() {
        try {
            val gun = uyqPeers()
            gun.console.mode = UYQ21Mode.Gun
            Connection(gun.console.wcsPort, gun.wcs.uyq21Ports.availablePort(), SignalKind.Gray)
            Connection(gun.wcs.cdPort, gun.cd.wcsPort, SignalKind.Gray)
            val connected = CableStateCodec.encode(gun.devices)
            val records = parseUYQRecords(connected, gun.devices)
            assertEquals(listOf(PortTag(3), PortTag(1, gun.wcs.pos)),
                records.single { it.name == "TileUYQ21" }.masters)
            assertEquals(listOf(PortTag(1, gun.cd.pos)),
                records.single { it.name == "TileUYK43_WCS" }.masters)
            assertEquals(13, records.single { it.name == "TileUYK43_WCS" }.payloadBytes)
            assertEquals(7, records.single { it.name == "TileUYK43_CD" }.payloadBytes)

            val client = uyqPeers()
            applyUYQ(connected, client)
            assertFalse(client.console.adsPort.accept)
            assertSame(client.wcs, client.console.wcsPort.connection?.slaveTile)
            assertSame(client.console, client.wcs.uyq21Ports.connected().single().masterTile)
            assertSame(client.cd, client.wcs.cdPort.connection?.slaveTile)
            assertTrue(client.ads.uyq21Ports.connected().isEmpty())

            val disconnected = uyqPeers()
            val blank = CableStateCodec.encode(disconnected.devices)
            val blankRecords = parseUYQRecords(blank, disconnected.devices)
            assertEquals(listOf(PortTag(2), PortTag(2)),
                blankRecords.single { it.name == "TileUYQ21" }.masters)
            applyUYQ(blank, client)
            assertTrue(client.console.adsPort.accept)
            assertTrue(client.console.wcsPort.accept)
            assertFalse(client.console.adsPort.hasConnection)
            assertFalse(client.console.wcsPort.hasConnection)
            assertFalse(client.wcs.cdPort.hasConnection)
            assertTrue(client.wcs.uyq21Ports.connected().isEmpty())
            assertTrue(client.ads.uyq21Ports.connected().isEmpty())

            applyUYQ(connected, client)
            assertTrue(client.console.wcsPort.hasConnection)
            val empty = CableStateCodec.encode(emptyList<CableDevice>())
            assertEquals(listOf((-2).toByte()), empty.toList())
            applyUYQ(empty, client)
            assertFalse(client.console.wcsPort.hasConnection)
            assertFalse(client.wcs.cdPort.hasConnection)
            assertTrue(client.wcs.uyq21Ports.connected().isEmpty())
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    private data class UYQPeers(
        val console: TileUYQ21, val ads: TileUYK43_ADS, val wcs: TileUYK43_WCS, val cd: TileUYK43_CD,
    ) {
        val devices: List<CableDevice> get() = listOf(console, ads, wcs, cd)
    }

    private data class CIWSPeers(
        val cd: TileUYK43_CD,
        val wcs: TileUYK43_WCS,
        val bridge: TileUYK44CIWS,
        val ciws: TileCIWSBlock1B,
    ) {
        val devices: List<CableDevice> get() = listOf(cd, wcs, bridge, ciws)
    }

    private fun ciwsPeers(remote: Boolean): CIWSPeers {
        val world = UYQTestWorld(remote)
        val peers = CIWSPeers(TileUYK43_CD(), TileUYK43_WCS(), TileUYK44CIWS(), TileCIWSBlock1B())
        listOf(peers.cd, peers.wcs, peers.bridge, peers.ciws).forEachIndexed { index, tile ->
            world.installLogical(index * 2, 64, 0, tile)
        }
        return peers
    }

    private fun uyqPeers(): UYQPeers {
        val console = TileUYQ21().apply { xCoord = 0; yCoord = 64; zCoord = 0 }
        val ads = TileUYK43_ADS().apply { xCoord = 2; yCoord = 64; zCoord = 0 }
        val wcs = TileUYK43_WCS().apply { xCoord = 4; yCoord = 64; zCoord = 0 }
        val cd = TileUYK43_CD().apply { xCoord = 6; yCoord = 64; zCoord = 0 }
        return UYQPeers(console, ads, wcs, cd)
    }

    private fun portShape(device: CableDevice): List<Int> {
        val (masters, slaves) = device.portContainer!!.allPorts()
        return listOf(masters.size, slaves.size)
    }

    private fun applyUYQ(bytes: ByteArray, peers: UYQPeers) {
        val positions = peers.devices.associateBy(CableDevice::pos)
        CableStateCodec.apply(bytes, peers.devices, positions::get)
    }

    private data class PortTag(val code: Int, val target: Vec3I? = null)
    private data class ParsedRecord(
        val name: String, val position: Vec3I,
        val masters: List<PortTag>, val slaves: List<PortTag>, val payloadBytes: Int,
    )

    /** Independent byte cursor: an extra infinity byte would corrupt the next record sentinel. */
    private fun parseUYQRecords(bytes: ByteArray, devices: List<CableDevice>): List<ParsedRecord> {
        val source = ByteArrayInputStream(bytes)
        val input = DataInputStream(source)
        val records = devices.map { expected ->
            assertEquals(-1, input.readByte().toInt())
            val name = input.readUTF()
            val position = Vec3I(input.readInt(), input.readInt(), input.readInt())
            assertEquals(expected.javaClass.simpleName, name)
            assertEquals(expected.pos, position)
            val start = source.available()
            val (masterPorts, slavePorts) = expected.portContainer!!.allPorts()
            fun tag(): PortTag {
                val code = input.readByte().toInt()
                assertTrue(code in 0..3)
                val target = if (code == 1) Vec3I(input.readInt(), input.readInt(), input.readInt()) else null
                return PortTag(code, target)
            }
            val masters = List(masterPorts.size) { tag() }
            val slaves = List(slavePorts.size) { tag() }
            ParsedRecord(name, position, masters, slaves, start - source.available())
        }
        assertEquals(-2, input.readByte().toInt())
        assertEquals(0, source.available(), "exact end of Packet96 state payload")
        return records
    }
}
