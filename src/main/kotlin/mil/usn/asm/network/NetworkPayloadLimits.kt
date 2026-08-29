package mil.usn.asm.network

import io.netty.buffer.ByteBuf
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.util.zip.GZIPInputStream

/** Hard limits shared by packet decoders. Network input is never trusted. */
object NetworkPayloadLimits {
    const val CABLE_CHUNK_BYTES: Int = 200
    const val MAX_COMPRESSED_RADAR_BYTES: Int = 1 shl 20
    const val MAX_EXPANDED_RADAR_BYTES: Int = 4 shl 20
    const val MAX_RADAR_ENTITIES: Int = 8192
    const val MAX_DEBUG_POINTS: Int = 8192
    const val MAX_RECORDED_DATA_NAMES: Int = 1024
    const val MAX_RECORDING_NAME_CHARS: Int = 128
    const val MAX_RECORDING_NAME_WIRE_BYTES: Int = 520
    const val MAX_LSD_OPERATION_PAYLOAD_BYTES: Int = 1 + MAX_RECORDING_NAME_WIRE_BYTES
    const val MAX_LSD_PLAYBACK_SPEED: Int = 20
}

internal fun ByteBuf.requireReadableBytes(count: Int, field: String) {
    require(count >= 0 && readableBytes() >= count) {
        "truncated packet while reading $field: need $count bytes, have ${readableBytes()}"
    }
}

internal fun ByteBuf.readRemainingBytes(maxBytes: Int, field: String): ByteArray {
    val size = readableBytes()
    require(size <= maxBytes) { "$field is $size bytes; maximum is $maxBytes" }
    return ByteArray(size).also(::readBytes)
}

internal fun checkedNetworkCount(value: Int, maximum: Int, field: String): Int {
    require(value in 0..maximum) { "$field count $value is outside 0..$maximum" }
    return value
}

/**
 * Expands a whole GZIP packet under both compressed and expanded byte limits.
 * Limiting only the wire size is insufficient because a tiny gzip bomb can
 * otherwise allocate an arbitrary amount of memory on the game thread.
 */
internal fun ByteBuf.readBoundedGzip(
    maxCompressedBytes: Int = NetworkPayloadLimits.MAX_COMPRESSED_RADAR_BYTES,
    maxExpandedBytes: Int = NetworkPayloadLimits.MAX_EXPANDED_RADAR_BYTES,
): DataInputStream {
    val compressed = readRemainingBytes(maxCompressedBytes, "compressed payload")
    val expanded = ByteArrayOutputStream(minOf(maxExpandedBytes, 8192))
    GZIPInputStream(ByteArrayInputStream(compressed)).use { gzip ->
        val chunk = ByteArray(8192)
        var total = 0
        while (true) {
            val read = gzip.read(chunk)
            if (read < 0) break
            total += read
            require(total <= maxExpandedBytes) {
                "expanded payload exceeds $maxExpandedBytes bytes"
            }
            expanded.write(chunk, 0, read)
        }
    }
    return DataInputStream(ByteArrayInputStream(expanded.toByteArray()))
}

internal fun DataInputStream.requireFullyConsumed() {
    require(available() == 0) { "packet has ${available()} trailing decoded bytes" }
}

/** A recording name is a basename, never a path supplied by the peer. */
internal fun isSafeRecordingName(name: String): Boolean =
    name.isNotBlank() &&
        name.length <= NetworkPayloadLimits.MAX_RECORDING_NAME_CHARS &&
        name != "." && name != ".." &&
        name.none { it == '/' || it == '\\' || it == '\u0000' || Character.isISOControl(it) }
