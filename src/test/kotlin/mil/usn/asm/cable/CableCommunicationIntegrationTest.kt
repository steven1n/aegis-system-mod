package mil.usn.asm.cable

import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar
import mil.usn.asm.radar.ops20.TileOPS20
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.vector.Vec3I
import net.minecraft.tileentity.TileEntity
import kotlin.test.Test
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
