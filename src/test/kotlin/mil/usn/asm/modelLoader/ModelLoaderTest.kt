package mil.usn.asm.modelLoader

import java.io.StringReader
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import net.minecraft.block.Block
import net.minecraft.entity.Entity
import net.minecraft.profiler.Profiler
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.ResourceLocation
import net.minecraft.world.World
import net.minecraft.world.WorldProviderSurface
import net.minecraft.world.WorldSettings
import net.minecraft.world.WorldType
import net.minecraft.world.chunk.IChunkProvider
import org.lwjgl.opengl.GL11

class ModelLoaderTest {
    private val modelRoot: Path = Paths.get("src/main/resources/assets/asm/models")
    private val textureRoot: Path = Paths.get("src/main/resources/assets/asm/textures/models")

    @Test
    fun `quad is scaled triangulated and keeps UV winding`() {
        val model = MqoParser.parse(StringReader(
            """
            Metasequoia Document
            Format Text Ver 1.1
            Object "panel" {
              shading 0
              vertex 4 {
                0 0 0
                100 0 0
                100 100 0
                0 100 0
              }
              face 1 {
                4 V(0 1 2 3) M(0) UV(0 0 1 0 1 1 0 1)
              }
            }
            Eof
            """.trimIndent()
        ), "quad.mqo")

        assertEquals(1, model.groups.size)
        assertEquals(4, model.vertexCount)
        assertEquals(2, model.triangleCount)
        assertEquals(1f, model.groups.single().vertices[1].x)
        assertTrue(model.containsPart("PANEL"))
        assertEquals(listOf(MqoUv(1f, 1f), MqoUv(1f, 0f), MqoUv(0f, 0f)),
            model.groups.single().triangles.first().textureCoordinates)
    }

    @Test
    fun `every shipped MQO asset parses into nonempty geometry`() {
        val models = Files.list(modelRoot).use { paths ->
            paths.filter { it.fileName.toString().lowercase().endsWith(".mqo") }
                .sorted()
                .toArray()
                .map { it as Path }
        }
        assertEquals(45, models.size, "Update the audited asset count when models are added or removed")

        models.forEach { path ->
            val model = MqoParser.parse(Files.readAllBytes(path), path.fileName.toString())
            assertTrue(model.vertexCount > 0, "$path has no vertices")
            assertTrue(model.triangleCount > 0, "$path has no triangles")
            assertEquals(model.groups.size, model.groups.map { it.name.lowercase() }.distinct().size,
                "$path has duplicate object names")
        }
    }

    @Test
    fun `P0 render models expose every animated group expected by renderers`() {
        val expectedGroups = mapOf(
            "ops_20.mqo" to setOf("obj1"),
            "ops_24b.mqo" to setOf("obj1"),
            "ops_28d.mqo" to setOf("obj1", "obj2"),
            "an_sps_49.mqo" to setOf("obj1", "obj2", "obj3"),
            "spy_1d_v_5block.mqo" to setOf("obj1", "obj2"),
            "spy_1d_v_6block.mqo" to setOf("obj1", "obj2"),
            "uyk_43.mqo" to setOf("obj1", "obj2"),
            "uyk_44.mqo" to setOf("obj1", "obj2", "obj3"),
            "cic_clearboard_01.mqo" to setOf("obj1", "obj2", "obj3"),
            "cic_clearboard_02.mqo" to setOf("obj1", "obj2", "obj3"),
            "cic_clearboard_03.mqo" to setOf("obj1", "obj2", "obj3"),
            "nolq_2_ecm.mqo" to setOf("obj1"),
            "norq_1.mqo" to setOf("\$body"),
            "orq_1.mqo" to setOf("obj1"),
            "str_antenna.mqo" to setOf("obj1", "obj2"),
            "tacan.mqo" to setOf("obj1"),
            "bmd_antenna_left.mqo" to setOf("obj2"),
            "bmd_antenna_right_uhf.mqo" to setOf("obj1"),
            "nora_1.mqo" to setOf("obj1", "obj2"),
        )

        expectedGroups.forEach { (fileName, expected) ->
            val actual = MqoParser.parse(Files.readAllBytes(modelRoot.resolve(fileName)), fileName)
                .groups.map { it.name.lowercase() }.toSet()
            assertTrue(actual.containsAll(expected), "$fileName missing ${expected - actual}")
        }
    }

    @Test
    fun `all model textures are readable PNG images`() {
        val textures = Files.list(textureRoot).use { paths ->
            paths.filter { it.fileName.toString().lowercase().endsWith(".png") }.toArray().map { it as Path }
        }
        assertEquals(18, textures.size, "Update the audited texture count when assets change")
        textures.forEach { texture ->
            val image = ImageIO.read(texture.toFile())
            assertTrue(image != null && image.width > 0 && image.height > 0, "$texture is not a readable PNG")
        }
    }

    @Test
    fun `metadata rotation matches original cardinal convention`() {
        assertEquals(listOf(0f, 270f, 180f, 90f), (0..3).map(::cardinalBaseAngle))
    }

    @Test
    fun `direction metadata prefers live world state over stale tile cache`() {
        val world = MetadataWorld()
        val tile = TileEntity().apply {
            xCoord = 12
            yCoord = 64
            zCoord = -7
            blockMetadata = 0
            setWorldObj(world)
        }
        world.put(tile, 2)

        assertEquals(2, authoritativeBlockMetadata(tile))
        assertEquals(180f, cardinalBaseAngle(authoritativeBlockMetadata(tile)))
        assertEquals(0, tile.blockMetadata, "render resolution must not rewrite TileEntity's cache")
    }

    @Test
    fun `direction metadata falls back to tile cache without a world`() {
        val tile = TileEntity().apply { blockMetadata = 3 }

        assertEquals(3, authoritativeBlockMetadata(tile))
    }

    @Test
    fun `interleaved tiles retain independent live metadata rotations`() {
        val world = MetadataWorld()
        val first = TileEntity().at(world, 3, 70, 5, cachedMetadata = 0)
        val second = TileEntity().at(world, 9, 70, 5, cachedMetadata = 2)
        world.put(first, 1)
        world.put(second, 3)

        val rotations = listOf(first, second, first, second).map { tile ->
            val gl = RecordingDirectionGl(GL11.GL_MODELVIEW)
            renderDirection(gl, authoritativeBlockMetadata(tile), 0.0, 0.0, 0.0, TEST_TEXTURE) { }
            gl.rotations.single()
        }

        assertEquals(listOf(270f, 90f, 270f, 90f), rotations)
        assertEquals(0, first.blockMetadata)
        assertEquals(2, second.blockMetadata)
    }

    @Test
    fun `direction renders always use modelview and restore ambient texture or projection mode`() {
        listOf(GL11.GL_TEXTURE, GL11.GL_PROJECTION).forEach { ambientMode ->
            val gl = RecordingDirectionGl(ambientMode)
            listOf(0, 1, 3, 0).forEach { metadata ->
                renderDirection(gl, metadata, 10.0, 64.0, -3.0, TEST_TEXTURE) {
                    assertEquals(GL11.GL_MODELVIEW, gl.currentMatrixMode)
                }
                assertEquals(ambientMode, gl.currentMatrixMode)
                assertEquals(0, gl.matrixDepth(GL11.GL_MODELVIEW))
            }
            assertEquals(listOf(0f, 270f, 90f, 0f), gl.rotations)
            assertTrue(gl.attributeMasks.all { it and GL11.GL_TRANSFORM_BIT != 0 })
        }
    }

    @Test
    fun `direction render balances modelview matrix and restores mode when model throws`() {
        val gl = RecordingDirectionGl(GL11.GL_PROJECTION)
        assertFailsWith<IllegalStateException> {
            renderDirection(gl, 1, 0.0, 0.0, 0.0, TEST_TEXTURE) { throw IllegalStateException("test") }
        }
        assertEquals(GL11.GL_PROJECTION, gl.currentMatrixMode)
        assertEquals(0, gl.matrixDepth(GL11.GL_MODELVIEW))
        assertEquals(1, gl.popMatrixCalls)
        assertEquals(1, gl.popAttribCalls)
    }

    private class RecordingDirectionGl(initialMatrixMode: Int) : DirectionGl {
        var currentMatrixMode = initialMatrixMode
        val attributeMasks = mutableListOf<Int>()
        val rotations = mutableListOf<Float>()
        private val savedModes = mutableListOf<Int>()
        private val matrixDepths = mutableMapOf<Int, Int>()
        var popMatrixCalls = 0
        var popAttribCalls = 0

        override fun pushAttrib(mask: Int) { attributeMasks += mask; savedModes += currentMatrixMode }
        override fun popAttrib() { popAttribCalls++; currentMatrixMode = savedModes.removeAt(savedModes.lastIndex) }
        override fun matrixMode(mode: Int) { currentMatrixMode = mode }
        override fun pushMatrix() { matrixDepths[currentMatrixMode] = matrixDepth(currentMatrixMode) + 1 }
        override fun popMatrix() { popMatrixCalls++; matrixDepths[currentMatrixMode] = matrixDepth(currentMatrixMode) - 1 }
        override fun translated(x: Double, y: Double, z: Double) = Unit
        override fun rotate(angle: Float, x: Float, y: Float, z: Float) { rotations += angle }
        override fun color(red: Float, green: Float, blue: Float, alpha: Float) = Unit
        override fun enable(capability: Int) = Unit
        override fun bindTexture(texture: ResourceLocation) = Unit
        fun matrixDepth(mode: Int): Int = matrixDepths[mode] ?: 0
    }

    private class MetadataWorld : World(
        null,
        "direction-metadata-test",
        WorldProviderSurface(),
        WorldSettings(0L, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT),
        Profiler(),
    ) {
        private data class Position(val x: Int, val y: Int, val z: Int)

        private val metadata = mutableMapOf<Position, Int>()

        init { isRemote = true }

        fun put(tile: TileEntity, value: Int) {
            metadata[Position(tile.xCoord, tile.yCoord, tile.zCoord)] = value
        }

        override fun getBlock(x: Int, y: Int, z: Int): Block = net.minecraft.init.Blocks.air
        override fun getBlockMetadata(x: Int, y: Int, z: Int): Int = metadata[Position(x, y, z)] ?: 0
        override fun getTileEntity(x: Int, y: Int, z: Int): TileEntity? = null
        override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
        override fun getEntityByID(id: Int): Entity? = null
        override fun func_152379_p(): Int = 0
    }

    private fun TileEntity.at(world: World, x: Int, y: Int, z: Int, cachedMetadata: Int): TileEntity = apply {
        setWorldObj(world)
        xCoord = x
        yCoord = y
        zCoord = z
        blockMetadata = cachedMetadata
    }

    private companion object {
        val TEST_TEXTURE = ResourceLocation("asm", "textures/models/wgb.png")
    }
}
