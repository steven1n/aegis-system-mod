package mil.usn.asm.modelLoader

import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.Reader
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import kotlin.math.sqrt

/** CPU-only OBJ geometry. Indices address the unmodified, global OBJ vertex table. */
data class ObjModelData(val vertices: List<ObjVertex>, val groups: List<ObjGroup>) {
    val vertexCount: Int get() = vertices.size
    val triangleCount: Int get() = groups.sumOf { it.triangles.size }
    fun containsPart(name: String): Boolean = groups.any { group ->
        group.names.any { it.equals(name, ignoreCase = true) }
    }
}

/** Adjacent `o` and `g` declarations name one mesh section; neither duplicates its faces. */
data class ObjGroup(val names: Set<String>, val triangles: List<ObjTriangle>) {
    val name: String get() = names.first()
    fun matches(name: String): Boolean = names.any { it.equals(name, ignoreCase = true) }
}

data class ObjVertex(val x: Float, val y: Float, val z: Float)
data class ObjUv(val u: Float, val v: Float)

data class ObjTriangle(
    val vertexIndices: IntArray,
    val textureCoordinates: List<ObjUv>,
    val cornerNormals: List<ObjVertex>,
) {
    init {
        require(vertexIndices.size == 3 && textureCoordinates.size == 3 && cornerNormals.size == 3)
    }

    override fun equals(other: Any?): Boolean = other is ObjTriangle &&
        vertexIndices.contentEquals(other.vertexIndices) &&
        textureCoordinates == other.textureCoordinates && cornerNormals == other.cornerNormals

    override fun hashCode(): Int = 31 * vertexIndices.contentHashCode() +
        31 * textureCoordinates.hashCode() + cornerNormals.hashCode()
}

/**
 * Bounded OBJ subset used by the converted runtime meshes and the thirteen existing OBJ files.
 * Vertices and normals are already in render units/order. OBJ V is flipped once into runtime V;
 * parse the source V as Double so converter output round-trips the original Float UV bits.
 */
object ObjParser {
    private const val MAX_BYTES = 16 * 1024 * 1024
    private const val MAX_LINES = 1_000_000
    private const val MAX_LINE_LENGTH = 16_384
    private const val MAX_ENTRIES = 250_000
    private const val MAX_TRIANGLES = 500_000
    private const val MAX_GROUPS = 8_192
    private const val MAX_FACE_CORNERS = 256
    private val whitespace = Regex("\\s+")

    fun parse(stream: InputStream, sourceName: String = "<stream>"): ObjModelData {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            require(output.size() <= MAX_BYTES - count) { "$sourceName exceeds OBJ byte limit" }
            output.write(buffer, 0, count)
        }
        return parse(output.toByteArray(), sourceName)
    }

    fun parse(bytes: ByteArray, sourceName: String = "<bytes>"): ObjModelData {
        require(bytes.size <= MAX_BYTES) { "$sourceName exceeds OBJ byte limit" }
        val text = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes)).toString()
        return parse(text.reader(), sourceName)
    }

    fun parse(reader: Reader, sourceName: String = "<reader>"): ObjModelData {
        val vertices = ArrayList<ObjVertex>()
        val uvs = ArrayList<ObjUv>()
        val normals = ArrayList<ObjVertex>()
        val groups = ArrayList<ObjGroup>()
        val currentNames = linkedSetOf<String>()
        val currentTriangles = ArrayList<ObjTriangle>()
        var triangleCount = 0
        var lineNumber = 0
        var pendingObjectName = false

        fun finishGroup() {
            if (currentNames.isNotEmpty()) {
                require(groups.size < MAX_GROUPS) { "$sourceName exceeds OBJ group limit" }
                groups += ObjGroup(currentNames.toSet(), currentTriangles.toList())
                currentTriangles.clear()
                currentNames.clear()
            }
        }

        BufferedReader(reader).use { input ->
            input.forEachLine { raw ->
                lineNumber++
                require(lineNumber <= MAX_LINES && raw.length <= MAX_LINE_LENGTH) {
                    "$sourceName exceeds OBJ line limit at $lineNumber"
                }
                val line = raw.substringBefore('#').trim()
                if (line.isEmpty()) return@forEachLine
                val fields = line.split(whitespace)
                val values = fields.drop(1)
                fun fail(reason: String): Nothing =
                    throw IllegalArgumentException("$sourceName:$lineNumber: $reason")
                fun finite(value: String): Float {
                    val parsed = value.toDoubleOrNull() ?: fail("invalid number $value")
                    val narrowed = parsed.toFloat()
                    if (!parsed.isFinite() || !narrowed.isFinite()) fail("non-finite number $value")
                    return narrowed
                }
                fun index(value: String, size: Int): Int {
                    val parsed = value.toIntOrNull() ?: fail("invalid OBJ index $value")
                    val resolved = if (parsed > 0) parsed.toLong() - 1L else size.toLong() + parsed.toLong()
                    if (parsed == 0 || resolved < 0L || resolved >= size.toLong())
                        fail("OBJ index $value outside 1..$size")
                    return resolved.toInt()
                }
                when (fields[0]) {
                    "v", "vn" -> {
                        if (values.size < 3) fail("${fields[0]} requires three coordinates")
                        val point = ObjVertex(finite(values[0]), finite(values[1]), finite(values[2]))
                        val target = if (fields[0] == "v") vertices else normals
                        if (target.size >= MAX_ENTRIES) fail("too many ${fields[0]} entries")
                        target += point
                    }
                    "vt" -> {
                        if (values.size < 2) fail("vt requires two coordinates")
                        val sourceV = values[1].toDoubleOrNull() ?: fail("invalid texture V")
                        val runtimeV = (1.0 - sourceV).toFloat()
                        if (!sourceV.isFinite() || !runtimeV.isFinite()) fail("non-finite texture V")
                        if (uvs.size >= MAX_ENTRIES) fail("too many vt entries")
                        uvs += ObjUv(finite(values[0]), runtimeV)
                    }
                    "o", "g" -> {
                        val name = values.joinToString(" ").trim()
                        if (name.isEmpty()) fail("empty ${fields[0]} name")
                        if (fields[0] == "o" || !pendingObjectName || currentTriangles.isNotEmpty()) {
                            finishGroup()
                        }
                        currentNames += name
                        pendingObjectName = fields[0] == "o"
                    }
                    "f" -> {
                        if (values.size !in 3..MAX_FACE_CORNERS) fail("face requires 3..$MAX_FACE_CORNERS corners")
                        if (currentNames.isEmpty()) currentNames += "default"
                        pendingObjectName = false
                        data class Corner(val vertex: Int, val uv: ObjUv?, val normal: ObjVertex?)
                        val corners = values.map { token ->
                            val parts = token.split('/', limit = 4)
                            if (parts.size !in 1..3 || parts[0].isEmpty()) fail("invalid face corner $token")
                            val vertex = index(parts[0], vertices.size)
                            val uv = if (parts.size > 1 && parts[1].isNotEmpty()) uvs[index(parts[1], uvs.size)] else null
                            val normal = if (parts.size > 2 && parts[2].isNotEmpty()) normals[index(parts[2], normals.size)] else null
                            Corner(vertex, uv, normal)
                        }
                        for (i in 1 until corners.lastIndex) {
                            if (triangleCount >= MAX_TRIANGLES) fail("too many triangles")
                            val triangleCorners = listOf(corners[0], corners[i], corners[i + 1])
                            val ids = triangleCorners.map { it.vertex }.toIntArray()
                            val fallback = faceNormal(vertices[ids[0]], vertices[ids[1]], vertices[ids[2]])
                            currentTriangles += ObjTriangle(
                                ids,
                                triangleCorners.map { it.uv ?: ObjUv(0f, 0f) },
                                triangleCorners.map { it.normal ?: fallback },
                            )
                            triangleCount++
                        }
                    }
                    "mtllib", "usemtl", "s" -> Unit // Texture binding belongs to each existing renderer.
                    else -> fail("unsupported OBJ statement ${fields[0]}")
                }
            }
        }
        finishGroup()
        require(triangleCount > 0) { "$sourceName has no OBJ triangles" }
        return ObjModelData(vertices, groups)
    }

    private fun faceNormal(a: ObjVertex, b: ObjVertex, c: ObjVertex): ObjVertex {
        val abx = b.x - a.x; val aby = b.y - a.y; val abz = b.z - a.z
        val acx = c.x - a.x; val acy = c.y - a.y; val acz = c.z - a.z
        val x = aby * acz - abz * acy
        val y = abz * acx - abx * acz
        val z = abx * acy - aby * acx
        val length = sqrt(x * x + y * y + z * z)
        return if (length > 1.0e-8f && length.isFinite()) ObjVertex(x / length, y / length, z / length)
        else ObjVertex(0f, 1f, 0f)
    }
}
