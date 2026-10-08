package mil.usn.asm.gui

import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.gui.newGui.buttons.NCustomGuiButtonWCSB
import mil.usn.asm.gui.newGui.buttons.NGuiButton
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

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
        val width = ::glyphWidth
        assertEquals(59, width("Generate & Open"))
        assertTrue(width("Generate & Open") <= 60)
        assertTrue(width("Channel Open") <= 60)
        assertTrue(width("Join Channel") <= 60)
        assertTrue(width("Channel Close") <= 60)
        assertTrue(width("Defect Channel") <= 60)
    }

    @Test fun `renderer layout restores original button kinds dimensions and hosted keypad offsets`() {
        val start = Link11GuiLayout.buttons(Link11ModePanel.Form.START)
        val opening = Link11GuiLayout.buttons(Link11ModePanel.Form.OPENING)
        val joining = Link11GuiLayout.buttons(Link11ModePanel.Form.JOINING)

        assertEquals(listOf(60 to 20, 60 to 20), start.map { it.width to it.height })
        assertTrue(start.all { it.kind == Link11ButtonKind.WCSB })
        assertEquals(60 to 20, opening.single { it.id == Link11ButtonIds.GENERATE }.let { it.width to it.height })
        assertEquals(40 to 20, joining.single { it.id == Link11ButtonIds.ENTER }.let { it.width to it.height })
        assertEquals(Link11ButtonKind.WCSB, joining.single { it.id == Link11ButtonIds.ENTER }.kind)

        val digits = joining.filter { it.id in Link11ButtonIds.DIGIT_BASE..Link11ButtonIds.DIGIT_BASE + 9 }
        assertEquals(10, digits.size)
        assertTrue(digits.all { it.kind == Link11ButtonKind.STANDARD && it.width == 20 && it.height == 20 })
        assertEquals(setOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9), digits.map { it.id - Link11ButtonIds.DIGIT_BASE }.toSet())
        val clear = joining.single { it.id == Link11ButtonIds.CLEAR }
        assertEquals(Link11ButtonKind.STANDARD, clear.kind)
        assertEquals(40 to 20, clear.width to clear.height)
        assertEquals(145 to 130, clear.x to clear.y, "offsetForM=(20,60) hosted at x=125,y=70")
        assertEquals(295, Link11GuiLayout.hostX(125))
        assertEquals(100, Link11GuiLayout.hostY(70))
        assertEquals(250, Link11GuiLayout.hostX(joining.single { it.id == Link11ButtonIds.ENTER }.x))
        assertEquals(160, Link11GuiLayout.hostY(joining.single { it.id == Link11ButtonIds.ENTER }.y))
        assertEquals(230, Link11GuiLayout.hostX(opening.single { it.id == Link11ButtonIds.GENERATE }.x))
        assertEquals(150, Link11GuiLayout.hostY(opening.single { it.id == Link11ButtonIds.GENERATE }.y))
        assertFalse(joining.any { it.label == "+/-" || it.label == "±" })
    }

    @Test fun `production layouts stay inside child host and avoid status input and button collisions`() {
        Link11ModePanel.Form.values().forEach { form ->
            val buttons = Link11GuiLayout.buttons(form)
            buttons.forEach { button ->
                assertTrue(button.x >= 0 && button.y >= 0)
                assertTrue(button.x + button.width <= Link11GuiLayout.childWidth, "$form $button exceeds child width")
                assertTrue(button.y + button.height <= Link11GuiLayout.childHeight, "$form $button exceeds child height")
                val hostX = Link11GuiLayout.hostX(button.x)
                val hostY = Link11GuiLayout.hostY(button.y)
                assertTrue(hostX >= 0 && hostY >= 0)
                assertTrue(hostX + button.width <= Link11GuiLayout.hostWidth, "$form $button exceeds host width")
                assertTrue(hostY + button.height <= Link11GuiLayout.hostHeight, "$form $button exceeds host height")
                assertTrue(glyphWidth(button.label) <= button.width, "$form label does not fit: ${button.label}")
            }
            buttons.indices.forEach { leftIndex ->
                ((leftIndex + 1) until buttons.size).forEach { rightIndex ->
                    assertFalse(overlaps(buttons[leftIndex], buttons[rightIndex]),
                        "$form buttons overlap: ${buttons[leftIndex]} / ${buttons[rightIndex]}")
                }
            }
            // Existing LINK/USC rows occupy child y=0..60; forms begin below them.
            val status = Link11UiRect(0, 0, Link11GuiLayout.childWidth, 70)
            buttons.forEach { assertFalse(overlaps(it, status), "$form action overlaps observed status: $it") }
        }

        val joining = Link11GuiLayout.buttons(Link11ModePanel.Form.JOINING)
        val channelValue = Link11UiRect(10, 120, glyphWidth("Channel: 999999"), 8)
        assertFalse(overlaps(channelValue, joining.single { it.id == Link11ButtonIds.ENTER }))
        assertFalse(overlaps(channelValue, joining.single { it.id == Link11ButtonIds.CLEAR }))
        assertTrue(glyphWidth("999999") <= 60)
        val agePanel = Link11ModePanel()
        val ageWorld = UYQTestWorld(remote = true)
        val ageCD = TileUYK43_CD()
        val ageLink = TileUYK43_LINK()
        ageWorld.installLogical(0, 64, 0, ageCD)
        ageWorld.installLogical(2, 64, 0, ageLink)
        assertTrue(agePanel.enter(ageLink, ageCD))
        ageCD.recordLink11Observation(Link11Mode.Open, 999999, 0)
        val maxAgeText = agePanel.observed(Long.MAX_VALUE)
        val maxAgeLines = CDObservationSupportLayout.wrapped(
            maxAgeText, 0,
        ) { glyphWidth(it) > 200 }
        assertEquals("Open (Owner) 999999; last received ${Long.MAX_VALUE} ticks ago", maxAgeText)
        assertTrue(maxAgeLines.isNotEmpty())
        assertTrue(maxAgeLines.all { glyphWidth(it.text) <= 200 })

        val notices = listOf(
            listOf("Your select Channel Number is not Open!!", "Check Input Channel Number!"),
            listOf("Your select Channel Owner is too Far!!", "So you can't Join Channel."),
        )
        assertEquals(listOf(149, 102), notices[0].map(::glyphWidth))
        assertEquals(listOf(141, 96), notices[1].map(::glyphWidth))
        notices.flatten().forEach { assertTrue(glyphWidth(it) <= Link11GuiLayout.childWidth) }
        assertTrue(195 + (notices[0].size - 1) * 10 + 8 <= Link11GuiLayout.hostHeight)
        assertTrue(Link11GuiLayout.childHostX + Link11GuiLayout.childWidth <= Link11GuiLayout.hostWidth)
    }

    @Test fun `rendered standard and outlined kinds are the existing accepted button classes`() {
        Link11ModePanel.Form.values().flatMap { Link11GuiLayout.buttons(it) }.forEach { spec ->
            val rendered = createLink11Button(spec,
                Link11GuiLayout.hostX(spec.x), Link11GuiLayout.hostY(spec.y))
            assertEquals(spec.id, rendered.id)
            assertEquals(spec.width, rendered.width)
            assertEquals(spec.height, rendered.height)
            assertEquals(spec.label, rendered.displayString)
            assertEquals(Link11GuiLayout.hostX(spec.x), rendered.xPosition)
            assertEquals(Link11GuiLayout.hostY(spec.y), rendered.yPosition)
            when (spec.kind) {
                Link11ButtonKind.WCSB -> assertTrue(rendered is NCustomGuiButtonWCSB)
                Link11ButtonKind.STANDARD -> assertTrue(rendered is NGuiButton && rendered !is NCustomGuiButtonWCSB)
            }
        }
    }

    @Test fun `form rebuild and init ownership retains selectors and replaces every LINK control`() {
        val selectors = listOf(1, 2, 3, 4, 5)
        var currentIds = selectors + Link11GuiLayout.buttons(Link11ModePanel.Form.JOINING).map { it.id }
        listOf(Link11ModePanel.Form.START, Link11ModePanel.Form.OPENING, Link11ModePanel.Form.JOINING,
            Link11ModePanel.Form.JOINING).forEach { form ->
            currentIds = currentIds.filterNot { Link11ButtonIds.owns(it) } + Link11GuiLayout.buttons(form).map { it.id }
            assertEquals(selectors, currentIds.filterNot { Link11ButtonIds.owns(it) }, "mode selectors survive $form rebuild")
            assertEquals(Link11GuiLayout.buttons(form).map { it.id }.toSet(),
                currentIds.filter { Link11ButtonIds.owns(it) }.toSet(), "$form has no stale keypad or missing action")
        }
    }

    private fun overlaps(a: Link11UiRect, b: Link11UiRect): Boolean =
        a.x < b.x + b.width && b.x < a.x + a.width && a.y < b.y + b.height && b.y < a.y + a.height

    private fun overlaps(a: Link11ButtonLayout, b: Link11ButtonLayout): Boolean =
        overlaps(Link11UiRect(a.x, a.y, a.width, a.height), Link11UiRect(b.x, b.y, b.width, b.height))

    private fun overlaps(button: Link11ButtonLayout, rect: Link11UiRect): Boolean =
        overlaps(Link11UiRect(button.x, button.y, button.width, button.height), rect)

    private fun overlaps(rect: Link11UiRect, button: Link11ButtonLayout): Boolean = overlaps(button, rect)

    private data class Link11UiRect(val x: Int, val y: Int, val width: Int, val height: Int)

    private fun glyphWidth(label: String): Int {
        val glyphs = requireNotNull(javaClass.classLoader.getResourceAsStream("assets/minecraft/font/glyph_sizes.bin"))
            .use { it.readBytes() }
        return label.fold(0) { total, char ->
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
