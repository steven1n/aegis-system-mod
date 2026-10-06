package mil.usn.asm.gui

import mil.usn.asm.enums.PowerCategory
import mil.usn.asm.gui.newGui.ScrollGuiElement
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class UYQ21PowerGuiTest {
    @Test fun `original category order includes empty rows and chunks four columns`() {
        val powers = listOf(
            FakePower(PowerCategory.WeaponGun), FakePower(PowerCategory.Radar),
            FakePower(PowerCategory.Radar), FakePower(PowerCategory.Radar),
            FakePower(PowerCategory.Radar), FakePower(PowerCategory.Radar),
        )
        assertEquals(listOf(listOf(1, 2, 3, 4), listOf(5), emptyList<Int>(),
            emptyList<Int>(), listOf(0), emptyList<Int>()), UYQ21PowerLayout.rows(powers))
    }

    @Test fun `original scroll uses raw wheel at point zero one pixel and five pixel draggable bar`() {
        val scroll = ScrollGuiElement()
        assertEquals(325, scroll.width)
        assertEquals(155, scroll.height)
        assertEquals(5, scroll.scrollBarWidth)
        assertEquals(0.01, scroll.scrollSpeed)
        assertTrue(scroll.scroll(-120, 20))
        assertEquals(1.2, scroll.offsetPixels, 0.00001)
        assertEquals(0, scroll.firstRow)
        assertTrue(scroll.beginDrag(322, 20, 20))
        assertTrue(scroll.drag(150, 20))
        assertTrue(scroll.offsetPixels > 100)
        scroll.endDrag()
        assertFalse(scroll.drag(30, 20))
        scroll.clamp(2)
        assertEquals(0.0, scroll.offsetPixels)
    }

    private class FakePower(override val powerCategory: PowerCategory) : IPowerControlledByUser {
        override var power = false
        override val powerName = "fixture"
    }
}
