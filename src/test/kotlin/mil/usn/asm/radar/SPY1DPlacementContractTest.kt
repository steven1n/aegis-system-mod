package mil.usn.asm.radar

import mil.usn.asm.block.hitbox.BigBlockContainer
import mil.usn.asm.radar.spy1d_V5.BlockSPY1DV5
import mil.usn.asm.radar.spy1d_V6.BlockSPY1DV6
import kotlin.test.Test
import kotlin.test.assertEquals

class SPY1DPlacementContractTest {
    @Test fun `both variants use the shared multiblock implementation`() {
        assertEquals(102, (BlockSPY1DV5.INSTANCE as BigBlockContainer).geometry.proxyCellsAt(mil.usn.asm.block.hitbox.BigBlockPos(0, 0, 0), 0).size)
        assertEquals(139, (BlockSPY1DV6.INSTANCE as BigBlockContainer).geometry.proxyCellsAt(mil.usn.asm.block.hitbox.BigBlockPos(0, 0, 0), 0).size)
    }
}
