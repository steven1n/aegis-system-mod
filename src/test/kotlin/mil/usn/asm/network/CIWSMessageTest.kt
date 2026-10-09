package mil.usn.asm.network

import io.netty.buffer.Unpooled
import mil.usn.asm.network.other.PositionSoundMessage
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSMessageTest {
    @Test fun `packet three round trips exact legacy event and bounded one-member gzip`() {
        val original = PositionSoundMessage("aegissystemmod:ciws_start", 7, 64, -9)
        val bytes = Unpooled.buffer().also(original::toBytes)
        val payload = ByteArray(bytes.readableBytes()).also(bytes::readBytes)
        val decoded = PositionSoundMessage().apply { fromBytes(Unpooled.wrappedBuffer(payload)) }
        assertEquals(original.event, decoded.event)
        assertEquals(7, decoded.x)
        assertEquals(64, decoded.y)
        assertEquals(-9, decoded.z)
        assertEquals("asm:ciws_start", PositionSoundMessage.EVENTS[decoded.event])
        assertThrows(IllegalArgumentException::class.java) {
            PositionSoundMessage().fromBytes(Unpooled.wrappedBuffer(payload + byteArrayOf(1, 2, 3)))
        }
        val empty = Unpooled.buffer().also { PositionSoundMessage("aegissystemmod:ciws_stop", 0, 0, 0).toBytes(it) }
        val second = ByteArray(empty.readableBytes()).also(empty::readBytes)
        assertThrows(IllegalArgumentException::class.java) {
            PositionSoundMessage().fromBytes(Unpooled.wrappedBuffer(payload + second))
        }
        assertThrows(RuntimeException::class.java) {
            PositionSoundMessage().fromBytes(Unpooled.wrappedBuffer(payload.copyOf(payload.size - 3)))
        }
    }
}
