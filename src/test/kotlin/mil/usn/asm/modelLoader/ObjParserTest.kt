package mil.usn.asm.modelLoader

import java.io.StringReader
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ObjParserTest {
    private fun parse(text: String) = ObjParser.parse(StringReader(text.trimIndent()), "test.obj")

    @Test
    fun `corner normals UVs and source floats survive without unit scale or winding change`() {
        val model = parse("""
            g ${'$'}body
            v 1.25 2.5 -3.75
            v 2.25 2.5 -3.75
            v 1.25 3.5 -3.75
            vt 0.1 0.8999999985098839
            vt 0.2 0.7999999970197678
            vt 0.3 0.699999988079071
            vn 0 0 1
            vn 0 1 0
            vn 1 0 0
            f 1/1/1 2/2/2 3/3/3
        """)
        assertEquals(3, model.vertexCount)
        assertEquals(1, model.triangleCount)
        assertTrue(model.containsPart("${'$'}BODY"))
        assertEquals(ObjVertex(1.25f, 2.5f, -3.75f), model.vertices[0])
        val triangle = model.groups.single().triangles.single()
        assertTrue(triangle.vertexIndices.contentEquals(intArrayOf(0, 1, 2)))
        assertEquals(listOf(ObjUv(.1f, .1f), ObjUv(.2f, .2f), ObjUv(.3f, .3f)),
            triangle.textureCoordinates)
        assertEquals(listOf(ObjVertex(0f, 0f, 1f), ObjVertex(0f, 1f, 0f), ObjVertex(1f, 0f, 0f)),
            triangle.cornerNormals)
    }

    @Test
    fun `negative and vertex normal only indices resolve at face declaration`() {
        val model = parse("""
            v 0 0 0
            v 1 0 0
            v 0 1 0
            vn 0 0 1
            o obj1
            g obj1
            f -3//-1 -2//-1 -1//-1
        """)
        assertEquals(1, model.groups.size)
        assertEquals(setOf("obj1"), model.groups.single().names)
        val triangle = model.groups.single().triangles.single()
        assertTrue(triangle.vertexIndices.contentEquals(intArrayOf(0, 1, 2)))
        assertEquals(List(3) { ObjUv(0f, 0f) }, triangle.textureCoordinates)
        assertEquals(List(3) { ObjVertex(0f, 0f, 1f) }, triangle.cornerNormals)
    }

    @Test
    fun `object and group aliases refer to one face section while later sections remain distinct`() {
        val model = parse("""
            v 0 0 0
            v 1 0 0
            v 0 1 0
            o device
            g moving
            f 1 2 3
            g fixed
            f 1 3 2
        """)
        assertEquals(2, model.groups.size)
        assertEquals(setOf("device", "moving"), model.groups[0].names)
        assertEquals(setOf("fixed"), model.groups[1].names)
        assertEquals(2, model.triangleCount)
        assertTrue(model.containsPart("moving"))
        assertTrue(model.containsPart("device"))
    }

    @Test
    fun `consecutive groups keep an explicitly empty source section`() {
        val model = parse("""
            v 0 0 0
            v 1 0 0
            v 0 1 0
            g obj6
            g obj7
            f 1 2 3
        """)
        assertEquals(listOf("obj6", "obj7"), model.groups.map { it.name })
        assertEquals(listOf(0, 1), model.groups.map { it.triangles.size })
        assertTrue(model.containsPart("obj6"))
    }

    @Test
    fun `invalid indices nonfinite values and oversized faces fail closed`() {
        val prefix = "v 0 0 0\nv 1 0 0\nv 0 1 0\n"
        listOf("f 0 2 3", "f 1 2 4", "f -4 -2 -1", "f 1//1 2//1 3//1",
            "f 1/1 2/1 3/1", "f 1 2", "f ${List(257) { "1" }.joinToString(" ")}")
            .forEach { assertFailsWith<IllegalArgumentException> { parse(prefix + it) } }
        listOf("v NaN 0 0", "v Infinity 0 0", "v 1e100 0 0", "vt 0 NaN", "vn 0 0 Infinity")
            .forEach { assertFailsWith<IllegalArgumentException> { parse(prefix + it + "\nf 1 2 3") } }
    }

    @Test
    fun `legacy material statements do not require external MTL and quads fan triangulate`() {
        val model = parse("""
            mtllib missing.mtl
            o obj4
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            usemtl original
            s off
            f 1 2 3 4
        """)
        assertEquals(2, model.triangleCount)
        assertTrue(model.groups.single().triangles[1].vertexIndices.contentEquals(intArrayOf(0, 2, 3)))
    }

    @Test
    fun `all currently available OBJ files parse with bounded geometry`() {
        val root = Paths.get("src/main/resources/assets/asm/models")
        val paths = Files.list(root).use { stream ->
            stream.filter { it.fileName.toString().endsWith(".obj") }.toArray().map { it as java.nio.file.Path }
        }
        assertTrue(paths.size >= 13)
        paths.forEach { path ->
            val model = ObjParser.parse(Files.readAllBytes(path), path.fileName.toString())
            assertTrue(model.vertexCount > 0 && model.triangleCount > 0, "$path is empty")
        }
    }
}
