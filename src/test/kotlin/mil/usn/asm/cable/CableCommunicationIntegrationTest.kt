package mil.usn.asm.cable

import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar
import mil.usn.asm.radar.ops20.TileOPS20
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.vector.Vec3I
import net.minecraft.tileentity.TileEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Real migrated device classes exercised through the physical Cable maker and
 * resolver.  No packet, manually-bound port, or visual mask participates.
 */
class CableCommunicationIntegrationTest {
    @Test fun `SPY and UYK43 connect and reconnect through a gray physical cable component`() {
        val spy = TileSPY1DV5().at(0, 64, 0)
        val terminal = TileUYK43_SPY1D().at(3, 64, 0)
        val first = TileCable(Vec3I(1, 64, 0), CableKind.Gray)
        val second = TileCable(Vec3I(2, 64, 0), CableKind.Gray)
        val cables = mutableMapOf(first.pos to first, second.pos to second)
        CableConnectionMaker.rebuildFrom(first, cables::get)

        val resolver = WorldCableConnectionResolver(cables::get, mapOf(spy.pos to spy, terminal.pos to terminal)::get)
        spy.portContainer.resolver = resolver
        spy.doConnectPhase()
        assertTrue(spy.uykPort.hasConnection)
        assertSame(terminal, spy.uykPort.connection?.slaveTile)

        spy.uykPort.disconnect()
        cables.remove(second.pos)
        CableConnectionMaker.rebuildFrom(first, cables::get)
        spy.doConnectPhase()
        assertFalse(spy.uykPort.hasConnection)

        cables[second.pos] = second
        CableConnectionMaker.rebuildFrom(first, cables::get)
        spy.doConnectPhase()
        assertTrue(spy.uykPort.hasConnection)
    }

    @Test fun `surface radar and UYK44 connect through the existing white physical resolver`() {
        val radar = TileOPS20().at(0, 70, 0)
        val terminal = TileUYK44SurfaceRadar().at(3, 70, 0)
        val first = TileCable(Vec3I(1, 70, 0), CableKind.White)
        val second = TileCable(Vec3I(2, 70, 0), CableKind.White)
        val cables = mapOf(first.pos to first, second.pos to second)
        CableConnectionMaker.rebuildFrom(first, cables::get)

        radar.portContainer.resolver = WorldCableConnectionResolver(cables::get, mapOf(radar.pos to radar, terminal.pos to terminal)::get)
        radar.doConnectPhase()
        assertTrue(radar.uykPort.hasConnection)
        assertSame(terminal, radar.uykPort.connection?.slaveTile)
        assertEquals(SignalKind.Gray, terminal.cdPort.signalKind)
        assertEquals(setOf(SignalKind.Gray, SignalKind.White), terminal.info.connectableSignals)
    }

    @Test fun `surface radar uses white sensor leg and gray C and D relay while old white relay is rejected`() {
        val radar = TileOPS20().at(0, 70, 0)
        val terminal = TileUYK44SurfaceRadar().at(3, 70, 0)
        val cd = TileUYK43_CD().at(6, 70, 0)
        val cables = (listOf(1, 2).map { it to CableKind.White } + listOf(4, 5).map { it to CableKind.Gray })
            .associate { (x, kind) -> Vec3I(x, 70, 0) to TileCable(Vec3I(x, 70, 0), kind) }
        CableConnectionMaker.rebuildFrom(cables.getValue(Vec3I(1, 70, 0)), cables::get)
        CableConnectionMaker.rebuildFrom(cables.getValue(Vec3I(4, 70, 0)), cables::get)
        val devices = mapOf(radar.pos to radar, terminal.pos to terminal, cd.pos to cd)
        val resolver = WorldCableConnectionResolver(cables::get, devices::get)
        radar.portContainer?.resolver = resolver
        terminal.portContainer.resolver = resolver
        cd.portContainer?.resolver = resolver
        radar.doConnectPhase()
        terminal.doConnectPhase()
        cd.doConnectPhase()

        assertSame(terminal, radar.uykPort.connection?.slaveTile)
        assertSame(radar, terminal.surfaceRadarPort.masterTile)
        assertSame(cd, terminal.cdPort.connection?.slaveTile)
        assertSame(terminal, cd.surfaceRadarPorts.connected().single().masterTile)

        val blackCables = (listOf(1, 2, 4, 5)).associate { x ->
            Vec3I(x, 70, 0) to TileCable(Vec3I(x, 70, 0), CableKind.Black)
        }
        CableConnectionMaker.rebuildFrom(blackCables.getValue(Vec3I(1, 70, 0)), blackCables::get)
        CableConnectionMaker.rebuildFrom(blackCables.getValue(Vec3I(4, 70, 0)), blackCables::get)
        val blackResolver = WorldCableConnectionResolver(blackCables::get, devices::get)
        radar.portContainer?.resolver = blackResolver
        terminal.portContainer.resolver = blackResolver
        cd.portContainer?.resolver = blackResolver
        radar.doResetPhase()
        terminal.doResetPhase()
        cd.doResetPhase()
        radar.doConnectPhase()
        terminal.doConnectPhase()
        cd.doConnectPhase()
        assertSame(terminal, radar.uykPort.connection?.slaveTile)
        assertSame(cd, terminal.cdPort.connection?.slaveTile)

        val oldWhiteRelay = (4..5).associate { x ->
            Vec3I(x, 70, 0) to TileCable(Vec3I(x, 70, 0), CableKind.White)
        }
        CableConnectionMaker.rebuildFrom(oldWhiteRelay.getValue(Vec3I(4, 70, 0)), oldWhiteRelay::get)
        val whiteResolver = WorldCableConnectionResolver(oldWhiteRelay::get, devices::get)
        terminal.portContainer.resolver = whiteResolver
        cd.portContainer.resolver = whiteResolver
        terminal.doResetPhase()
        cd.doResetPhase()
        terminal.doConnectPhase()
        cd.doConnectPhase()
        assertFalse(terminal.cdPort.hasConnection, "old White-only bridge segment no longer reaches the Gray master")
        assertEquals(listOf(CableKind.White, CableKind.White), oldWhiteRelay.values.map { it.kind })
    }

    @Test fun `physical signal compatibility does not manufacture a logical connection rejected by device type`() {
        val spy = TileSPY1DV5().at(0, 64, 0)
        val incompatibleTerminalRole = TileUYK43_CD().at(3, 64, 0)
        val first = TileCable(Vec3I(1, 64, 0), CableKind.Gray)
        val second = TileCable(Vec3I(2, 64, 0), CableKind.Gray)
        val cables = mapOf(first.pos to first, second.pos to second)
        CableConnectionMaker.rebuildFrom(first, cables::get)

        spy.portContainer.resolver = WorldCableConnectionResolver(
            cables::get,
            mapOf(spy.pos to spy, incompatibleTerminalRole.pos to incompatibleTerminalRole)::get,
        )
        spy.doConnectPhase()
        assertFalse(spy.uykPort.hasConnection)
    }

    private fun <T> T.at(x: Int, y: Int, z: Int): T where T : TileEntity = apply {
        xCoord = x
        yCoord = y
        zCoord = z
    }
}
