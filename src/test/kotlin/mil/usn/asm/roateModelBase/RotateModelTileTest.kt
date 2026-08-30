package mil.usn.asm.roateModelBase

import kotlin.test.Test
import kotlin.test.assertEquals

class RotateModelTileTest {
    @Test
    fun `angle normalization handles complete turns in either direction`() {
        assertEquals(0f, normalizeAngle(720f))
        assertEquals(351f, normalizeAngle(-9f))
        assertEquals(1f, normalizeAngle(361f))
    }

    @Test
    fun `interpolation follows the short arc across zero degrees`() {
        assertEquals(356.5f, interpolateAngle(1f, 352f, 0.5f), 0.0001f)
        assertEquals(0f, interpolateAngle(350f, 10f, 0.5f), 0.0001f)
    }

    @Test
    fun `interpolation clamps out of range frame fractions`() {
        assertEquals(30f, interpolateAngle(30f, 60f, -1f))
        assertEquals(60f, interpolateAngle(30f, 60f, 2f))
    }
}
