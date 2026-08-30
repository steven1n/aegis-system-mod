package mil.usn.asm.machineI.uyk43

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UYK43VisualStateTest {
    @Test
    fun `unknown and None states keep the screen normally lit`() {
        UYK43Type.values().forEach { mode ->
            assertFalse(uyk43ScreenIsEmissive(false, mode, true), "$mode before client initialization")
        }
        assertFalse(uyk43ScreenIsEmissive(true, UYK43Type.None, true))
    }

    @Test
    fun `SPY-1D screen requires the matching powered subtype`() {
        assertFalse(uyk43ScreenIsEmissive(true, UYK43Type.SPY1, null))
        assertFalse(uyk43ScreenIsEmissive(true, UYK43Type.SPY1, false))
        assertTrue(uyk43ScreenIsEmissive(true, UYK43Type.SPY1, true))
    }

    @Test
    fun `configured non-SPY modes are emissive once client ready`() {
        UYK43Type.values()
            .filter { it != UYK43Type.None && it != UYK43Type.SPY1 }
            .forEach { mode -> assertTrue(uyk43ScreenIsEmissive(true, mode, null), mode.name) }
    }
}
