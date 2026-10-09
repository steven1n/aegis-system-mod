package mil.usn.asm.modelLoader

import java.io.BufferedReader
import java.io.Reader
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.Charset
import kotlin.math.cos
import kotlin.math.sqrt

/** CPU-side representation of a Metasequoia text model. It contains no OpenGL state. */
data class MqoModelData(val groups: List<MqoGroup>) {
    val vertexCount: Int get() = groups.fold(0) { count, group -> count + group.vertices.size }
    val triangleCount: Int get() = groups.fold(0) { count, group -> count + group.triangles.size }
    fun containsPart(name: String): Boolean = groups.any { it.name.equals(name, ignoreCase = true) }
}

data class MqoGroup(
    val name: String,
    val vertices: List<MqoVertex>,
    val triangles: List<MqoTriangle>,
)

data class MqoVertex(val x: Float, val y: Float, val z: Float) {
    operator fun minus(other: MqoVertex) = MqoVertex(x - other.x, y - other.y, z - other.z)
    operator fun plus(other: MqoVertex) = MqoVertex(x + other.x, y + other.y, z + other.z)
    operator fun div(value: Float) = MqoVertex(x / value, y / value, z / value)

    fun cross(other: MqoVertex) = MqoVertex(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x,
    )

    fun dot(other: MqoVertex): Float = x * other.x + y * other.y + z * other.z

    fun normalized(): MqoVertex {
        val length = sqrt(dot(this))
        return if (length <= 1.0e-8f) MqoVertex(0f, 1f, 0f) else this / length
    }
}

data class MqoUv(val u: Float, val v: Float)

data class MqoTriangle(
    val vertexIndices: IntArray,
    val textureCoordinates: List<MqoUv>,
    val cornerNormals: List<MqoVertex>,
) {
    init {
        require(vertexIndices.size == 3)
        require(textureCoordinates.size == 3)
        require(cornerNormals.size == 3)
    }

    override fun equals(other: Any?): Boolean = other is MqoTriangle &&
        vertexIndices.contentEquals(other.vertexIndices) &&
        textureCoordinates == other.textureCoordinates && cornerNormals == other.cornerNormals

    override fun hashCode(): Int = 31 * vertexIndices.contentHashCode() +
        31 * textureCoordinates.hashCode() + cornerNormals.hashCode()
}

/** Strict parser for the subset emitted by Metasequoia and used by the original mod. */
object MqoParser {
    private val objectPattern = Regex("""^Object\s+\"([^\"]+)\"\s*\{""")
    private val vertexPattern = Regex("""^vertex\s+(\d+)\s*\{""")
    private val facePattern = Regex("""^face\s+(\d+)\s*\{""")
    private val vertexIdsPattern = Regex("""V\(([^)]*)\)""")
    private val uvPattern = Regex("""UV\(([^)]*)\)""")

    fun parse(bytes: ByteArray, sourceName: String = "<bytes>"): MqoModelData {
        val text = try {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes)).toString()
        } catch (_: CharacterCodingException) {
            // Several original Japanese MQO files are Windows-31J, while newer assets are UTF-8.
            Charset.forName("Windows-31J").decode(ByteBuffer.wrap(bytes)).toString()
        }
        return parse(text.reader(), sourceName)
    }

    fun parse(reader: Reader, sourceName: String = "<reader>"): MqoModelData {
        val lines = BufferedReader(reader).readLines()
        require(lines.firstOrNull { it.isNotBlank() }?.trim() == "Metasequoia Document") {
            "$sourceName is not a Metasequoia text model"
        }

        val groups = mutableListOf<MqoGroup>()
        var lineIndex = 0
        while (lineIndex < lines.size) {
            val objectMatch = objectPattern.matchEntire(lines[lineIndex].trim())
            if (objectMatch == null) {
                lineIndex++
                continue
            }

            val groupName = objectMatch.groupValues[1]
            var shading = false
            var facetDegrees = 59.5
            var vertices: List<MqoVertex>? = null
            val rawFaces = mutableListOf<RawFace>()
            lineIndex++

            while (lineIndex < lines.size) {
                val line = lines[lineIndex].trim()
                when {
                    line.startsWith("shading ") -> shading = line.substringAfter("shading ").trim() == "1"
                    line.startsWith("facet ") -> facetDegrees = line.substringAfter("facet ").trim().toDouble()
                    vertexPattern.matches(line) -> {
                        val count = vertexPattern.matchEntire(line)!!.groupValues[1].toInt()
                        val parsed = ArrayList<MqoVertex>(count)
                        lineIndex++
                        while (lineIndex < lines.size && parsed.size < count) {
                            val vertexLine = lines[lineIndex].trim()
                            if (vertexLine.isNotEmpty()) {
                                val values = vertexLine.split(Regex("\\s+")).map(String::toFloat)
                                require(values.size == 3) { "$sourceName:${lineIndex + 1}: invalid vertex" }
                                // The original loader converts Metasequoia centimetres to Minecraft blocks.
                                parsed += MqoVertex(values[0] / 100f, values[1] / 100f, values[2] / 100f)
                            }
                            lineIndex++
                        }
                        require(parsed.size == count) { "$sourceName: truncated vertex section for $groupName" }
                        vertices = parsed
                        if (lineIndex < lines.size && lines[lineIndex].trim() == "}") lineIndex++
                        continue
                    }
                    facePattern.matches(line) -> {
                        val count = facePattern.matchEntire(line)!!.groupValues[1].toInt()
                        lineIndex++
                        var parsedFaces = 0
                        while (lineIndex < lines.size && parsedFaces < count) {
                            val faceLine = lines[lineIndex].trim()
                            if (faceLine.isNotEmpty()) {
                                rawFaces += parseFace(faceLine, sourceName, lineIndex + 1)
                                parsedFaces++
                            }
                            lineIndex++
                        }
                        require(parsedFaces == count) { "$sourceName: truncated face section for $groupName" }
                        if (lineIndex < lines.size && lines[lineIndex].trim() == "}") lineIndex++
                        continue
                    }
                    line == "}" -> break
                }
                lineIndex++
            }

            val groupVertices = requireNotNull(vertices) { "$sourceName: object $groupName has no vertices" }
            groups += buildGroup(groupName, groupVertices, rawFaces, shading, facetDegrees, sourceName)
            lineIndex++
        }

        require(groups.isNotEmpty()) { "$sourceName contains no model objects" }
        return MqoModelData(groups)
    }

    private fun parseFace(line: String, sourceName: String, lineNumber: Int): RawFace {
        val vertexCount = line.substringBefore(' ').toIntOrNull()
            ?: error("$sourceName:$lineNumber: invalid face vertex count")
        require(vertexCount >= 3) { "$sourceName:$lineNumber: face must have at least three vertices" }
        val ids = vertexIdsPattern.find(line)?.groupValues?.get(1)
            ?.trim()?.split(Regex("\\s+"))?.map(String::toInt)
            ?: error("$sourceName:$lineNumber: face has no V(...) section")
        require(ids.size == vertexCount) { "$sourceName:$lineNumber: face vertex count mismatch" }

        val uvValues = uvPattern.find(line)?.groupValues?.get(1)
            ?.trim()?.split(Regex("\\s+"))?.map(String::toFloat).orEmpty()
        require(uvValues.isEmpty() || uvValues.size == vertexCount * 2) {
            "$sourceName:$lineNumber: face UV count mismatch"
        }
        val uvs = if (uvValues.isEmpty()) {
            List(vertexCount) { MqoUv(0f, 0f) }
        } else {
            List(vertexCount) { index -> MqoUv(uvValues[index * 2], uvValues[index * 2 + 1]) }
        }
        return RawFace(ids, uvs)
    }

    private fun buildGroup(
        name: String,
        vertices: List<MqoVertex>,
        faces: List<RawFace>,
        shading: Boolean,
        facetDegrees: Double,
        sourceName: String,
    ): MqoGroup {
        data class PendingTriangle(val ids: IntArray, val uvs: List<MqoUv>, val faceNormal: MqoVertex)

        val pending = mutableListOf<PendingTriangle>()
        faces.forEach { face ->
            face.ids.forEach { require(it in vertices.indices) { "$sourceName: vertex index $it out of bounds in $name" } }
            // Match the original loader's fan triangulation and reversed MQO winding.
            for (index in 0 until face.ids.size - 2) {
                val sourceIndices = intArrayOf(index + 2, index + 1, 0)
                val ids = IntArray(3) { face.ids[sourceIndices[it]] }
                val uvs = List(3) { face.uvs[sourceIndices[it]] }
                val normal = (vertices[ids[1]] - vertices[ids[0]])
                    .cross(vertices[ids[2]] - vertices[ids[0]]).normalized()
                pending += PendingTriangle(ids, uvs, normal)
            }
        }

        val adjacentNormals = Array(vertices.size) { mutableListOf<MqoVertex>() }
        pending.forEach { triangle -> triangle.ids.forEach { adjacentNormals[it] += triangle.faceNormal } }
        val facetCos = cos(Math.toRadians(facetDegrees)).toFloat()
        val triangles = pending.map { triangle ->
            val normals = triangle.ids.map { vertexIndex ->
                if (!shading) {
                    triangle.faceNormal
                } else {
                    val compatible = adjacentNormals[vertexIndex].filter { it.dot(triangle.faceNormal) >= facetCos }
                    compatible.fold(MqoVertex(0f, 0f, 0f), MqoVertex::plus).normalized()
                }
            }
            MqoTriangle(triangle.ids, triangle.uvs, normals)
        }
        return MqoGroup(name, vertices, triangles)
    }

    private data class RawFace(val ids: List<Int>, val uvs: List<MqoUv>)
}
