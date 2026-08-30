package mil.usn.asm.block.hitbox

import kotlin.test.Test
import kotlin.test.assertEquals

class BigBlockPlacementTest {
    @Test fun `placement offsets preserve original clicked surface anchor`() {
        assertEquals(BigBlockPos(1, 2, 1), BigBlockGeometry.V5.offsetFor(0))
        assertEquals(BigBlockPos(-1, 2, 1), BigBlockGeometry.V5.offsetFor(1))
        assertEquals(BigBlockPos(-1, 2, -1), BigBlockGeometry.V5.offsetFor(2))
        assertEquals(BigBlockPos(1, 2, -1), BigBlockGeometry.V5.offsetFor(3))
        assertEquals(BigBlockPos(2, 2, 2), BigBlockGeometry.V6.offsetFor(0))
        assertEquals(BigBlockPos(-2, 2, 2), BigBlockGeometry.V6.offsetFor(1))
        assertEquals(BigBlockPos(-2, 2, -2), BigBlockGeometry.V6.offsetFor(2))
        assertEquals(BigBlockPos(2, 2, -2), BigBlockGeometry.V6.offsetFor(3))
    }
}
