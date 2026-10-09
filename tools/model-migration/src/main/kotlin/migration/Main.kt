package migration

import mil.usn.asm.modelLoader.MqoModelData
import mil.usn.asm.modelLoader.MqoParser
import java.io.File
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.Charset
import java.security.MessageDigest

// Offline only. The adjacent parser is an unchanged copy of dd71158's MqoModelData.kt.
private const val BASELINE = "dd71158"
private const val PARSER_HASH = "03ced277e46f159d43f79473c2be7e71ce338984ba27c594bf74c3c9e0732a7e"
private const val MODEL_PATH = "src/main/resources/assets/asm/models"

fun main(args: Array<String>) {
    require(args.size == 4 && args[0] == "--output" && args[2] == "--manifest") {
        "Usage: run --args='--output <dir> --manifest <file>'"
    }
    val root = generateSequence(File(".").canonicalFile) { it.parentFile }
        .first { File(it, "docs/model-migration/names.json").isFile }
    val mappingFile = File(root, "docs/model-migration/names.json")
    val mappingText = mappingFile.readText(Charsets.UTF_8)
    require(Regex("\"baseline\"\\s*:\\s*\"([^\"]+)\"").find(mappingText)?.groupValues?.get(1) == BASELINE)
    val entries = Regex("(?m)^\\s*\"([^\"]+\\.(?:mqo|obj))\"\\s*:\\s*\"([^\"]+\\.obj)\"\\s*,?\\s*$")
        .findAll(mappingText).map { it.groupValues[1] to it.groupValues[2] }.toList()
    require(entries.size == 58 && entries.count { it.first.endsWith(".mqo") } == 45)
    require(entries.map { it.first }.toSet().size == 58 && entries.map { it.second }.toSet().size == 58)
    require(entries.map { it.second.lowercase() }.toSet().size == 58)
    val baselineSha = git(root, "rev-parse", BASELINE).toString(Charsets.UTF_8).trim()
    val parserCopy = File(root, "tools/model-migration/src/main/kotlin/mil/usn/asm/modelLoader/MqoModelData.kt")
    require(hash(parserCopy.readBytes()) == PARSER_HASH)
    require(hash(git(root, "show", BASELINE + ":src/main/kotlin/mil/usn/asm/modelLoader/MqoModelData.kt")) == PARSER_HASH)

    val output = File(args[1]).canonicalFile
    val manifest = File(args[3]).canonicalFile
    require(output != root && !root.toPath().startsWith(output.toPath()))
    val records = mutableListOf<Pair<String, ByteArray>>()
    val details = mutableListOf<String>()
    var groupTotal = 0
    var vertexTotal = 0
    var triangleTotal = 0
    for ((sourceName, outputName) in entries) {
        val input = git(root, "show", BASELINE + ":" + MODEL_PATH + "/" + sourceName)
        val current = File(root, MODEL_PATH + "/" + sourceName)
        if (current.parentFile.list()?.contains(sourceName) == true) require(current.readBytes().contentEquals(input)) {
            "working source differs from baseline: " + sourceName
        }
        val inputHash = hash(input)
        if (sourceName.endsWith(".mqo")) {
            val model = MqoParser.parse(input, sourceName)
            require(model.groups.map { it.name }.toSet().size == model.groups.size)
            val obj = export(model, sourceName)
            verifyObj(obj, model, outputName)
            val groups = model.groups.joinToString(",") {
                "{\"name\":" + json(it.name) + ",\"vertices\":" + it.vertices.size +
                    ",\"triangles\":" + it.triangles.size + "}"
            }
            details += "    {\"source\":" + json(sourceName) + ",\"output\":" + json(outputName) +
                ",\"kind\":\"converted\",\"sourceSha256\":\"" + inputHash +
                "\",\"outputSha256\":\"" + hash(obj) + "\",\"groups\":[" + groups +
                "],\"vertexCount\":" + model.vertexCount + ",\"triangleCount\":" +
                model.triangleCount + ",\"sourceMaterialSection\":" + json(materialSection(decode(input))) + "}"
            groupTotal += model.groups.size
            vertexTotal += model.vertexCount
            triangleTotal += model.triangleCount
            records += outputName to obj
        } else {
            details += "    {\"source\":" + json(sourceName) + ",\"output\":" + json(outputName) +
                ",\"kind\":\"bytePreservedRename\",\"sourceSha256\":\"" + inputHash +
                "\",\"outputSha256\":\"" + inputHash + "\"}"
            records += outputName to input
        }
    }
    require(entries.contains("spg_62.mqo" to "SPG_62.obj"))
    require(entries.contains("spg_62.obj" to "SPG_62_LEGACY.obj"))
    val manifestBytes = ("{\n" +
        "  \"schema\": 1,\n" +
        "  \"baseline\": " + json(baselineSha) + ",\n" +
        "  \"mappingSha256\": " + json(hash(mappingFile.readBytes())) + ",\n" +
        "  \"offlineParserSha256\": " + json(PARSER_HASH) + ",\n" +
        "  \"uvConvention\": \"OBJ vt.v = 1.0 - runtimeV; parse as Double, flip in Double, cast to Float\",\n" +
        "  \"geometryContract\": \"MqoParser block units, reversed fan triangles, source group names, per-corner UV and normals; author transforms not baked\",\n" +
        "  \"materialContract\": \"Source Material text is provenance only; runtime renderers bind textures separately; no MTL or texture inferred\",\n" +
        "  \"totals\": {\"converted\":45,\"bytePreservedRenames\":13,\"outputs\":58,\"groups\":" +
        groupTotal + ",\"vertices\":" + vertexTotal + ",\"triangles\":" + triangleTotal + "},\n" +
        "  \"models\": [\n" + details.joinToString(",\n") + "\n  ]\n}\n").toByteArray(Charsets.UTF_8)

    output.mkdirs()
    require(output.isDirectory)
    records.forEach { (name, bytes) ->
        val target = File(output, name)
        require(!target.exists() || target.readBytes().contentEquals(bytes)) {
            "refusing to overwrite differing output " + target
        }
    }
    require(!manifest.exists() || manifest.readBytes().contentEquals(manifestBytes)) {
        "refusing to overwrite differing manifest " + manifest
    }
    records.forEach { (name, bytes) -> File(output, name).writeBytes(bytes) }
    manifest.parentFile.mkdirs()
    manifest.writeBytes(manifestBytes)
    println("PASS 45 MQO -> OBJ; 13 byte-preserved OBJ; 58 names; " + groupTotal +
        " groups, " + vertexTotal + " vertices, " + triangleTotal + " triangles")
    println("manifest " + hash(manifestBytes) + "; source baseline " + baselineSha)
}

private fun export(model: MqoModelData, sourceName: String): ByteArray {
    val out = StringBuilder("# Converted from pinned " + BASELINE + "/" + sourceName + " by offline MqoParser\n")
    var vertexBase = 0
    var uvBase = 0
    var normalBase = 0
    for (group in model.groups) {
        require(!group.name.contains('\n') && !group.name.contains('\r'))
        out.append("g ").append(group.name).append('\n')
        group.vertices.forEach { v ->
            out.append("v ").append(v.x).append(' ').append(v.y).append(' ').append(v.z).append('\n')
        }
        group.triangles.forEach { triangle -> triangle.textureCoordinates.forEach { uv ->
            out.append("vt ").append(uv.u).append(' ').append(1.0 - uv.v.toDouble()).append('\n')
        } }
        group.triangles.forEach { triangle -> triangle.cornerNormals.forEach { n ->
            out.append("vn ").append(n.x).append(' ').append(n.y).append(' ').append(n.z).append('\n')
        } }
        group.triangles.forEachIndexed { index, triangle ->
            out.append("f")
            for (corner in 0..2) {
                out.append(' ').append(vertexBase + triangle.vertexIndices[corner] + 1)
                    .append('/').append(uvBase + index * 3 + corner + 1)
                    .append('/').append(normalBase + index * 3 + corner + 1)
            }
            out.append('\n')
        }
        vertexBase += group.vertices.size
        uvBase += group.triangles.size * 3
        normalBase += group.triangles.size * 3
    }
    return out.toString().toByteArray(Charsets.UTF_8)
}

// Strict readback checks every record and positive index, including winding and hidden groups.
private fun verifyObj(bytes: ByteArray, model: MqoModelData, name: String) {
    val lines = bytes.toString(Charsets.UTF_8).lineSequence()
        .filter { it.isNotBlank() && !it.startsWith("#") }.iterator()
    var vertexBase = 0
    var uvBase = 0
    var normalBase = 0
    for (group in model.groups) {
        require(lines.next() == "g " + group.name) { name + ": group changed" }
        for (v in group.vertices) {
            val p = lines.next().split(' ')
            require(p.size == 4 && p[0] == "v" &&
                bits(p[1].toFloat(), v.x) && bits(p[2].toFloat(), v.y) && bits(p[3].toFloat(), v.z)) {
                name + ": vertex changed"
            }
        }
        group.triangles.forEach { triangle -> triangle.textureCoordinates.forEach { uv ->
            val p = lines.next().split(' ')
            require(p.size == 3 && p[0] == "vt" && bits(p[1].toFloat(), uv.u) &&
                bits((1.0 - p[2].toDouble()).toFloat(), uv.v)) { name + ": UV changed" }
        } }
        group.triangles.forEach { triangle -> triangle.cornerNormals.forEach { n ->
            val p = lines.next().split(' ')
            require(p.size == 4 && p[0] == "vn" &&
                bits(p[1].toFloat(), n.x) && bits(p[2].toFloat(), n.y) && bits(p[3].toFloat(), n.z)) {
                name + ": normal changed"
            }
        } }
        group.triangles.forEachIndexed { index, triangle ->
            val p = lines.next().split(' ')
            require(p.size == 4 && p[0] == "f") { name + ": triangle changed" }
            for (corner in 0..2) {
                val expected = (vertexBase + triangle.vertexIndices[corner] + 1).toString() +
                    "/" + (uvBase + index * 3 + corner + 1) + "/" +
                    (normalBase + index * 3 + corner + 1)
                require(p[corner + 1] == expected) { name + ": index/winding changed" }
            }
        }
        vertexBase += group.vertices.size
        uvBase += group.triangles.size * 3
        normalBase += group.triangles.size * 3
    }
    require(!lines.hasNext()) { name + ": trailing geometry" }
}

private fun bits(a: Float, b: Float) = java.lang.Float.floatToRawIntBits(a) == java.lang.Float.floatToRawIntBits(b)
private fun decode(bytes: ByteArray): String = try {
    Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString()
} catch (_: CharacterCodingException) {
    Charset.forName("Windows-31J").decode(ByteBuffer.wrap(bytes)).toString()
}

private fun materialSection(source: String): String {
    val start = Regex("(?m)^Material\\s+\\d+\\s*\\{").find(source)?.range?.first ?: return ""
    var depth = 0
    for (index in start until source.length) {
        when (source[index]) {
            '{' -> depth++
            '}' -> if (--depth == 0) return source.substring(start, index + 1)
        }
    }
    error("truncated Material section")
}

private fun json(value: String): String = buildString {
    append('"')
    value.forEach { c ->
        when (c) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (c.code < 0x20) append("\\u%04x".format(c.code)) else append(c)
        }
    }
    append('"')
}
private fun hash(bytes: ByteArray) = MessageDigest.getInstance("SHA-256")
    .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
private fun git(root: File, vararg args: String): ByteArray {
    val process = ProcessBuilder(listOf("git", "-C", root.absolutePath) + args).start()
    val output = process.inputStream.readBytes()
    val error = process.errorStream.readBytes().toString(Charsets.UTF_8)
    require(process.waitFor() == 0) { "git " + args.joinToString(" ") + " failed: " + error }
    return output
}
