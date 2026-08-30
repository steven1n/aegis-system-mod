package mil.usn.asm.block.hitbox

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BigBlockGeometryTest {
    @Test fun `original component and proxy counts hold for every facing`() {
        assertEquals(43, BigBlockGeometry.V5.boxes.size)
        assertEquals(48, BigBlockGeometry.V6.boxes.size)
        (0..3).forEach { meta ->
            assertEquals(102, BigBlockGeometry.V5.proxyCellsAt(BigBlockPos(0, 0, 0), meta).size)
            assertEquals(139, BigBlockGeometry.V6.proxyCellsAt(BigBlockPos(0, 0, 0), meta).size)
        }
    }

    @Test fun `rotation transforms selection envelopes with accepted metadata mapping`() {
        val south = BigBlockGeometry.V5.selectionAt(BigBlockPos(0, 0, 0), 0)
        val east = BigBlockGeometry.V5.selectionAt(BigBlockPos(0, 0, 0), 1)
        val north = BigBlockGeometry.V5.selectionAt(BigBlockPos(0, 0, 0), 2)
        val west = BigBlockGeometry.V5.selectionAt(BigBlockPos(0, 0, 0), 3)
        assertEquals(-1.0, south.minX); assertEquals(4.0, south.maxZ)
        assertEquals(-3.0, east.minX); assertEquals(4.0, east.maxZ)
        assertEquals(-3.0, north.minX); assertEquals(2.0, north.maxZ)
        assertEquals(-3.0, west.minZ); assertEquals(4.0, west.maxX)
    }

    @Test fun `all faces retain a proxy adjacent to the core`() {
        (0..3).forEach { meta ->
            BigBlockGeometry.V5.proxyCellsAt(BigBlockPos(0, 0, 0), meta).also { cells ->
                assertTrue(cells.any { kotlin.math.abs(it.x) + kotlin.math.abs(it.y) + kotlin.math.abs(it.z) == 1 })
            }
        }
    }
}
