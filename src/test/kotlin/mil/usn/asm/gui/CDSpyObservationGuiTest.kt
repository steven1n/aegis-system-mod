package mil.usn.asm.gui

import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.enums.ActsMode
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.BitSet
import java.io.File

class CDSpyObservationGuiTest {
    private data class Fixture(val world: UYQTestWorld, val cd: TileUYK43_CD, val terminal: TileUYK43_SPY1D)

    private fun fixture(): Fixture {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        val terminal = TileUYK43_SPY1D()
        world.installLogical(0, 64, 0, cd)
        world.installLogical(1, 64, 0, terminal)
        Connection(cd.spyPort, terminal.cdPort, SignalKind.Gray)
        return Fixture(world, cd, terminal)
    }

    @Test
    fun `CD-only row and support stay inside original child and leave radar warning position intact`() {
        val source = File("src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt").readText()
        assertTrue(source.contains("Connected SPY : ${'$'}{spyView.facingBits}"), "the row renders the BitSet value")
        assertTrue(source.contains("SPY power last received:"))
        assertTrue(source.contains("Loaded-local projection only"))
        assertTrue(source.contains("font.getStringWidth(candidate) > 200"))
        assertTrue(source.contains("Please Connect Radar by Cable!!"))
        assertTrue(source.contains("170, 90, 16734810"), "original radar warning coordinate and color stay fixed")
    }

    @Test
    fun `CD view preserves powered BitSet semantics and reports loaded projection only`() {
        val (world, cd, terminal) = fixture()
        assertNull(cdSpyObservationView(world, cd, { 10L }), "default power is not a receipt")

        terminal.recordPowerObservation(false, 8)
        val off = cdSpyObservationView(world, cd, { 10L })!!
        assertFalse(off.power)
        assertEquals(BitSet(), off.facingBits, "confirmed power OFF yields original empty BitSet")
        assertEquals(2L, off.age)

        terminal.power = true
        terminal.recordPowerObservation(true, 8)
        assertNull(cdSpyObservationView(world, cd, { 10L }), "true with no visible arrays is unavailable")

        val first = TileSPY1DV5().also { world.installLogical(2, 64, 0, it); world.metadata(2, 64, 0, 1) }
        val second = TileSPY1DV5().also { world.installLogical(3, 64, 0, it); world.metadata(3, 64, 0, 1) }
        Connection(first.uykPort, terminal.availableRadarPort(), SignalKind.Gray)
        Connection(second.uykPort, terminal.availableRadarPort(), SignalKind.Gray)
        val on = cdSpyObservationView(world, cd, { 10L })!!
        assertTrue(on.power)
        assertEquals("{1}", on.facingBits.toString(), "duplicate faces are BitSet-set semantics, not a count")
        assertNull(cdSpyObservationView(world, cd, { 7L }), "clock reversal is unknown")
        assertNull(cdSpyObservationView(world, cd, { error("GUI clock unavailable") }), "clock failure is unknown")

        terminal.power = true // even an unchanged direct assignment invalidates the old receipt
        assertNull(cdSpyObservationView(world, cd, { 10L }), "setter clears the previous receipt")
    }

    @Test
    fun `projection rejects broken identity unloaded peers and invalid live metadata`() {
        val (world, cd, terminal) = fixture()
        terminal.power = true
        terminal.recordPowerObservation(true, 5)
        val peer = TileSPY1DV5().also { world.installLogical(2, 64, 0, it); world.metadata(2, 64, 0, 2) }
        Connection(peer.uykPort, terminal.availableRadarPort(), SignalKind.Gray)
        assertEquals("{2}", cdSpyObservationView(world, cd, { 6L })?.facingBits.toString())

        val foreignWorld = UYQTestWorld(remote = true)
        val foreign = TileSPY1DV5().also { foreignWorld.installLogical(10, 64, 0, it) }
        Connection(foreign.uykPort, terminal.availableRadarPort(), SignalKind.Gray)
        assertNull(cdSpyObservationView(world, cd, { 6L }), "foreign-world retained peer is unavailable")
        foreign.uykPort.disconnect()
        assertEquals("{2}", cdSpyObservationView(world, cd, { 6L })?.facingBits.toString())

        world.metadata(2, 64, 0, 4)
        assertNull(cdSpyObservationView(world, cd, { 6L }), "invalid live metadata is unavailable")
        world.metadata(2, 64, 0, 2)
        assertEquals("{2}", cdSpyObservationView(world, cd, { 6L })?.facingBits.toString())

        world.chunkLoaded = false
        assertNull(cdSpyObservationView(world, cd, { 6L }))
        assertEquals(0, world.tileLookupsWhileUnloaded)
        world.chunkLoaded = true

        world.installLogical(2, 64, 0, TileSPY1DV5())
        assertNull(cdSpyObservationView(world, cd, { 6L }), "retained connection to a replaced peer is unavailable")

        assertNull(cdSpyObservationView(world, cd, { 6L }, { _, _, _, _ -> error("lookup unavailable") }),
            "lookup failures in the production projection stay Unknown")

        val actsCD = TileUYK43_CD().apply { actsMode = ActsMode.ACTS }
        world.installLogical(5, 64, 0, actsCD)
        assertNull(resolveCDSpyTerminal(world, actsCD))
    }

    @Test
    fun `production entry dispatch sends one nearby 71 per CD terminal identity`() {
        val (world, cd, terminal) = fixture()
        val tracker = CDSpyPowerRequestTracker()
        val sent = mutableListOf<TileUYK43_SPY1D>()
        fun dispatch(c: TileUYK43_CD? = cd, x: Double = 1.5,
                     lookup: (net.minecraft.world.World, Int, Int, Int) -> net.minecraft.tileentity.TileEntity? =
                         { target, tx, ty, tz -> target.getTileEntity(tx, ty, tz) }) = dispatchCDSpyPowerReadOnEntry(
            world, c, x, 64.5, 0.5, tracker, lookup,
        ) { sent.add(it) }

        cd.spyPort.disconnect()
        assertFalse(dispatch(), "missing terminal leaves the late first valid pair eligible")
        Connection(cd.spyPort, terminal.cdPort, SignalKind.Gray)
        assertTrue(dispatch())
        repeat(20) { assertFalse(dispatch()) }
        cd.spyPort.disconnect()
        assertFalse(dispatch(), "missing/disconnected terminal sends nothing")
        Connection(cd.spyPort, terminal.cdPort, SignalKind.Gray)
        assertFalse(dispatch(), "reconnection of consumed identity does not resend")

        val replacement = TileUYK43_SPY1D().also { world.installLogical(4, 64, 0, it) }
        cd.spyPort.disconnect()
        Connection(cd.spyPort, replacement.cdPort, SignalKind.Gray)
        assertFalse(dispatch(x = 20.5), "out-of-range identity evaluation is consumed without a send")
        assertFalse(dispatch(x = 4.5), "approaching does not retry before reopen")
        assertEquals(listOf(terminal), sent)

        tracker.clear()
        assertTrue(dispatch(x = 4.5), "reopen permits one fresh evaluation")
        assertEquals(listOf(terminal, replacement), sent)

        tracker.clear()
        assertFalse(dispatch(x = 4.5, lookup = { _, _, _, _ -> error("terminal lookup unavailable") }))
        assertEquals(2, sent.size, "unavailable lookup cannot dispatch a read")
    }
}
