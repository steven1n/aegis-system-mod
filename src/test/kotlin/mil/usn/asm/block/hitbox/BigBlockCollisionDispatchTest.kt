package mil.usn.asm.block.hitbox

import net.minecraft.block.Block
import net.minecraft.entity.Entity
import net.minecraft.world.WorldProviderSurface
import net.minecraft.world.WorldSettings
import net.minecraft.world.WorldType
import net.minecraft.util.AxisAlignedBB
import net.minecraft.world.World
import net.minecraft.world.chunk.IChunkProvider
import net.minecraft.profiler.Profiler
import net.minecraft.tileentity.TileEntity
import mil.usn.asm.radar.spy1d_V5.BlockSPY1DV5
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BigBlockCollisionDispatchTest {
    @Test fun `core and proxy override MCP collision dispatch without SRG sibling`() {
        val signature = arrayOf(World::class.java, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, AxisAlignedBB::class.java, MutableList::class.java, Entity::class.java)
        listOf(BigBlockContainer::class.java, BlockHitBox::class.java).forEach {
            assertEquals("addCollisionBoxesToList", it.getDeclaredMethod("addCollisionBoxesToList", *signature).name)
            assertFalse(it.declaredMethods.any { method -> method.name == "func_149743_a" })
        }
    }

    @Test fun `singular collision is null while geometry remains component based`() {
        assertEquals(43, BigBlockGeometry.V5.boxes.size)
        val components = BigBlockGeometry.V5.boxesAt(BigBlockPos(0, 0, 0), 0)
        val selection = BigBlockGeometry.V5.selectionAt(BigBlockPos(0, 0, 0), 0)
        assertTrue(components.any { !it.isVecInside(net.minecraft.util.Vec3.createVectorHelper(3.75, 3.75, 3.75)) })
        assertTrue(selection.isVecInside(net.minecraft.util.Vec3.createVectorHelper(3.75, 3.75, 3.75)))
    }

    @Test fun `core and linked proxy append only intersecting component boxes`() {
        val world = CollisionWorld()
        val core = BigBlockPos(10, 70, 10)
        val proxy = BlockSPY1DV5.INSTANCE.geometry.proxyCellsAt(core, 0).first { it.y == core.y - 2 }
        world.put(core, BlockSPY1DV5.INSTANCE, 0)
        world.put(proxy, BlockHitBox.INSTANCE, 0, TileHitBox().apply { linkTo(core) })
        val hit = AxisAlignedBB.getBoundingBox(9.0, 68.0, 9.0, 9.25, 68.25, 9.25)
        val emptyWithinSelection = AxisAlignedBB.getBoundingBox(13.6, 73.6, 13.6, 13.9, 73.9, 13.9)

        listOf(BlockSPY1DV5.INSTANCE to core, BlockHitBox.INSTANCE to proxy).forEach { (block, position) ->
            val hits = mutableListOf<Any?>()
            block.addCollisionBoxesToList(world, position.x, position.y, position.z, hit, hits, null)
            assertTrue(hits.isNotEmpty())
            assertTrue(hits.all { (it as AxisAlignedBB).intersectsWith(hit) })
            val emptyHits = mutableListOf<Any?>()
            block.addCollisionBoxesToList(world, position.x, position.y, position.z, emptyWithinSelection, emptyHits, null)
            assertTrue(emptyHits.isEmpty())
            assertNull(block.getCollisionBoundingBoxFromPool(world, position.x, position.y, position.z))
        }
    }

    private class CollisionWorld : World(null, "spy-collision-test", WorldProviderSurface(), WorldSettings(0L, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT), Profiler()) {
        private data class Cell(val block: Block, val meta: Int, val tile: TileEntity?)
        private val cells = mutableMapOf<BigBlockPos, Cell>()
        init { isRemote = false }
        fun put(pos: BigBlockPos, block: Block, meta: Int, tile: TileEntity? = null) {
            cells[pos] = Cell(block, meta, tile)
            tile?.apply { setWorldObj(this@CollisionWorld); xCoord = pos.x; yCoord = pos.y; zCoord = pos.z }
        }
        override fun getBlock(x: Int, y: Int, z: Int): Block = cells[BigBlockPos(x, y, z)]?.block ?: net.minecraft.init.Blocks.air
        override fun getBlockMetadata(x: Int, y: Int, z: Int): Int = cells[BigBlockPos(x, y, z)]?.meta ?: 0
        override fun getTileEntity(x: Int, y: Int, z: Int): TileEntity? = cells[BigBlockPos(x, y, z)]?.tile
        override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
        override fun getEntityByID(id: Int): Entity? = null
        override fun func_152379_p(): Int = 0
    }
}
