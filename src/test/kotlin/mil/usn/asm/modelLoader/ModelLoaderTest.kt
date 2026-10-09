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
    fun `OBJ quad retains render units winding and inverted V`() {
        val model = ObjParser.parse(StringReader(
            """
            o panel
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            vt 0 1
            vt 1 1
            vt 1 0
            vt 0 0
            f 1/1 2/2 3/3 4/4
            """.trimIndent()
        ), "quad.obj")

        assertEquals(1, model.groups.size)
        assertEquals(4, model.vertexCount)
        assertEquals(2, model.triangleCount)
        assertEquals(1f, model.vertices[1].x)
        assertTrue(model.containsPart("PANEL"))
        assertEquals(listOf(ObjUv(0f, 0f), ObjUv(1f, 0f), ObjUv(1f, 1f)),
            model.groups.single().triangles.first().textureCoordinates)
        assertTrue(model.groups.single().triangles.first().vertexIndices.contentEquals(intArrayOf(0, 1, 2)))
    }

    @Test
    fun `every shipped OBJ asset parses into nonempty geometry`() {
        val models = Files.list(modelRoot).use { paths ->
            paths.filter { it.fileName.toString().endsWith(".obj") }
                .sorted()
                .toArray()
                .map { it as Path }
        }
        assertEquals(58, models.size, "Update the audited asset count when models are added or removed")
        assertEquals(0, Files.list(modelRoot).use { paths ->
            paths.filter { it.fileName.toString().endsWith(".mqo") }.count()
        })

        models.forEach { path ->
            val model = ObjParser.parse(Files.readAllBytes(path), path.fileName.toString())
            assertTrue(model.vertexCount > 0, "$path has no vertices")
            assertTrue(model.triangleCount > 0, "$path has no triangles")
            assertTrue(model.groups.all { it.names.isNotEmpty() }, "$path has unnamed geometry")
        }
    }

    @Test
    fun `P0 render models expose every animated group expected by renderers`() {
        val expectedGroups = mapOf(
            "OPS_20.obj" to setOf("obj1"),
            "OPS_24B.obj" to setOf("obj1"),
            "OPS_28D.obj" to setOf("obj1", "obj2"),
            "SPS_49.obj" to setOf("obj1", "obj2", "obj3"),
            "SPY_1D_V5.obj" to setOf("obj1", "obj2"),
            "SPY_1D_V6.obj" to setOf("obj1", "obj2"),
            "UYK_43.obj" to setOf("obj1", "obj2"),
            "UYK_44.obj" to setOf("obj1", "obj2", "obj3"),
            "CIC_CLEARBOARD_01.obj" to setOf("obj1", "obj2", "obj3"),
            "CIC_CLEARBOARD_02.obj" to setOf("obj1", "obj2", "obj3"),
            "CIC_CLEARBOARD_03.obj" to setOf("obj1", "obj2", "obj3"),
            "NOLQ_2.obj" to setOf("obj1"),
            "NORQ_1.obj" to setOf("\$body"),
            "ORQ_1.obj" to setOf("obj1"),
            "STR_ANTENNA.obj" to setOf("obj1", "obj2"),
            "TACAN.obj" to setOf("obj1"),
            "BMD_L.obj" to setOf("obj2"),
            "BMD_R_UHF.obj" to setOf("obj1"),
            "NORA_1.obj" to setOf("obj1", "obj2"),
        )

        expectedGroups.forEach { (fileName, expected) ->
            val actual = ObjParser.parse(Files.readAllBytes(modelRoot.resolve(fileName)), fileName)
                .groups.flatMap { it.names }.map(String::lowercase).toSet()
            assertTrue(actual.containsAll(expected), "$fileName missing ${expected - actual}")
        }
    }

    @Test
    fun `converted OBJ declarations preserve all source groups including empty sections`() {
        val mapping = String(Files.readAllBytes(Paths.get("docs/model-migration/names.json")), Charsets.UTF_8)
        val fileNames = Regex("\"[^\"]+\\.mqo\"\\s*:\\s*\"([^\"]+\\.obj)\"")
            .findAll(mapping).map { it.groupValues[1] }.toList()
        assertEquals(45, fileNames.size)
        var vertices = 0
        var triangles = 0
        var groups = 0
        fileNames.forEach { fileName ->
            val path = modelRoot.resolve(fileName)
            val declarations = Files.readAllLines(path).asSequence()
                .filter { it.startsWith("g ") }.map { it.substringAfter("g ").trim() }.toList()
            val model = ObjParser.parse(Files.readAllBytes(path), fileName)
            assertEquals(declarations, model.groups.map { it.name }, "$fileName group order")
            vertices += model.vertexCount
            triangles += model.triangleCount
            groups += model.groups.size
        }
        assertEquals(119, groups)
        assertEquals(62_692, vertices)
        assertEquals(91_999, triangles)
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
