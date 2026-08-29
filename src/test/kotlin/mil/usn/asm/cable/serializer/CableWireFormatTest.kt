package mil.usn.asm.cable.serializer

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * [CableWireFormat]（GZIP + 分片）与 [ChunkedPacketAccumulator] 的验证。
 *
 * 由 `src/main` 里的 `CableWireFormatSmokeTest.kt` 迁移而来，断言逐条保留。
 */
class CableWireFormatTest {

    /**
     * 多分片用例一律用**随机（不可压缩）字节**而不是重复字符串：高度重复的数据
     * 经 GZIP 会缩到 CHUNK_SIZE 以下只剩一个分片，那就验不到"多分片往返"了。
     */
    private val multiChunkPayload = Random(2).nextBytes(CableWireFormat.CHUNK_SIZE * 3)

    @Test
    fun `compress decompress 往返还原原始数据`() {
        val original = "hello cable network".repeat(50).toByteArray()

        assertContentEquals(original, CableWireFormat.decompress(CableWireFormat.compress(original)))
    }

    @Test
    fun `compress 对重复数据确实产生压缩`() {
        val original = "hello cable network".repeat(50).toByteArray()

        assertTrue(CableWireFormat.compress(original).size < original.size)
    }

    @Test
    fun `chunk reassemble 在各种边界尺寸上往返正确`() {
        val sizes = listOf(0, 1, 199, 200, 201, 999, CableWireFormat.CHUNK_SIZE * 5)
        for (size in sizes) {
            val data = Random.nextBytes(size)
            val chunks = CableWireFormat.chunk(data)

            assertContentEquals(data, CableWireFormat.reassemble(chunks), "size=$size 往返失败")

            if (size > 0) {
                val expected = (size + CableWireFormat.CHUNK_SIZE - 1) / CableWireFormat.CHUNK_SIZE
                assertEquals(expected, chunks.size, "size=$size 的分片数不对")
            }
        }
    }

    @Test
    fun `encode 对大的不可压缩载荷产生多个分片且每片不超过 CHUNK_SIZE`() {
        val encoded = CableWireFormat.encode(multiChunkPayload)

        assertTrue(encoded.size > 1, "应产生多个分片")
        assertTrue(encoded.all { it.size <= CableWireFormat.CHUNK_SIZE }, "每片都不得超过 CHUNK_SIZE")
    }

    @Test
    fun `encode decode 往返还原载荷`() {
        val encoded = CableWireFormat.encode(multiChunkPayload)

        assertContentEquals(multiChunkPayload, CableWireFormat.decode(encoded))
    }

    @Test
    fun `累加器在最后一个分片到达之前一直返回 null`() {
        val encoded = CableWireFormat.encode(multiChunkPayload)
        val accumulator = ChunkedPacketAccumulator()
        var sawNonNullEarly = false
        var finalResult: ByteArray? = null

        for (index in encoded.indices) {
            val partial = accumulator.receive(42, index, encoded.size, encoded[index])
            if (index < encoded.lastIndex) {
                if (partial != null) sawNonNullEarly = true
            } else {
                finalResult = partial
            }
        }

        assertFalse(sawNonNullEarly, "凑齐之前不应返回结果")
        assertContentEquals(multiChunkPayload, assertNotNull(finalResult, "最后一片应产出结果"))
    }

    @Test
    fun `分片乱序到达也能正确重组`() {
        val encoded = CableWireFormat.encode(multiChunkPayload)
        val accumulator = ChunkedPacketAccumulator()
        var result: ByteArray? = null

        for (index in encoded.indices.shuffled(Random(1))) {
            accumulator.receive(42, index, encoded.size, encoded[index])?.let { result = it }
        }

        assertContentEquals(multiChunkPayload, assertNotNull(result, "乱序也应最终产出结果"))
    }

    @Test
    fun `不同 packetId 的两个包交错到达互不干扰`() {
        val accumulator = ChunkedPacketAccumulator()
        val payloadA = "packet A".repeat(100).toByteArray()
        val payloadB = "packet B".repeat(100).toByteArray()
        val encodedA = CableWireFormat.encode(payloadA)
        val encodedB = CableWireFormat.encode(payloadB)

        var resultA: ByteArray? = null
        var resultB: ByteArray? = null
        for (i in encodedA.indices) {
            resultA = accumulator.receive(1, i, encodedA.size, encodedA[i]) ?: resultA
            if (i < encodedB.size) {
                resultB = accumulator.receive(2, i, encodedB.size, encodedB[i]) ?: resultB
            }
        }

        assertContentEquals(payloadA, assertNotNull(resultA, "包 A 应重组成功"))
        assertContentEquals(payloadB, assertNotNull(resultB, "包 B 应重组成功"))
    }

    @Test
    fun `原版负 packetId 终止标记能完成多分片重组`() {
        val encoded = CableWireFormat.encode(multiChunkPayload)
        val accumulator = ChunkedPacketAccumulator()
        var result: ByteArray? = null

        encoded.forEachIndexed { index, chunk ->
            val signedId = if (index == encoded.lastIndex) 42.inv() else 42
            result = accumulator.receive(signedId, chunk) ?: result
        }

        assertContentEquals(multiChunkPayload, assertNotNull(result))
    }

    @Test
    fun `world reset discards incomplete legacy chunks before packet ids are reused`() {
        val accumulator = ChunkedPacketAccumulator()
        val staleChunks = CableWireFormat.encode(multiChunkPayload)
        assertTrue(staleChunks.size > 1)
        assertEquals(null, accumulator.receive(77, staleChunks.first()))

        accumulator.clear()

        val freshPayload = "fresh world".toByteArray()
        val freshChunks = CableWireFormat.encode(freshPayload)
        assertEquals(1, freshChunks.size)
        assertContentEquals(freshPayload, accumulator.receive(77.inv(), freshChunks.single()))
    }

    @Test
    fun `world reset also discards indexed partial packets`() {
        val accumulator = ChunkedPacketAccumulator()
        val staleChunks = CableWireFormat.encode(multiChunkPayload)
        assertEquals(null, accumulator.receive(12, 0, staleChunks.size, staleChunks.first()))

        accumulator.clear()

        val freshPayload = "indexed fresh world".toByteArray()
        val freshChunks = CableWireFormat.encode(freshPayload)
        assertContentEquals(
            freshPayload,
            accumulator.receive(12, 0, freshChunks.size, freshChunks.single()),
        )
    }
}
