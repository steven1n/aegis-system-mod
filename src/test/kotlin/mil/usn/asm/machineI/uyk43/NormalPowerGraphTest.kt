package mil.usn.asm.machineI.uyk43

import cpw.mods.fml.relauncher.Side
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.TileCable
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar
import mil.usn.asm.radar.ops20.TileOPS20
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.machineI.uyk44.TileUYK44CIWS
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import mil.usn.asm.vector.Vec3I
import net.minecraft.tileentity.TileEntity
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class NormalPowerGraphTest {
    @AfterEach fun clearGlobalTopology() = TickEventManager.resetCableTickUpdate(false)

    @Test fun `normal graph admits reciprocal gray WCS white CIWS platform only`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        val wcs = TileUYK43_WCS()
        val bridge = TileUYK44CIWS()
        val ciws = TileCIWSBlock1B()
        world.install(0, 64, 0, cd)
        world.install(1, 64, 0, wcs)
        world.install(2, 64, 0, bridge)
        world.install(3, 64, 0, ciws)
        Connection(wcs.cdPort, cd.wcsPort, SignalKind.Gray)
        Connection(bridge.wcsPort, wcs.ciwsPorts.availablePort(), SignalKind.Gray)
        Connection(ciws.uykPort, bridge.ciwsPort, SignalKind.White)
        assertEquals(listOf(ciws), NormalPowerGraph.collect(cd))
        assertTrue(NormalPowerGraph.allowedTarget(ciws))
    }

    @Test fun `installed physical ADS CD terminal and array are exact NORMAL power members`() {
        val fixture = Fixture()
        fixture.reconcile()
        assertSame(fixture.ads, fixture.console.adsPort.connection?.slaveTile)
        assertSame(fixture.cd, fixture.ads.cdPort.masterTile)
        assertSame(fixture.terminal, fixture.cd.spyPort.connection?.slaveTile)
        assertSame(fixture.array, fixture.terminal.connectedRadars.single())
        assertEquals(listOf(fixture.terminal, fixture.array), fixture.cd.getNormalPowerTiles())
    }

    @Test fun `dirty and removed physical cable deny a still reciprocal logical link`() {
        val fixture = Fixture()
        fixture.reconcile()
        assertNotNull(fixture.cd.getNormalPowerTiles())
        TickEventManager.setUpdate()
        assertNull(fixture.cd.getNormalPowerTiles())
        fixture.removeCable(5)
        // The cable graph is broken before the stale logical connection has reconciled.
        assertNull(fixture.cd.getNormalPowerTiles())
        fixture.reconcile()
        assertTrue(fixture.cd.getNormalPowerTiles().orEmpty().isEmpty())
    }

    @Test fun `same coordinate target replacement cannot be accepted as the old graph member`() {
        val fixture = Fixture()
        fixture.reconcile()
        assertTrue(fixture.cd.getNormalPowerTiles().orEmpty().contains(fixture.terminal))
        fixture.world.install(6, 64, 0, TileUYK43_SPY1D())
        assertNull(fixture.cd.getNormalPowerTiles())
    }

    @Test fun `installed SPY mode to None clears both old peers and a later replacement reconnects`() {
        val fixture = Fixture()
        fixture.reconcile()
        assertSame(fixture.terminal, fixture.cd.spyPort.connection?.slaveTile)
        assertSame(fixture.terminal, fixture.array.uykPort.connection?.slaveTile)

        fixture.terminal.mode = UYK43Type.None
        assertTrue(fixture.terminal.isInvalid)
        assertEquals(UYK43Type.None, fixture.world.getTileEntity(6, 64, 0)?.let { (it as TileUYK43).mode })
        fixture.reconcile()
        assertNull(fixture.cd.spyPort.connection)
        assertNull(fixture.array.uykPort.connection)
        assertTrue(fixture.cd.getNormalPowerTiles().orEmpty().isEmpty())

        val replacement = UYK43Type.SPY1.createTE() as TileUYK43_SPY1D
        fixture.world.install(6, 64, 0, replacement)
        fixture.parts.unRegisterCableTickUpdate(fixture.terminal)
        fixture.parts.registerCableTickUpdate(replacement)
        fixture.reconcile()
        val installed = fixture.world.getTileEntity(6, 64, 0) as TileUYK43_SPY1D
        assertSame(installed, fixture.cd.spyPort.connection?.slaveTile)
        assertSame(installed, fixture.array.uykPort.connection?.slaveTile)
        assertEquals(listOf(installed, fixture.array), fixture.cd.getNormalPowerTiles())
    }

    @Test fun `installed gray surface relay and white sensor leg contribute loaded antenna to C and D`() {
        TickEventManager.resetCableTickUpdate(false)
        try {
            val world = UYQTestWorld()
            val parts = TickEventManager.SidedParts(Side.SERVER)
            val cd = TileUYK43_CD()
            val terminal = TileUYK44SurfaceRadar()
            val radar = TileOPS20()
            world.install(0, 64, 0, cd)
            world.install(2, 64, 0, terminal)
            world.install(4, 64, 0, radar)
            listOf(cd, terminal, radar).forEach(parts::registerCableTickUpdate)
            for (x in listOf(1, 3)) {
                val cable = TileCable(Vec3I(x, 64, 0), if (x == 1) CableKind.Gray else CableKind.White)
                world.install(x, 64, 0, cable)
                parts.registerCable(cable)
            }
            parts.updateCable()
            TickEventManager.resetCableTickUpdate(false)
            assertSame(cd, terminal.cdPort.connection?.slaveTile)
            assertSame(terminal, radar.uykPort.connection?.slaveTile)
            assertEquals(listOf(radar), cd.getNormalPowerTiles())
            radar.power = true
            assertTrue(cd.getThisRadarEnabled())
            assertEquals(listOf(radar), cd.getRadarSysteminfo().radarAntennas)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test fun `logical client fixture accepts 512 nodes and fails closed at 513 including a cycle`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        world.install(0, 64, 0, cd)
        val nodes = (1..511).map { GraphNode().also { node -> world.install(it, 64, 0, node) } }
        val firstPort = MasterPort<TileUYK43_CD, GraphNode>(cd)
        cd.portContainer.registerMaster(firstPort)
        Connection(firstPort, nodes.first().fromCD, SignalKind.Gray)
        nodes.zipWithNext().forEach { (from, to) -> Connection(from.forward, to.backward, SignalKind.Gray) }
        // The last node's spare port closes a cycle without increasing the node count.
        val cyclePort = MasterPort<GraphNode, GraphNode>(nodes.last())
        nodes.last().portContainer.registerMaster(cyclePort)
        val cycleReceiver = SlavePort<GraphNode, GraphNode>(nodes.first())
        nodes.first().portContainer.registerSlave(cycleReceiver)
        Connection(cyclePort, cycleReceiver, SignalKind.Gray)
        assertEquals(emptyList<TileEntity>(), NormalPowerGraph.collect(cd))

        val overflow = GraphNode()
        world.install(512, 64, 0, overflow)
        val extraPort = MasterPort<GraphNode, GraphNode>(nodes.last())
        nodes.last().portContainer.registerMaster(extraPort)
        Connection(extraPort, overflow.backward, SignalKind.Gray)
        assertNull(NormalPowerGraph.collect(cd))
    }

    @Test fun `logical client fixture accepts 2048 incident edges and fails at 2049`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        val hub = GraphNode()
        world.install(0, 64, 0, cd)
        world.install(1, 64, 0, hub)
        repeat(1024) {
            val master = MasterPort<TileUYK43_CD, GraphNode>(cd)
            val slave = SlavePort<GraphNode, TileUYK43_CD>(hub)
            cd.portContainer.registerMaster(master)
            hub.portContainer.registerSlave(slave)
            Connection(master, slave, SignalKind.Gray)
        }
        assertEquals(emptyList<TileEntity>(), NormalPowerGraph.collect(cd))
        val excess = MasterPort<TileUYK43_CD, GraphNode>(cd)
        val receiver = SlavePort<GraphNode, TileUYK43_CD>(hub)
        cd.portContainer.registerMaster(excess)
        hub.portContainer.registerSlave(receiver)
        Connection(excess, receiver, SignalKind.Gray)
        assertNull(NormalPowerGraph.collect(cd))
    }

    @Test fun `logical client fixture accepts 128 real radar targets and fails at 129`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        world.install(0, 64, 0, cd)
        val targets = (1..128).map { index ->
            val terminal = TileUYK44SurfaceRadar()
            val radar = TileOPS20()
            world.install(index * 2 - 1, 64, 0, terminal)
            world.installLogical(index * 2, 64, 0, radar)
            Connection(terminal.cdPort, cd.surfaceRadarPorts.availablePort(), terminal.cdPort.signalKind)
            Connection(radar.uykPort, terminal.surfaceRadarPort, SignalKind.White)
            radar
        }
        assertEquals(targets, NormalPowerGraph.collect(cd))
        val excessTerminal = TileUYK44SurfaceRadar()
        val excessRadar = TileOPS20()
        world.install(257, 64, 0, excessTerminal)
        world.installLogical(258, 64, 0, excessRadar)
        Connection(excessTerminal.cdPort, cd.surfaceRadarPorts.availablePort(), excessTerminal.cdPort.signalKind)
        Connection(excessRadar.uykPort, excessTerminal.surfaceRadarPort, SignalKind.White)
        assertNull(NormalPowerGraph.collect(cd))
    }

    /** Test-only logical vertices; the other fixtures above prove physical server reachability. */
    private class GraphNode : TileEntity(), CableDevice {
        override val info = CableConnectableInfo(setOf(SignalKind.Gray))
        override val pos get() = Vec3I(xCoord, yCoord, zCoord)
        val fromCD = SlavePort<GraphNode, TileUYK43_CD>(this)
        val backward = SlavePort<GraphNode, GraphNode>(this)
        val forward = MasterPort<GraphNode, GraphNode>(this)
        override val portContainer = PortsContainer(this, fromCD, backward, forward)
    }

    private class Fixture {
        val world = UYQTestWorld()
        val parts = TickEventManager.SidedParts(Side.SERVER)
        val console = TileUYQ21()
        val ads = TileUYK43_ADS()
        val cd = TileUYK43_CD()
        val terminal = TileUYK43_SPY1D()
        val array = TileSPY1DV5()
        private val cables = mutableMapOf<Int, TileCable>()

        init {
            TickEventManager.resetCableTickUpdate(false)
            listOf(console, ads, cd, terminal, array).forEachIndexed { index, tile ->
                world.install(index * 2, 64, 0, tile)
                parts.registerCableTickUpdate(tile)
            }
            for (x in listOf(1, 3, 5, 7)) {
                TileCable(Vec3I(x, 64, 0), CableKind.Gray).also {
                    cables[x] = it
                    world.install(x, 64, 0, it)
                    parts.registerCable(it)
                }
            }
            TickEventManager.resetCableTickUpdate(false)
        }

        fun reconcile() {
            parts.setUpdate()
            parts.updateCable()
            TickEventManager.resetCableTickUpdate(false)
        }

        fun removeCable(x: Int) {
            world.remove(x, 64, 0)
            cables.remove(x)
        }
    }
}
