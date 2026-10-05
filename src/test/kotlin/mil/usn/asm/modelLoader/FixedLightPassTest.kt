package mil.usn.asm.modelLoader

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FixedLightPassTest {
    @Test
    fun `packed light 200 splits into the original lightmap coordinates`() {
        assertEquals(200f to 0f, FixedLightPass.lightmapCoordinates(200))
    }

    @Test
    fun `packed light 160 splits into the ClearBoard lightmap coordinates`() {
        assertEquals(160f to 0f, FixedLightPass.lightmapCoordinates(160))
    }
}
