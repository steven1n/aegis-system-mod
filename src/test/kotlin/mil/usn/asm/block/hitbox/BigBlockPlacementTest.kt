package mil.usn.asm.block.hitbox

import mil.usn.asm.radar.spy1d_V5.BlockSPY1DV5
import mil.usn.asm.radar.spy1d_V6.BlockSPY1DV6
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BigBlockPlacementTest {
    @Test fun `transaction preflights every occupied cell before changing the world`() {
        val world = BigBlockTestWorld()
        val core = BigBlockPos(1, 66, 1)
        world.blocked = BlockSPY1DV5.INSTANCE.geometry.proxyCellsAt(core, 0).first { it != BigBlockPos(0, 64, 0) }

        assertFalse(BigBlockPlacement.place(BlockSPY1DV5.INSTANCE, 1, 0, 1, BigBlockPos(0, 64, 0), world))
        assertTrue(world.structureCells().isEmpty())
        assertEquals(0, world.topologyChanges)
    }

    @Test fun `both variants commit all four rotations at the two block surface anchor`() {
        listOf(BlockSPY1DV5.INSTANCE to 102, BlockSPY1DV6.INSTANCE to 139).forEach { (block, proxyCount) ->
            (0..3).forEach { meta ->
                val world = BigBlockTestWorld()
                assertTrue(BigBlockPlacement.place(block, 1, meta, 1, BigBlockPos(0, 64, 0), world))
                val core = block.geometry.offsetFor(meta).let { BigBlockPos(it.x, 66, it.z) }
                assertEquals(proxyCount, world.linkedProxyCount(core))
                assertEquals(proxyCount + 1, world.structureCells().size)
                assertEquals(1, world.consumes)
                assertEquals(1, world.placements)
                assertEquals(1, world.topologyChanges)
            }
        }
    }

    @Test fun `write and proxy link failures roll back atomically and dirty topology once`() {
        listOf(1 to null, 5 to null, null to 4).forEach { (writeFailure, linkFailure) ->
            val world = BigBlockTestWorld().apply { failSetAt = writeFailure; failLinkAt = linkFailure }
            assertFalse(BigBlockPlacement.place(BlockSPY1DV6.INSTANCE, 1, 0, 1, BigBlockPos(0, 64, 0), world))
            assertTrue(world.structureCells().isEmpty())
            assertEquals(0, world.consumes)
            assertEquals(0, world.placements)
            assertEquals(1, world.topologyChanges)
            assertEquals(1, world.rollbackEntries)
            assertEquals(1, world.rollbackExits)
        }
    }

    @Test fun `entity collision rejects the component geometry before commit`() {
        val world = BigBlockTestWorld().apply { entityCollision = true }
        assertFalse(BigBlockPlacement.place(BlockSPY1DV5.INSTANCE, 1, 0, 1, BigBlockPos(0, 64, 0), world))
        assertTrue(world.structureCells().isEmpty())
    }
}
