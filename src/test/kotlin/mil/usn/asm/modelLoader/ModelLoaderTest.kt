package mil.usn.asm.modelLoader

import java.io.StringReader
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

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
}
