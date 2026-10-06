package mil.usn.asm.machineI.uyk43

import cpw.mods.fml.relauncher.Side
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.TileCable
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar
import mil.usn.asm.radar.ops20.TileOPS20
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.vector.Vec3I
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class NormalPowerGraphTest {
    @AfterEach fun clearGlobalTopology() = TickEventManager.resetCableTickUpdate(false)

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

    @Test fun `installed white surface terminal links only loaded surface radar target`() {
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
                val cable = TileCable(Vec3I(x, 64, 0), CableKind.White)
                world.install(x, 64, 0, cable)
                parts.registerCable(cable)
            }
            parts.updateCable()
            TickEventManager.resetCableTickUpdate(false)
            assertSame(cd, terminal.cdPort.connection?.slaveTile)
            assertSame(terminal, radar.uykPort.connection?.slaveTile)
            assertEquals(listOf(radar), cd.getNormalPowerTiles())
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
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
