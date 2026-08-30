package mil.usn.asm.machineI.uyk44

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UYK44VisualStateTest {
    @Test
    fun `screen is normally lit before tile initialization`() {
        assertFalse(uyk44ScreenIsEmissive(false))
    }

    @Test
    fun `screen is emissive after initialization for every UYK44 mode`() {
        UYK44Type.values().forEach { mode ->
            assertTrue(uyk44ScreenIsEmissive(true), mode.name)
        }
    }
}
