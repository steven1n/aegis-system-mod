package mil.usn.asm.network

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * [NetworkSerialization] 里纯 JDK 部分的验证。
 *
 * 重点是 list/collection 的往返——原 mod 反编译出来的
 * `for (i in size..0)` 是 Vineflower 的 resugar artifact，重写时修正成了
 * `repeat(size)`，这几条断言就是守住这个修正的。
 *
 * ByteBuf/UTF8 那几个 helper 需要活的 Netty 缓冲区 + Forge 的 ByteBufUtils，
 * 只能在游戏里跑，不在这里覆盖。
 *
 * 由 `src/main` 里的 `NetworkSerializationSmokeTest.kt` 迁移而来。
 */
class NetworkSerializationTest {

    @Test
    fun `writeList readList 保持元素与顺序`() {
        val original = listOf(1, 20, 300, 4000, -5)
        val out = ByteArrayOutputStream()
        out.forData().writeList(original) { d, v -> d.writeInt(v) }

        val back = ByteArrayInputStream(out.toByteArray()).toData().readList { it.readInt() }

        assertEquals(original, back)
    }

    @Test
    fun `空 list 往返得到空 list`() {
        // size=0 必须读零个元素，而不是进入循环 —— 这正是 resugar artifact 的要害
        val out = ByteArrayOutputStream()
        out.forData().writeList(emptyList<Int>()) { d, v -> d.writeInt(v) }

        val back = ByteArrayInputStream(out.toByteArray()).toData().readList { it.readInt() }

        assertTrue(back.isEmpty())
    }

    @Test
    fun `writeCollection readCollectionTo 能往返一个 Set`() {
        val original = setOf("alpha", "beta", "gamma")
        val out = ByteArrayOutputStream()
        out.forData().writeCollection(original) { d, v -> d.writeUTF(v) }

        val back = ByteArrayInputStream(out.toByteArray()).toData()
            .readCollectionTo(mutableSetOf<String>()) { it.readUTF() }

        assertEquals(original, back)
    }

    @Test
    fun `readList 恰好消费 size 个元素，尾随数据仍可读`() {
        val out = ByteArrayOutputStream()
        val dout = out.forData()
        dout.writeList(listOf(7, 8)) { d, v -> d.writeInt(v) }
        dout.writeInt(999) // 尾随标记

        val din = ByteArrayInputStream(out.toByteArray()).toData()
        val list = din.readList { it.readInt() }
        val trailer = din.readInt()

        assertEquals(listOf(7, 8), list)
        assertEquals(999, trailer, "多读或少读元素都会让这个尾随标记对不上")
    }

    @Test
    fun `gzip gunzip 往返还原原始数据`() {
        val payload = "cable network state ".repeat(50).toByteArray()
        val out = ByteArrayOutputStream()
        out.gzip().use { it.write(payload) }
        val compressed = out.toByteArray()

        val restored = ByteArrayInputStream(compressed).gunzip().use { it.readBytes() }

        assertContentEquals(payload, restored)
    }

    @Test
    fun `gzip 对重复数据确实产生压缩`() {
        val payload = "cable network state ".repeat(50).toByteArray()
        val out = ByteArrayOutputStream()
        out.gzip().use { it.write(payload) }

        assertTrue(out.toByteArray().size < payload.size)
    }
}
