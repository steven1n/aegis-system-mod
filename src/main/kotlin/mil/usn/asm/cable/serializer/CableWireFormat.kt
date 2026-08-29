package mil.usn.asm.cable.serializer

import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * The GZIP-compress-then-chunk wire format used to sync cable network state
 * (all connected devices' port states) from server to client.
 *
 * Rewritten from `cable/serializer/ConnectionHandlerServer.kt` +
 * `ConnectionHandlerClient.kt`. This half of the protocol — compression and
 * chunking — is pure byte-array logic with no dependency on Forge's
 * networking layer, so it's written (and tested) standalone here.
 *
 * The other half — actually encoding *which* tiles/ports go into the
 * pre-compression byte stream, and actually sending/receiving the chunks as
 * real Minecraft packets — depends on infrastructure this project's
 * `network` module (not yet rewritten) is responsible for. See
 * [ChunkedPacketSink]/[ChunkedPacketSource] below for the clean boundary
 * where that gets wired in once `network` exists: this file only assumes
 * "I can hand you an ordered stream of byte-array chunks" / "here are byte-
 * array chunks in order, give me back the original bytes", not how those
 * chunks actually travel over the wire.
 */
object CableWireFormat {

    /** Matches the original mod's chunk size for cable-state sync packets. */
    const val CHUNK_SIZE = 200
    const val MAX_CHUNKS = 8192
    const val MAX_COMPRESSED_BYTES = CHUNK_SIZE * MAX_CHUNKS
    const val MAX_EXPANDED_BYTES = 16 * 1024 * 1024

    fun compress(data: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        GZIPOutputStream(out).use { it.write(data) }
        return out.toByteArray()
    }

    fun decompress(compressed: ByteArray): ByteArray {
        require(compressed.size <= MAX_COMPRESSED_BYTES) { "cable snapshot is too large" }
        val output = ByteArrayOutputStream(minOf(MAX_EXPANDED_BYTES, 8192))
        GZIPInputStream(compressed.inputStream()).use { gzip ->
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val read = gzip.read(buffer)
                if (read < 0) break
                total += read
                require(total <= MAX_EXPANDED_BYTES) { "expanded cable snapshot is too large" }
                output.write(buffer, 0, read)
            }
        }
        return output.toByteArray()
    }

    /** Splits [data] into fixed-[CHUNK_SIZE] byte arrays (the last one may be shorter). */
    fun chunk(data: ByteArray): List<ByteArray> {
        require(data.size <= MAX_COMPRESSED_BYTES) { "compressed cable snapshot is too large" }
        if (data.isEmpty()) return listOf(ByteArray(0))
        val chunks = mutableListOf<ByteArray>()
        var offset = 0
        while (offset < data.size) {
            val end = minOf(offset + CHUNK_SIZE, data.size)
            chunks.add(data.copyOfRange(offset, end))
            offset = end
        }
        return chunks
    }

    /** Reassembles chunks produced by [chunk] back into the original byte array, in order. */
    fun reassemble(chunks: List<ByteArray>): ByteArray {
        require(chunks.size in 1..MAX_CHUNKS) { "invalid cable chunk count: ${chunks.size}" }
        require(chunks.all { it.size <= CHUNK_SIZE }) { "oversized cable chunk" }
        val totalLong = chunks.sumOf { it.size.toLong() }
        require(totalLong <= MAX_COMPRESSED_BYTES) { "compressed cable snapshot is too large" }
        val total = totalLong.toInt()
        val result = ByteArray(total)
        var offset = 0
        for (c in chunks) {
            c.copyInto(result, offset)
            offset += c.size
        }
        return result
    }

    /** Full round-trip: compress then chunk, in one step (what the server side needs to do). */
    fun encode(data: ByteArray): List<ByteArray> = chunk(compress(data))

    /** Full round-trip: reassemble then decompress, in one step (what the client side needs to do). */
    fun decode(chunks: List<ByteArray>): ByteArray = decompress(reassemble(chunks))
}

/**
 * Where encoded chunks go once the server has produced them. A real
 * implementation (once `network` exists) sends each chunk as a
 * `CableConnectionDataPacketMessage`-equivalent packet; a test can just
 * collect them into a list.
 */
fun interface ChunkedPacketSink {
    fun send(packetId: Int, chunkIndex: Int, totalChunks: Int, chunk: ByteArray)
}

/**
 * Where a client accumulates incoming chunks before handing the reassembled,
 * decompressed result off to whatever actually restores per-tile port state
 * (that restoration logic — walking `-1`/`-2` tags per tile, matching by
 * class name + coordinates, delegating into `PortsContainer` — depends on
 * the `machineI`/`network` modules and is deliberately out of scope here).
 */
class ChunkedPacketAccumulator {
    private val pending = mutableMapOf<Int, MutableMap<Int, ByteArray>>()
    private val expectedCounts = mutableMapOf<Int, Int>()
    private val legacyPending = mutableMapOf<Int, MutableList<ByteArray>>()

    /** Feed one incoming chunk. Returns the fully reassembled+decompressed bytes once all chunks for [packetId] have arrived, else null. */
    fun receive(packetId: Int, chunkIndex: Int, totalChunks: Int, chunk: ByteArray): ByteArray? {
        require(totalChunks in 1..CableWireFormat.MAX_CHUNKS) { "invalid cable chunk count" }
        require(chunkIndex in 0 until totalChunks) { "invalid cable chunk index" }
        require(chunk.size <= CableWireFormat.CHUNK_SIZE) { "oversized cable chunk" }
        if (packetId !in pending && pending.size >= 4) {
            pending.clear()
            expectedCounts.clear()
        }
        val previousCount = expectedCounts[packetId]
        require(previousCount == null || previousCount == totalChunks) {
            "cable chunk count changed within one packet"
        }
        val chunksForPacket = pending.getOrPut(packetId) { mutableMapOf() }
        chunksForPacket[chunkIndex] = chunk
        expectedCounts[packetId] = totalChunks

        if (chunksForPacket.size < totalChunks) return null

        val orderedChunks = (0 until totalChunks).map { chunksForPacket.getValue(it) }
        pending.remove(packetId)
        expectedCounts.remove(packetId)
        return CableWireFormat.decode(orderedChunks)
    }

    /**
     * Original Packet 96 framing: every non-final chunk carries [packetId],
     * while the final chunk carries its bitwise inverse. Chunks are ordered by
     * the channel, so no explicit index is present on the wire.
     */
    fun receive(signedPacketId: Int, chunk: ByteArray): ByteArray? {
        require(chunk.size <= CableWireFormat.CHUNK_SIZE) { "oversized cable chunk" }
        val finalChunk = signedPacketId < 0
        val packetId = if (finalChunk) signedPacketId.inv() else signedPacketId
        if (packetId !in legacyPending) legacyPending.clear()
        val chunks = legacyPending.getOrPut(packetId) { mutableListOf() }
        require(chunks.size < CableWireFormat.MAX_CHUNKS) { "too many cable chunks" }
        chunks.add(chunk)
        if (!finalChunk) return null
        legacyPending.remove(packetId)
        return CableWireFormat.decode(chunks)
    }

    /** Drop every incomplete packet when the client leaves a world. */
    fun clear() {
        pending.clear()
        expectedCounts.clear()
        legacyPending.clear()
    }
}
