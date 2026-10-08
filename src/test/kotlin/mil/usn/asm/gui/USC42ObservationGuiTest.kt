package mil.usn.asm.gui

import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineO.usc42.TileUSC42
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class USC42ObservationGuiTest {
    private data class Fixture(val world: UYQTestWorld, val cd: TileUYK43_CD,
                               val link: TileUYK43_LINK, val bridge: TileUYK44DataLINK11,
                               val usc: TileUSC42)

    private fun fixture(): Fixture {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        val link = TileUYK43_LINK()
        val bridge = TileUYK44DataLINK11()
        val usc = TileUSC42()
        listOf(cd, link, bridge, usc).forEachIndexed { index, tile -> world.installLogical(index, 64, 0, tile) }
        Connection(cd.linkPort, link.cdPort, SignalKind.Gray)
        Connection(bridge.uyk43Port, link.uyk44Port, SignalKind.Gray)
        Connection(usc.uykPort, bridge.usc42Port, SignalKind.White)
        return Fixture(world, cd, link, bridge, usc)
    }

    @Test fun `both pages require complete reciprocal loaded NORMAL route and qualified receipt`() {
        val f = fixture()
        assertSame(f.usc, resolveLoadedCDUSC(f.world, f.cd))
        assertSame(f.usc, resolveLoadedLINKUSC(f.world, f.link))
        assertEquals(USC42ObservationView(null, null), usc42ObservationView(f.usc) { 10L })
        f.usc.recordPowerObservation(false, 8)
        assertEquals(USC42ObservationView(false, 2), usc42ObservationView(f.usc) { 10L })
        assertEquals(USC42ObservationView(null, null), usc42ObservationView(f.usc) { 7L })
        f.usc.power = true
        assertEquals(USC42ObservationView(null, null), usc42ObservationView(f.usc) { 10L })
        f.usc.recordPowerObservation(true, 8)
        assertEquals(USC42ObservationView(true, 2), usc42ObservationView(f.usc) { 10L })
        f.world.chunkLoaded = false
        assertNull(resolveLoadedCDUSC(f.world, f.cd))
        assertEquals(0, f.world.tileLookupsWhileUnloaded)
        f.world.chunkLoaded = true
        f.world.installLogical(3, 64, 0, TileUSC42())
        assertNull(resolveLoadedLINKUSC(f.world, f.link))
    }

    @Test fun `one nearby read per panel and loaded identity without idle or approach retry`() {
        val f = fixture()
        val tracker = USC42EntryRequestTracker()
        val sent = mutableListOf<TileUSC42>()
        val near = { tracker.evaluate(f.cd, resolveLoadedCDUSC(f.world, f.cd), 3.5, 64.5, 0.5) { sent.add(it) } }
        assertTrue(near())
        repeat(20) { assertFalse(near()) }
        assertEquals(listOf(f.usc), sent)
        tracker.clear()
        assertFalse(tracker.evaluate(f.cd, f.usc, 30.0, 64.5, 0.5) { sent.add(it) })
        assertFalse(near(), "approaching consumed identity does not retry")
        tracker.clear()
        assertTrue(near(), "reopen permits a new one-time evaluation")
        assertEquals(2, sent.size)
    }

    @Test fun `actual Power page toggle callback sends nothing until USC receipt is qualified`() {
        val f = fixture()
        val sends = mutableListOf<Boolean>()
        assertNull(qualifiedUSCPower(f.world, f.usc))
        assertFalse(dispatchQualifiedPowerToggle(f.world, f.usc) { sends.add(it) })
        assertTrue(sends.isEmpty())
        f.usc.recordPowerObservation(false, 0)
        assertEquals(false, qualifiedUSCPower(f.world, f.usc))
        assertTrue(dispatchQualifiedPowerToggle(f.world, f.usc) { sends.add(it) })
        assertEquals(listOf(true), sends)
        f.usc.power = true
        assertFalse(dispatchQualifiedPowerToggle(f.world, f.usc, { sends.add(it) }), "direct setter clears qualification")
        assertEquals(1, sends.size)
        f.world.installLogical(3, 64, 0, TileUSC42())
        assertFalse(dispatchQualifiedPowerToggle(f.world, f.usc, { sends.add(it) }), "replaced target cannot dispatch")
    }

    @Test fun `bundled Unicode glyph widths keep maximum radar and SPY ages in separate child rows`() {
        val glyphs = requireNotNull(javaClass.classLoader.getResourceAsStream("assets/minecraft/font/glyph_sizes.bin")) {
            "the bundled Minecraft Unicode glyph metrics must be on the test classpath"
        }.use { it.readBytes() }
        assertEquals(65536, glyphs.size)
        val unicodeWidth: (String) -> Int = { text ->
            text.fold(0) { width, char ->
                val charWidth = if (char == ' ') 4 else {
                    val glyph = glyphs[char.code].toInt() and 0xff
                    if (glyph == 0) 0 else {
                        var left = glyph ushr 4
                        var right = glyph and 15
                        if (right > 7) { left = 0; right = 15 }
                        (right + 1 - left) / 2 + 1
                    }
                }
                width + charWidth
            }
        }

        val age = requireNotNull(radarObservationAge(0, Long.MAX_VALUE))
        assertEquals(Long.MAX_VALUE, age)
        val radarText = CDObservationSupportLayout.radarAgeText(age)
        val spyText = CDObservationSupportLayout.spyAgeText(age)
        assertEquals(209, unicodeWidth(radarText), "Forge Unicode getStringWidth/getCharWidth fixture")
        val exceedsChildWidth: (String) -> Boolean = { unicodeWidth(it) > CDObservationSupportLayout.childWidth }
        val radar = CDObservationSupportLayout.wrapped(radarText, CDObservationSupportLayout.radarAgeY, exceedsChildWidth)
        val spy = CDObservationSupportLayout.wrapped(spyText, CDObservationSupportLayout.spyAgeY, exceedsChildWidth)
        assertEquals(listOf(130, 140), radar.map { it.y }, "old SPY power y=140 collided here")
        assertEquals(listOf(170, 180), spy.map { it.y })
        assertTrue(radar.last().y + 9 < CDObservationSupportLayout.spyPowerY)
        assertTrue(spy.all { it.y >= CDObservationSupportLayout.spyAgeY })
        assertTrue((radar + spy).all { unicodeWidth(it.text) <= CDObservationSupportLayout.childWidth })

        val occupiedRows = listOf(30, 40, 50, 60, 70, 80, 90, 100,
            CDObservationSupportLayout.sampleLimitY, 120) + radar.map { it.y } +
            CDObservationSupportLayout.spyPowerY + spy.map { it.y }
        val sortedRows = occupiedRows.sorted()
        assertTrue(sortedRows.zipWithNext().all { (a, b) -> b - a >= CDObservationSupportLayout.lineStep })
        assertTrue(sortedRows.last() + 9 <= 190, "last glyph row must fit the original child")
        assertTrue(unicodeWidth("Loaded-only; no sample correlation") <= CDObservationSupportLayout.childWidth)
    }
}
