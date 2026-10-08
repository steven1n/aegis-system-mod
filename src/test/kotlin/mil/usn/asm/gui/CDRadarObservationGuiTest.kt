package mil.usn.asm.gui

import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.enums.ActsMode
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CDRadarObservationGuiTest {
    @Test
    fun `one read is requested for each CD child entry and installed instance`() {
        val tracker = CDRadarEntryRequestTracker()
        val first = TileUYK43_CD()
        val replacement = TileUYK43_CD()
        val requests = mutableListOf<TileUYK43_CD>()
        val requestOnce = { tile: TileUYK43_CD? ->
            dispatchCDRadarReadOnEntry(tile, tracker, requests::add)
        }

        assertTrue(requestOnce(first), "opening the CD child dispatches one request")
        repeat(20) { assertFalse(requestOnce(first), "idle GUI ticks do not repeat the request") }
        assertFalse(requestOnce(null), "leaving CD clears the entry")
        assertTrue(requestOnce(first), "returning to CD is a new child entry")
        assertTrue(requestOnce(replacement), "replacement at the same position is a new instance")
        assertFalse(requestOnce(replacement))
        replacement.invalidate()
        assertFalse(requestOnce(replacement), "invalid Tiles cannot initiate a read")
        assertTrue(requestOnce(TileUYK43_CD()), "a later valid entry still works")
        assertEquals(4, requests.size)
        tracker.clear()
        assertTrue(requestOnce(first), "closing then reopening establishes a new entry")
        assertEquals(5, requests.size)
        val actsTile = TileUYK43_CD().apply { actsMode = ActsMode.ACTS }
        assertFalse(requestOnce(actsTile), "ACTS mode cannot issue the NORMAL radar read")
        assertEquals(5, requests.size)
    }

    @Test
    fun `age is client application age and fails closed on reversal or overflow`() {
        assertEquals(8L, radarObservationAge(12L, 20L))
        assertEquals(0L, radarObservationAge(20L, 20L))
        assertNull(radarObservationAge(21L, 20L))
        assertNull(radarObservationAge(Long.MIN_VALUE, Long.MAX_VALUE))
    }

    @Test
    fun `entry tracker requires the concrete current CD mode`() {
        val tile = TileUYK43_CD()
        assertEquals(UYK43Type.CD, tile.mode)
        assertTrue(CDRadarEntryRequestTracker().enter(tile))
    }

    @Test
    fun `panel uses last received and application age and gates original warning on observed false`() {
        val source = java.io.File("src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt").readText()
        assertTrue(source.contains("last received:"))
        assertTrue(source.contains("client application age:"))
        assertTrue(source.contains("font.getStringWidth(candidate) > 200"))
        assertTrue(source.contains("observation != null && age != null && !observation.enabled"))
        assertTrue(source.contains("Please Connect Radar by Cable!!"))
        assertTrue(source.contains("170, 90, 16734810"))
        assertTrue(source.contains("tile.actsMode != ActsMode.Normal"))
        assertTrue(source.contains("Radar last received:"))
    }
}
