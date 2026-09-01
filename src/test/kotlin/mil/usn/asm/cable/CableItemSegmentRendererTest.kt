package mil.usn.asm.cable

import mil.usn.asm.cable.client.CableWorldRenderer
import mil.usn.asm.cable.client.itemSegmentBounds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CableItemSegmentRendererTest {
    @Test fun `cable item renderer advertises only its dynamic id and fixed original segment bounds`() {
        val renderer = CableWorldRenderer()
        assertEquals(CableRenderType.id, renderer.renderId)
        assertTrue(renderer.shouldRender3DInInventory(CableRenderType.id))
        assertFalse(renderer.shouldRender3DInInventory(CableRenderType.id + 1))
        val bounds = itemSegmentBounds()
        assertEquals(0.0, bounds.minX); assertEquals(0.4, bounds.minY); assertEquals(0.375, bounds.minZ)
        assertEquals(1.0, bounds.maxX); assertEquals(0.65, bounds.maxY); assertEquals(0.625, bounds.maxZ)
    }
}
