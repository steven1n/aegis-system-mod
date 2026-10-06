package mil.usn.asm.network

import io.netty.buffer.Unpooled
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.network.tileSync.MSetSeat
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class UYQ21SeatPacketTest {
    @Test fun `68 keeps exact normal header and ordered two integers`() {
        val world = UYQTestWorld()
        val console = TileUYQ21()
        world.install(-17, 64, 31, console)
        val bytes = Unpooled.buffer()
        MSetSeat(console, 314).toBytes(bytes)
        assertEquals(21, bytes.readableBytes())
        assertEquals(-17, bytes.readInt())
        assertEquals(64, bytes.readInt())
        assertEquals(31, bytes.readInt())
        assertFalse(bytes.readBoolean())
        assertEquals(-1, bytes.readInt())
        assertEquals(314, bytes.readInt())
        assertEquals(0, bytes.readableBytes())
    }

    @Test fun `68 accepts original ACTS sized framing but rejects short and trailing data`() {
        val acts = Unpooled.buffer()
        acts.writeInt(1).writeInt(2).writeInt(3).writeBoolean(true)
        acts.writeInt(4).writeInt(5).writeInt(6).writeInt(-1).writeInt(7)
        assertEquals(33, acts.readableBytes())
        val decoded = MSetSeat()
        decoded.fromBytes(acts)
        assertNotNull(decoded.actsPos)
        assertEquals(-1, decoded.seatId)
        assertEquals(7, decoded.seatEntityID)
        assertFalse(decoded.isNormalAssociation)

        val wrongIndex = Unpooled.buffer()
        wrongIndex.writeInt(1).writeInt(2).writeInt(3).writeBoolean(false).writeInt(0).writeInt(7)
        assertFalse(MSetSeat().also { it.fromBytes(wrongIndex) }.isNormalAssociation)
        val wrongEntity = Unpooled.buffer()
        wrongEntity.writeInt(1).writeInt(2).writeInt(3).writeBoolean(false).writeInt(-1).writeInt(0)
        assertFalse(MSetSeat().also { it.fromBytes(wrongEntity) }.isNormalAssociation)

        val short = Unpooled.buffer()
        short.writeInt(1).writeInt(2).writeInt(3).writeBoolean(false).writeInt(-1)
        assertThrows(RuntimeException::class.java) { MSetSeat().fromBytes(short) }
        val trailing = Unpooled.buffer()
        trailing.writeInt(1).writeInt(2).writeInt(3).writeBoolean(false).writeInt(-1).writeInt(7).writeByte(0)
        assertThrows(IllegalArgumentException::class.java) { MSetSeat().fromBytes(trailing) }
    }
}
