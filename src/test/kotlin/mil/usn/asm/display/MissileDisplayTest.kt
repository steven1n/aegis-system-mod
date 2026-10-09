package mil.usn.asm.display

import java.nio.file.Files
import java.nio.file.Paths
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.registry.RegistryBlock
import mil.usn.asm.modelLoader.ObjParser
import net.minecraft.client.renderer.OpenGlHelper
import org.lwjgl.opengl.GL11

class MissileDisplayTest {
    private val modelRoot = Paths.get("src/main/resources/assets/asm/models")

    @Test
    fun `six additive identities share one passive display tile`() {
        val expected = listOf(
            "MissileDisplay_ASTER_15", "MissileDisplay_ASTER_30", "MissileDisplay_SM2_Block3B",
            "MissileDisplay_SM2_Block4", "MissileDisplay_SM3_Block1A", "MissileDisplay_Tomahawk",
        )
        assertEquals(expected, MissileDisplayCatalog.registrations.map { it.first.registryName })
        assertTrue(MissileDisplayCatalog.registrations.map { it.first.registryName }.toSet()
            .intersect(RegistryBlock.blockRegistrations.map { it.registryName }.toSet()).isEmpty())
        assertTrue(MissileDisplayCatalog.registrations.all { it.second.displayKind == it.first })
        assertNotNull(TileMissileDisplay::class.java.getDeclaredConstructor())
        assertFalse(TileMissileDisplay().canUpdate())
        assertFalse(CableDevice::class.java.isAssignableFrom(TileMissileDisplay::class.java))
        assertTrue(TileMissileDisplay::class.java.declaredFields.isEmpty())
        assertTrue(TileMissileDisplay::class.java.declaredMethods.none {
            it.name in setOf("readFromNBT", "writeToNBT", "updateEntity", "onDataPacket")
        })
        assertTrue(MissileDisplayCatalog.registrations.all { (_, block) ->
            block.javaClass.declaredMethods.none { it.name in setOf(
                "getCollisionBoundingBoxFromPool", "getSelectedBoundingBoxFromPool", "setBlockBounds",
            ) }
        }, "physical collision/selection remains vanilla unit Block behavior")
    }

    @Test
    fun `supplied ASTER white meshes are byte identical and retain every repeated section`() {
        val cases = listOf(
            "ASTER_15.obj" to "80934a197899f41db2a4834eba7079ffdd6e7fad5d9c0c1b18b16d5ee125fb93",
            "ASTER_30.obj" to "38a115aa6b6da17a905e54e5fa643864733f0347c13e913f8f0e58b6720eb781",
        )
        cases.forEach { (fileName, expectedHash) ->
            val bytes = Files.readAllBytes(modelRoot.resolve(fileName))
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
                .joinToString("") { "%02x".format(it) }
            assertEquals(expectedHash, digest, fileName)
            val data = ObjParser.parse(bytes, fileName)
            assertEquals(2_049, data.vertexCount, fileName)
            assertEquals(3_336, data.triangleCount, fileName)
            assertEquals(41, data.groups.size, fileName)
            assertEquals(18, data.groups.flatMap { it.names }.toSet().size)
            assertTrue(data.groups.all { it.triangles.isNotEmpty() }, fileName)
        }
    }

    @Test
    fun `ASTER shell facet normals point outward while nozzle cavity stays inward`() {
        val outerNames = setOf(
            "01_Radome_shell", "02_Dart_shell", "03_Booster_shell", "04_Seam_collar", "13_Nozzle_outer_shell",
        )
        listOf("ASTER_15.obj", "ASTER_30.obj").forEach { fileName ->
            val lines = Files.readAllLines(modelRoot.resolve(fileName))
            assertFalse(lines.any { it.startsWith("vn ") }, "$fileName should continue using computed facet normals")
            val data = ObjParser.parse(Files.readAllBytes(modelRoot.resolve(fileName)), fileName)

            val outer = data.groups.filter { group -> outerNames.any(group::matches) }
                .flatMap { it.triangles }
            assertEquals(1_968, outer.size, "$fileName outer shell triangles")
            outer.forEachIndexed { index, triangle ->
                val normal = triangle.cornerNormals.first()
                val centerY = triangle.vertexIndices.map { data.vertices[it].y }.average().toFloat()
                val centerZ = triangle.vertexIndices.map { data.vertices[it].z }.average().toFloat()
                assertTrue(normal.y * centerY + normal.z * centerZ > 0f,
                    "$fileName outer triangle $index must face radially outward")
            }

            val mouth = data.groups.filter { it.matches("14_Nozzle_mouth_annulus") }.flatMap { it.triangles }
            assertEquals(48, mouth.size, "$fileName nozzle mouth triangles")
            mouth.forEachIndexed { index, triangle ->
                val normal = triangle.cornerNormals.first()
                assertTrue(normal.x > 0.999f && kotlin.math.abs(normal.y) < 0.001f && kotlin.math.abs(normal.z) < 0.001f,
                    "$fileName mouth triangle $index must face +X")
            }

            val cavity = data.groups.filter { it.matches("15_Nozzle_recess_shell") }.flatMap { it.triangles }
            assertEquals(48, cavity.size, "$fileName nozzle cavity triangles")
            cavity.forEachIndexed { index, triangle ->
                val normal = triangle.cornerNormals.first()
                val centerY = triangle.vertexIndices.map { data.vertices[it].y }.average().toFloat()
                val centerZ = triangle.vertexIndices.map { data.vertices[it].z }.average().toFloat()
                assertTrue(normal.y * centerY + normal.z * centerZ < 0f,
                    "$fileName cavity triangle $index must retain its inward normal")
            }
        }
    }

    @Test
    fun `all display vertices use upright grounded pose and metadata facing`() {
        val expectedTop = mapOf(
            MissileDisplayKind.ASTER_15 to 4.2f,
            MissileDisplayKind.ASTER_30 to 4.9f,
            MissileDisplayKind.SM2_BLOCK3B to 4.725f,
            MissileDisplayKind.SM2_BLOCK4 to 6.6405864f,
            MissileDisplayKind.SM3_BLOCK1A to 6.6405916f,
            MissileDisplayKind.TOMAHAWK to 6.260681f,
        )
        MissileDisplayKind.values().forEach { kind ->
            val data = ObjParser.parse(Files.readAllBytes(modelRoot.resolve(kind.modelName)), kind.modelName)
            val points = data.vertices.map { MissileDisplayGeometry.transform(kind, 0, it.x, it.y, it.z) }
            val minY = points.minBy { it.y }!!.y
            val maxY = points.maxBy { it.y }!!.y
            assertTrue(kotlin.math.abs(minY) < 0.0001f, "${kind.registryName} ground")
            assertTrue(kotlin.math.abs(maxY - expectedTop.getValue(kind)) < 0.0002f, "${kind.registryName} height")

            (0..3).forEach { metadata ->
                val facingPoints = data.vertices.map { MissileDisplayGeometry.transform(kind, metadata, it.x, it.y, it.z) }
                val culling = MissileDisplayGeometry.renderBounds(kind, metadata)
                assertTrue(facingPoints.all { p ->
                    p.y >= culling.minY - 0.0002 && p.y <= culling.maxY + 0.0002 &&
                        p.x + 0.5 >= culling.minX - 0.0002 && p.x + 0.5 <= culling.maxX + 0.0002 &&
                        p.z + 0.5 >= culling.minZ - 0.0002 && p.z + 0.5 <= culling.maxZ + 0.0002
                }, "${kind.registryName} metadata=$metadata culling")
                assertTrue(kotlin.math.abs(facingPoints.minBy { it.y }!!.y) < 0.0001f)
            }
        }
        listOf(MissileDisplayKind.ASTER_15 to 4.2f, MissileDisplayKind.ASTER_30 to 4.9f).forEach { (kind, height) ->
            assertEquals(height, MissileDisplayGeometry.transform(kind, 0, 0f, 0f, 0f).y)
            assertTrue(kotlin.math.abs(MissileDisplayGeometry.transform(kind, 0, height, 0f, 0f).y) < 0.0001f)
        }
    }

    @Test
    fun `textureless GL path restores attributes and modelview on success and failure`() {
        listOf(false, true).forEach { failDraw ->
            val gl = RecordingGl()
            if (failDraw) {
                assertFailsWith<IllegalStateException> {
                    renderMissileDisplay(gl, MissileDisplayKind.ASTER_15, 3, 2.0, 10.0, -4.0) {
                        throw IllegalStateException("draw failed")
                    }
                }
            } else {
                renderMissileDisplay(gl, MissileDisplayKind.TOMAHAWK, 1, 2.0, 10.0, -4.0) {}
            }
            assertEquals(1, gl.events.count { it == "pushAttrib:${GL11.GL_ALL_ATTRIB_BITS}" })
            assertEquals(1, gl.events.count { it == "popAttrib" })
            assertEquals(1, gl.events.count { it == "pushMatrix" })
            assertEquals(1, gl.events.count { it == "popMatrix" })
            assertEquals("matrixMode:${GL11.GL_MODELVIEW}", gl.events.last { it.startsWith("matrixMode:") })
            assertTrue("disable:${GL11.GL_TEXTURE_2D}" in gl.events)
            assertTrue("activeTexture:${OpenGlHelper.defaultTexUnit}" in gl.events)
            assertEquals("activeTexture:${RecordingGl.ORIGINAL_UNIT}", gl.events.last())
            assertTrue(gl.events.none { it.startsWith("bindTexture") })
        }
    }

    private class RecordingGl : MissileDisplayGl {
        val events = mutableListOf<String>()
        override fun pushAttrib(mask: Int) { events += "pushAttrib:$mask" }
        override fun popAttrib() { events += "popAttrib" }
        override fun matrixMode(mode: Int) { events += "matrixMode:$mode" }
        override fun pushMatrix() { events += "pushMatrix" }
        override fun popMatrix() { events += "popMatrix" }
        override fun translated(x: Double, y: Double, z: Double) { events += "translate:$x,$y,$z" }
        override fun rotate(angle: Float, x: Float, y: Float, z: Float) { events += "rotate:$angle,$x,$y,$z" }
        override fun disable(capability: Int) { events += "disable:$capability" }
        override fun enable(capability: Int) { events += "enable:$capability" }
        override fun colorMaterial(face: Int, mode: Int) { events += "colorMaterial:$face,$mode" }
        override fun color(red: Float, green: Float, blue: Float, alpha: Float) { events += "color:$red,$green,$blue,$alpha" }
        override fun activeTextureUnit(): Int = ORIGINAL_UNIT
        override fun activeTexture(unit: Int) { events += "activeTexture:$unit" }

        companion object {
            const val ORIGINAL_UNIT = 33986
        }
    }
}
