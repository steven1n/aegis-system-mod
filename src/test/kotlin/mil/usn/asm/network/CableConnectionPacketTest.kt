package mil.usn.asm.network

import io.netty.buffer.Unpooled
import mil.usn.asm.cable.serializer.CableConnectionSyncServer
import mil.usn.asm.cable.serializer.CableStateCodec
import mil.usn.asm.cable.serializer.CableWireFormat
import mil.usn.asm.network.tileSync.CableConnectionDataPacketMessage
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CableConnectionPacketTest {
    @Test
    fun `packet 96 wire layout is int id followed by remaining bytes`() {
        val original = CableConnectionDataPacketMessage(123, byteArrayOf(4, 5, 6, 7))
        val buffer = Unpooled.buffer()
        original.toBytes(buffer)
        val restored = CableConnectionDataPacketMessage()

        restored.fromBytes(buffer)

        assertEquals(123, restored.packetId)
        assertContentEquals(byteArrayOf(4, 5, 6, 7), restored.data)
    }

    @Test
    fun `server marks final packet with bitwise inverted id`() {
        val packets = CableConnectionSyncServer.createPackets(emptyList())

        assertTrue(packets.isNotEmpty())
        assertTrue(packets.last().packetId < 0)
        assertEquals(-2, CableStateCodec.encode(emptyList()).single().toInt())
        assertContentEquals(
            CableStateCodec.encode(emptyList()),
            CableWireFormat.decode(packets.map(CableConnectionDataPacketMessage::data)),
        )
    }
}
