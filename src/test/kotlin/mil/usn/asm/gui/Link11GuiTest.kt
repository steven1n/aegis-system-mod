package mil.usn.asm.gui

import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.gui.newGui.buttons.NCustomGuiButtonWCSB
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File

class Link11GuiTest {
    @Test fun `LINK notice palette preserves original five outline states`() {
        assertEquals(0, NCustomGuiButtonWCSB.paletteIndex(false, true, true))
        assertEquals(1, NCustomGuiButtonWCSB.paletteIndex(true, false, false))
        assertEquals(2, NCustomGuiButtonWCSB.paletteIndex(true, true, false))
        assertEquals(3, NCustomGuiButtonWCSB.paletteIndex(true, false, true))
        assertEquals(4, NCustomGuiButtonWCSB.paletteIndex(true, true, true))
        assertEquals(0xFF808080.toInt(), NCustomGuiButtonWCSB.paletteColor(false, false, false))
        assertEquals(0xFFB0CC00.toInt(), NCustomGuiButtonWCSB.paletteColor(true, false, true))
    }

    @Test fun `original width accommodates Generate and Open without scaling`() {
        val glyphs = requireNotNull(javaClass.classLoader.getResourceAsStream("assets/minecraft/font/glyph_sizes.bin"))
            .use { it.readBytes() }
        val width = { label: String ->
            label.fold(0) { total, char ->
                if (char == ' ') total + 4 else {
                    val glyph = glyphs[char.code].toInt() and 0xff
                    if (glyph == 0) total else {
                        var left = glyph ushr 4
                        var right = glyph and 15
                        if (right > 7) { left = 0; right = 15 }
                        total + (right + 1 - left) / 2 + 1
                    }
                }
            }
        }
        assertEquals(59, width("Generate & Open"))
        assertTrue(width("Generate & Open") <= 60)
        val source = File("src/main/kotlin/mil/usn/asm/gui/newGui/buttons/NCustomGuiButtonWCSB.kt").readText()
        assertTrue(source.contains("xPosition + (width - font.getStringWidth(displayString)) / 2"))
        assertFalse(source.contains("glScalef"), "source labels are centered at their original size")
    }

    @Test fun `LINK panel shows Unknown until qualified receipt and clears on new binding`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        val link = TileUYK43_LINK()
        world.installLogical(0, 64, 0, cd)
        world.installLogical(2, 64, 0, link)
        val panel = Link11ModePanel()

        assertTrue(panel.enter(link, cd))
        assertEquals("Channel: Unknown", panel.observed(10))
        assertEquals(Link11ModePanel.Form.START, panel.form())
        cd.recordLink11Observation(Link11Mode.Open, 44, 8)
        assertEquals("Open (Owner) 44; last received 2 ticks ago", panel.observed(10))
        assertEquals(Link11ModePanel.Form.OPENING, panel.form())
        panel.choose(Link11ModePanel.Form.JOINING)
        assertEquals(Link11ModePanel.Form.JOINING, panel.form())
        assertTrue(panel.enter(link, TileUYK43_CD()))
        assertEquals("Channel: Unknown", panel.observed(10))
        assertEquals(Link11ModePanel.Form.START, panel.form())
    }

    @Test fun `keypad bounds clear reset and same receipt preserve selected editing form`() {
        val keypad = NumericKeypadGuiElement()
        assertTrue((1..6).all { keypad.number(it) })
        assertEquals(123456, keypad.value)
        assertFalse(keypad.number(7), "the seventh digit cannot overflow the six-digit channel")
        assertFalse(keypad.number(-1))
        keypad.resetOnInput = true
        assertTrue(keypad.number(9))
        assertEquals(9, keypad.value)
        assertFalse(keypad.resetOnInput)
        keypad.clear()
        assertEquals(0, keypad.value)

        val panel = Link11ModePanel()
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        val link = TileUYK43_LINK()
        world.installLogical(0, 64, 0, cd)
        world.installLogical(2, 64, 0, link)
        panel.enter(link, cd)
        cd.recordLink11Observation(Link11Mode.Open, 44, 8)
        panel.form()
        panel.choose(Link11ModePanel.Form.JOINING)
        cd.recordLink11Observation(Link11Mode.Open, 44, 9)
        assertEquals(Link11ModePanel.Form.JOINING, panel.form(),
            "a fresh receipt with the same effective mode/channel does not cancel editing")
        cd.recordLink11Observation(Link11Mode.Join, 44, 10)
        assertEquals(Link11ModePanel.Form.JOINING, panel.form())
        assertEquals("Joined 44; last received 0 ticks ago", panel.observed(10))
        assertEquals("Channel: Unknown", panel.observed(9), "clock reversal fails closed")

        panel.showNotice("81: channel unavailable", 100)
        assertEquals("81: channel unavailable", panel.visibleNotice(100))
        assertNull(panel.visibleNotice(221), "notice expires after its bounded lifetime")
        panel.showNotice("x".repeat(200), 300)
        assertEquals(120, panel.visibleNotice(300)?.length)
        panel.clear()
        assertNull(panel.visibleNotice(300))
    }
}
