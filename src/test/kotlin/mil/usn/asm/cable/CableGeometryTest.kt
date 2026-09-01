package mil.usn.asm.cable

import mil.usn.asm.block.hitbox.BigBlockPos
import mil.usn.asm.block.hitbox.BlockHitBox
import mil.usn.asm.block.hitbox.TileHitBox
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk44.TileSimpleUYK44
import mil.usn.asm.radar.spy1d_V5.BlockSPY1DV5
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.radar.spy1d_V6.BlockSPY1DV6
import mil.usn.asm.radar.spy1d_V6.TileSPY1DV6
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.Block
import net.minecraft.block.material.Material
import net.minecraft.entity.Entity
import net.minecraft.profiler.Profiler
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.EnumFacing
import net.minecraft.util.Vec3
import net.minecraft.world.World
import net.minecraft.world.WorldProviderSurface
import net.minecraft.world.WorldSettings
import net.minecraft.world.WorldType
import net.minecraft.world.chunk.IChunkProvider
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CableGeometryTest {
    @Test fun `all 64 directional masks retain the center and exactly their independent arms`() {
        (0 until 64).forEach { mask ->
            val shape = CableGeometry.shapeForMask(mask)
            assertEquals(1 + Integer.bitCount(mask), shape.localComponents().size, "mask=$mask")
            EnumFacing.values().forEachIndexed { index, facing ->
                assertEquals((mask and (1 shl index)) != 0, facing in shape.connectedFacings, "mask=$mask facing=$facing")
            }
        }
    }

    @Test fun `center and all six rotations use the exact accepted dimensions`() {
        assertBox(CableGeometry.center, 0.4, 0.4, 0.4, 0.6, 0.6, 0.6)
        assertBox(CableGeometry.armFor(EnumFacing.DOWN), 0.4, 0.0, 0.4, 0.6, 0.4, 0.6)
        assertBox(CableGeometry.armFor(EnumFacing.UP), 0.4, 0.6, 0.4, 0.6, 1.0, 0.6)
        assertBox(CableGeometry.armFor(EnumFacing.NORTH), 0.4, 0.4, 0.0, 0.6, 0.6, 0.4)
        assertBox(CableGeometry.armFor(EnumFacing.SOUTH), 0.4, 0.4, 0.6, 0.6, 0.6, 1.0)
        assertBox(CableGeometry.armFor(EnumFacing.EAST), 0.0, 0.4, 0.4, 0.4, 0.6, 0.6)
        assertBox(CableGeometry.armFor(EnumFacing.WEST), 0.6, 0.4, 0.4, 1.0, 0.6, 0.6)
    }

    @Test fun `all cable kind pairs use only shared signal kinds`() {
        CableKind.values().forEachIndexed { sourceMeta, source ->
            CableKind.values().forEachIndexed { targetMeta, target ->
                val world = TestWorld()
                world.put(0, 64, 0, BlockCable, sourceMeta)
                world.put(0, 64, 1, BlockCable, targetMeta)
                val connected = EnumFacing.SOUTH in CableGeometry.shapeAt(world, 0, 64, 0).connectedFacings
                assertEquals(sourceSignals(source).intersect(sourceSignals(target)).isNotEmpty(), connected, "$source -> $target")
            }
        }
    }

    @Test fun `direct endpoint missing tile aliases and invalid extensions follow the fail closed contract`() {
        val world = TestWorld()
        world.put(0, 64, 0, BlockCable, CableKind.White.ordinal)
        val endpoint = EndpointBlock(setOf(SignalKind.White))
        world.put(0, 64, 1, endpoint, 0)
        assertEquals(0.0, CableGeometry.shapeAt(world, 0, 64, 0).connectionAt(EnumFacing.SOUTH)?.extensionLength)

        world.put(0, 64, 1, endpoint, 0, EndpointTile(setOf(SignalKind.White), 0.75))
        assertEquals(0.75, CableGeometry.shapeAt(world, 0, 64, 0).connectionAt(EnumFacing.SOUTH)?.extensionLength)
        listOf(-0.1, Double.NaN, Double.POSITIVE_INFINITY, 1.01).forEach { invalid ->
            world.put(0, 64, 1, endpoint, 0, EndpointTile(setOf(SignalKind.White), invalid))
            assertEquals(0.0, CableGeometry.shapeAt(world, 0, 64, 0).connectionAt(EnumFacing.SOUTH)?.extensionLength)
        }

        val core = DeviceTile(Vec3I(8, 64, 0), setOf(SignalKind.White))
        world.put(8, 64, 0, endpoint, 0, core)
        world.put(0, 64, 1, BlockHitBox.INSTANCE, 0, AliasTile(core))
        assertTrue(EnumFacing.SOUTH in CableGeometry.shapeAt(world, 0, 64, 0).connectedFacings)
        world.put(0, 64, 1, BlockHitBox.INSTANCE, 0, AliasTile(null))
        assertFalse(EnumFacing.SOUTH in CableGeometry.shapeAt(world, 0, 64, 0).connectedFacings)
        world.put(0, 64, 1, BlockHitBox.INSTANCE, 0, AliasTile(core))
        world.remove(8, 64, 0)
        assertFalse(EnumFacing.SOUTH in CableGeometry.shapeAt(world, 0, 64, 0).connectedFacings)

        val otherWorld = TestWorld()
        otherWorld.put(8, 64, 0, endpoint, 0, core)
        assertFalse(EnumFacing.SOUTH in CableGeometry.shapeAt(world, 0, 64, 0).connectedFacings)
    }

    @Test fun `both SPY proxy variants visually join Gray cable and reject White cable`() {
        listOf(
            BlockSPY1DV5.INSTANCE to TileSPY1DV5(),
            BlockSPY1DV6.INSTANCE to TileSPY1DV6(),
        ).forEach { (spyBlock, spyTile) ->
            val world = TestWorld()
            val core = BigBlockPos(10, 64, 10)
            val proxy = spyBlock.geometry.proxyCellsAt(core, 0).first()
            val cable = BigBlockPos(proxy.x, proxy.y, proxy.z - 1)
            world.put(core.x, core.y, core.z, spyBlock, 0, spyTile)
            world.put(proxy.x, proxy.y, proxy.z, BlockHitBox.INSTANCE, 0, TileHitBox().apply { linkTo(core) })
            world.put(cable.x, cable.y, cable.z, BlockCable, CableKind.Gray.ordinal)
            assertTrue(EnumFacing.SOUTH in CableGeometry.shapeAt(world, cable.x, cable.y, cable.z).connectedFacings)
            world.put(cable.x, cable.y, cable.z, BlockCable, CableKind.White.ordinal)
            assertFalse(EnumFacing.SOUTH in CableGeometry.shapeAt(world, cable.x, cable.y, cable.z).connectedFacings)
        }
    }

    @Test fun `world renderer clears its own UV rotations before rendering and restores caller state`() {
        val source = File(System.getProperty("user.dir"), "src/main/kotlin/mil/usn/asm/cable/client/CableWorldRenderer.kt").readText()
        val tryBody = source.substringAfter("val saved = RenderState(renderer)").substringBefore("} finally")
        assertTrue(tryBody.indexOf("clearUvs(renderer)") < tryBody.indexOf("render(renderer, block, x, y, z, CableGeometry.center)"))
        assertTrue(source.contains("finally {\n            saved.restore(renderer)"))
    }

    @Test fun `endpoint implementations preserve their evidenced values and proxy delegates only when linked`() {
        val uyk43 = TileUYK43()
        assertEquals(0.0, uyk43.getCableExtendedLong(EnumFacing.UP))
        assertEquals(0.0, uyk43.getCableExtendedLong(EnumFacing.DOWN))
        listOf(EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST)
            .forEach { assertEquals(0.25, uyk43.getCableExtendedLong(it)) }
        EnumFacing.values().forEach { assertEquals(0.2, TileSimpleUYK44().getCableExtendedLong(it)) }
        assertEquals(0.0, TileHitBox().getCableExtendedLong(EnumFacing.NORTH))

        val world = TestWorld()
        val core = BigBlockPos(10, 64, 10)
        val proxy = BlockSPY1DV5.INSTANCE.geometry.proxyCellsAt(core, 0).first()
        world.put(core.x, core.y, core.z, BlockSPY1DV5.INSTANCE, 0, uyk43)
        world.put(proxy.x, proxy.y, proxy.z, BlockHitBox.INSTANCE, 0, TileHitBox().apply { linkTo(core) })
        val linked = world.getTileEntity(proxy.x, proxy.y, proxy.z) as TileHitBox
        assertEquals(0.25, linked.getCableExtendedLong(EnumFacing.EAST))
    }

    @Test fun `collision ray and selected outline consume the same component shape without solid union corners`() {
        val world = TestWorld()
        world.put(0, 64, 0, BlockCable, CableKind.White.ordinal)
        world.put(0, 64, 1, EndpointBlock(setOf(SignalKind.White)), 0, EndpointTile(setOf(SignalKind.White), 0.25))
        world.put(1, 64, 0, BlockCable, CableKind.White.ordinal)
        val shape = CableGeometry.shapeAt(world, 0, 64, 0)
        assertTrue(EnumFacing.WEST in shape.connectedFacings)
        assertEquals(0.25, shape.connectionAt(EnumFacing.SOUTH)?.extensionLength)

        val collision = mutableListOf<Any?>()
        val armQuery = AxisAlignedBB.getBoundingBox(0.7, 64.45, 0.45, 0.8, 64.55, 0.55)
        BlockCable.addCollisionBoxesToList(world, 0, 64, 0, armQuery, collision, null)
        assertEquals(1, collision.size)
        val emptyCorner = AxisAlignedBB.getBoundingBox(0.8, 64.8, 0.8, 0.9, 64.9, 0.9)
        val emptyCollision = mutableListOf<Any?>()
        BlockCable.addCollisionBoxesToList(world, 0, 64, 0, emptyCorner, emptyCollision, null)
        assertTrue(emptyCollision.isEmpty())
        val selection = BlockCable.getSelectedBoundingBoxFromPool(world, 0, 64, 0)
        assertTrue(selection.isVecInside(Vec3.createVectorHelper(0.85, 64.5, 0.85)))
        assertEquals(1.25, selection.maxZ)

        val hit = BlockCable.collisionRayTrace(
            world, 0, 64, 0,
            Vec3.createVectorHelper(0.5, 64.5, -1.0), Vec3.createVectorHelper(0.5, 64.5, 2.0),
        )
        assertNotNull(hit)
        assertTrue(kotlin.math.abs(hit.hitVec.zCoord - 0.4) < 0.000001)
        assertTrue(kotlin.math.abs(blockBound("minX") - 0.4) < 0.000001)
        assertTrue(kotlin.math.abs(blockBound("maxX") - 0.6) < 0.000001)
        assertNull(BlockCable.getCollisionBoundingBoxFromPool(world, 0, 64, 0))
    }

    private fun sourceSignals(kind: CableKind): Set<SignalKind> = SignalKind.values().filterTo(linkedSetOf()) { kind in it.cables }

    private fun blockBound(name: String): Double = Block::class.java.getDeclaredField(name)
        .apply { isAccessible = true }
        .getDouble(BlockCable)

    private fun assertBox(box: AxisAlignedBB, minX: Double, minY: Double, minZ: Double, maxX: Double, maxY: Double, maxZ: Double) {
        assertEquals(minX, box.minX); assertEquals(minY, box.minY); assertEquals(minZ, box.minZ)
        assertEquals(maxX, box.maxX); assertEquals(maxY, box.maxY); assertEquals(maxZ, box.maxZ)
    }

    private class EndpointBlock(signals: Set<SignalKind>) : Block(Material.iron), ICableConnectableBlock {
        private val info = CableConnectableInfo(signals)
        override fun getConnectableInfo(pos: Vec3I): CableConnectableInfo = info
    }

    private class EndpointTile(signals: Set<SignalKind>, private val extension: Double) : TileEntity(), ICableConnectableTile {
        override val info = CableConnectableInfo(signals)
        override val pos: Vec3I get() = Vec3I(xCoord, yCoord, zCoord)
        override fun getCableExtendedLong(side: EnumFacing): Double = extension
    }

    private class DeviceTile(private val devicePos: Vec3I, signals: Set<SignalKind>) : TileEntity(), CableDevice {
        override val info = CableConnectableInfo(signals)
        override val pos: Vec3I get() = devicePos
    }

    private class AliasTile(private val core: CableDevice?) : TileEntity(), CableDeviceAlias {
        override fun resolveCableDevice(): CableDevice? = core
    }

    private class TestWorld : World(null, "cable-geometry-test", WorldProviderSurface(), WorldSettings(0L, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT), Profiler()) {
        private data class Position(val x: Int, val y: Int, val z: Int)
        private data class Cell(val block: Block, val metadata: Int, val tile: TileEntity?)
        private val cells = mutableMapOf<Position, Cell>()
        private val emptyBlock = EmptyBlock()
        init { isRemote = false }
        fun put(x: Int, y: Int, z: Int, block: Block, metadata: Int, tile: TileEntity? = null) {
            cells[Position(x, y, z)] = Cell(block, metadata, tile)
            tile?.apply { setWorldObj(this@TestWorld); xCoord = x; yCoord = y; zCoord = z }
        }
        fun remove(x: Int, y: Int, z: Int) { cells.remove(Position(x, y, z)) }
        override fun getBlock(x: Int, y: Int, z: Int): Block = cells[Position(x, y, z)]?.block ?: emptyBlock
        override fun getBlockMetadata(x: Int, y: Int, z: Int): Int = cells[Position(x, y, z)]?.metadata ?: 0
        override fun getTileEntity(x: Int, y: Int, z: Int): TileEntity? = cells[Position(x, y, z)]?.tile
        override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
        override fun getEntityByID(id: Int): Entity? = null
        override fun func_152379_p(): Int = 0
    }

    private class EmptyBlock : Block(Material.air)
}
