package mil.usn.asm.cable.serializer

import kotlin.random.Random

/**
 * Manual smoke test for [CableWireFormat] and [ChunkedPacketAccumulator],
 * run as a plain `main()` (see `cable/CableSmokeTest.kt` for the same
 * approach and rationale).
 */
fun main() {
    var failures = 0
    fun check(label: String, condition: Boolean) {
        val status = if (condition) "PASS" else "FAIL"
        if (!condition) failures++
        println("[$status] $label")
    }

    // --- 1. Compress/decompress round-trip ---
    val original = "hello cable network".repeat(50).toByteArray()
    val compressed = CableWireFormat.compress(original)
    val decompressed = CableWireFormat.decompress(compressed)
    check("decompress(compress(x)) == x", decompressed.contentEquals(original))
    check("compression actually shrinks repetitive data", compressed.size < original.size)

    // --- 2. Chunk/reassemble round-trip, various sizes ---
    val sizesToTest = listOf(0, 1, 199, 200, 201, 999, CableWireFormat.CHUNK_SIZE * 5)
    for (size in sizesToTest) {
        val data = Random.nextBytes(size)
        val chunks = CableWireFormat.chunk(data)
        val reassembled = CableWireFormat.reassemble(chunks)
        check("reassemble(chunk(x)) == x for size=$size", reassembled.contentEquals(data))
        if (size > 0) {
            val expectedChunkCount = (size + CableWireFormat.CHUNK_SIZE - 1) / CableWireFormat.CHUNK_SIZE
            check("chunk count is correct for size=$size", chunks.size == expectedChunkCount)
        }
    }

    // --- 3. Full encode/decode round-trip (compress + chunk together) ---
    // Uses random (incompressible) bytes rather than a repetitive string —
    // highly repetitive test data compresses so well under GZIP that it can
    // shrink below CHUNK_SIZE and produce only one chunk, which would test
    // the wrong thing here (we specifically want to confirm multi-chunk
    // payloads round-trip correctly).
    val payload = Random(2).nextBytes(CableWireFormat.CHUNK_SIZE * 3)
    val encoded = CableWireFormat.encode(payload)
    check("encode() produces multiple chunks for a large, incompressible payload", encoded.size > 1)
    check("every chunk is at most CHUNK_SIZE bytes", encoded.all { it.size <= CableWireFormat.CHUNK_SIZE })
    val decoded = CableWireFormat.decode(encoded)
    check("decode(encode(x)) == x", decoded.contentEquals(payload))

    // --- 4. ChunkedPacketAccumulator: returns null until every chunk has arrived, then the correct result ---
    val orderedAccumulator = ChunkedPacketAccumulator()
    val packetId = 42
    var sawNonNullBeforeLastChunk = false
    var finalResult: ByteArray? = null
    for (index in encoded.indices) {
        val partial = orderedAccumulator.receive(packetId, index, encoded.size, encoded[index])
        if (index < encoded.lastIndex) {
            if (partial != null) sawNonNullBeforeLastChunk = true
        } else {
            finalResult = partial
        }
    }
    check("accumulator returns null for every chunk except the last one", !sawNonNullBeforeLastChunk)
    check("accumulator returns the correctly reassembled payload on the last chunk", finalResult?.contentEquals(payload) == true)

    // --- 5. ChunkedPacketAccumulator: reassembles correctly even if chunks arrive out of order ---
    val outOfOrderAccumulator = ChunkedPacketAccumulator()
    val shuffledIndices = encoded.indices.shuffled(Random(1))
    var outOfOrderResult: ByteArray? = null
    for (index in shuffledIndices) {
        val partial = outOfOrderAccumulator.receive(packetId, index, encoded.size, encoded[index])
        if (partial != null) outOfOrderResult = partial
    }
    check("accumulator reassembles correctly even when chunks arrive out of order", outOfOrderResult?.contentEquals(payload) == true)

    // --- 6. Two concurrent packets (different packetIds) don't interfere with each other ---
    val accumulator2 = ChunkedPacketAccumulator()
    val payloadA = "packet A".repeat(100).toByteArray()
    val payloadB = "packet B".repeat(100).toByteArray()
    val encodedA = CableWireFormat.encode(payloadA)
    val encodedB = CableWireFormat.encode(payloadB)

    var resultA: ByteArray? = null
    var resultB: ByteArray? = null
    // Interleave sending chunks from both packets.
    for (i in encodedA.indices) {
        resultA = accumulator2.receive(1, i, encodedA.size, encodedA[i]) ?: resultA
        if (i < encodedB.size) resultB = accumulator2.receive(2, i, encodedB.size, encodedB[i]) ?: resultB
    }
    check("packet A reassembles correctly despite interleaving with packet B", resultA?.contentEquals(payloadA) == true)
    check("packet B reassembles correctly despite interleaving with packet A", resultB?.contentEquals(payloadB) == true)

    println()
    if (failures == 0) println("All checks passed.") else println("$failures check(s) FAILED.")
}