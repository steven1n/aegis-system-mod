package mil.usn.asm.network

import io.netty.buffer.Unpooled
import cpw.mods.fml.relauncher.Side
import mil.usn.asm.network.other.PositionSoundMessage
import mil.usn.asm.machineI.uyq21.UYQTestWorld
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

    @Test fun `queued client playback accepts unloaded source chunk but keeps side world and height guards`() {
        val world = UYQTestWorld(remote = true).apply { chunkLoaded = false }
        assertFalse(world.blockExists(7, 64, -9))
        var played: List<Any>? = null
        val play: (net.minecraft.world.World, Int, Int, Int, String) -> Unit = { w, x, y, z, event ->
            played = listOf(w, x, y, z, event)
        }

        assertTrue(PositionSoundMessage.dispatchQueued(world, { world }, Side.CLIENT,
            "aegissystemmod:ciws_start", 7, 64, -9, play))
        assertEquals(listOf(world, 7, 64, -9, "asm:ciws_start"), played)
        assertFalse(PositionSoundMessage.dispatchQueued(world, { world }, Side.SERVER,
            "aegissystemmod:ciws_start", 7, 64, -9, play))
        assertFalse(PositionSoundMessage.dispatchQueued(world, { UYQTestWorld(remote = true) }, Side.CLIENT,
            "aegissystemmod:ciws_start", 7, 64, -9, play))
        assertFalse(PositionSoundMessage.dispatchQueued(world, { world }, Side.CLIENT,
            "aegissystemmod:ciws_start", 7, -1, -9, play))
        assertFalse(PositionSoundMessage.dispatchQueued(world, { world }, Side.CLIENT,
            "aegissystemmod:ciws_start", 7, 256, -9, play))
        assertEquals(listOf(world, 7, 64, -9, "asm:ciws_start"), played)
    }
}
