package mil.usn.asm.network

import io.netty.buffer.Unpooled
import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.network.link11.RequestLink11Setting
import mil.usn.asm.network.link11.SetLink11SettingMessage
import mil.usn.asm.network.link11.ShowToastLink11ChannelNothing
import mil.usn.asm.network.link11.ShowToastLink11ChannelTooFar
import mil.usn.asm.network.radar.RadarDataNewMessage
import mil.usn.asm.network.radar.RadarDataUpdateMessage
import mil.usn.asm.network.ActsWorldResolver
import mil.usn.asm.vector.Vec3I
import net.minecraft.world.World
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class Link11PacketTest {
    @Test fun `original 80 wire numbers differ exactly from current NBT ordinals`() {
        val cd = TileUYK43_CD().apply { xCoord = 7; yCoord = 64; zCoord = -3 }
        val expected = listOf(Link11Mode.Open to 0, Link11Mode.Join to 1, Link11Mode.Single to 2)
        expected.forEach { (mode, wire) ->
            val number = if (mode == Link11Mode.Single) 0 else 123456
            val buf = Unpooled.buffer()
            SetLink11SettingMessage(cd, mode, number).toBytes(buf)
            assertEquals(21, buf.writerIndex())
            assertEquals(7, buf.getInt(0))
            assertEquals(64, buf.getInt(4))
            assertEquals(-3, buf.getInt(8))
            assertFalse(buf.getBoolean(12))
            assertEquals(wire, buf.getInt(13))
            assertEquals(number, buf.getInt(17))
            val decoded = SetLink11SettingMessage()
            decoded.fromBytes(buf)
            assertEquals(mode, decoded.mode)
            assertEquals(number, decoded.number)
        }
        assertEquals(listOf(0, 1, 2), Link11Mode.values().map { it.ordinal })
        assertEquals(Link11Mode.Single, Link11Mode.values()[0])
    }

    @Test fun `80 rejects invalid modes pairs truncated and trailing while 83 and notices stay empty`() {
        fun bytes(mode: Int, number: Int, extra: Boolean = false) = Unpooled.buffer().apply {
            writeInt(0); writeInt(64); writeInt(0); writeBoolean(false)
            writeInt(mode); writeInt(number)
            if (extra) writeByte(1)
        }
        listOf(bytes(3, 1), bytes(-1, 1), bytes(0, 0), bytes(1, -1),
            bytes(1, 1_000_000), bytes(2, 1), bytes(0, 3, true)).forEach { invalid ->
            assertThrows(Exception::class.java) { SetLink11SettingMessage().fromBytes(invalid) }
        }
        assertThrows(Exception::class.java) {
            SetLink11SettingMessage().fromBytes(Unpooled.buffer().apply { writeInt(0) })
        }
        val request = Unpooled.buffer()
        RequestLink11Setting(TileUYK43_CD()).toBytes(request)
        assertEquals(13, request.writerIndex())
        assertThrows(Exception::class.java) {
            RequestLink11Setting().fromBytes(Unpooled.buffer().apply {
                writeInt(0); writeInt(0); writeInt(0); writeBoolean(false); writeByte(1)
            })
        }
        assertEquals(0, Unpooled.buffer().also(ShowToastLink11ChannelNothing()::toBytes).writerIndex())
        assertEquals(0, Unpooled.buffer().also(ShowToastLink11ChannelTooFar()::toBytes).writerIndex())
        ShowToastLink11ChannelNothing().fromBytes(Unpooled.buffer(0))
        ShowToastLink11ChannelTooFar().fromBytes(Unpooled.buffer(0))
        assertThrows(Exception::class.java) {
            ShowToastLink11ChannelNothing().fromBytes(Unpooled.buffer().writeByte(1))
        }
        assertThrows(Exception::class.java) {
            ShowToastLink11ChannelTooFar().fromBytes(Unpooled.buffer().writeByte(1))
        }
    }

    @Test fun `81 and 82 notices apply only to the captured current client world`() {
        val receipt = UYQTestWorld(remote = true)
        val other = UYQTestWorld(remote = true)
        val shown = mutableListOf<String>()
        assertFalse(ShowToastLink11ChannelNothing.deliverForReceiptWorld(receipt, { other }) { shown += "81" })
        assertFalse(ShowToastLink11ChannelTooFar.deliverForReceiptWorld(receipt, { null }) { shown += "82" })
        assertFalse(ShowToastLink11ChannelNothing.deliverForReceiptWorld(UYQTestWorld(), { receipt }) { shown += "bad" })
        assertTrue(ShowToastLink11ChannelNothing.deliverForReceiptWorld(receipt, { receipt }) { shown += "81" })
        assertTrue(ShowToastLink11ChannelTooFar.deliverForReceiptWorld(receipt, { receipt }) { shown += "82" })
        assertEquals(listOf("81", "82"), shown)
    }

    @Test fun `dedicated 80 and 83 policies retain old 69 and 71 limits`() {
        val mutation = ServerPacketPolicies.byDiscriminator(PacketId.SET_LINK11_SETTING)
        val read = ServerPacketPolicies.byDiscriminator(PacketId.REQUEST_LINK11_SETTING)
        assertEquals(ServerPacketAccess.TILE_MUTATION, mutation?.access)
        assertEquals(ServerTileAction.LINK11_CHANGE, mutation?.requiredAction)
        assertEquals(33, mutation?.maximumPayloadBytes)
        assertEquals(ServerPacketAccess.TILE_READ, read?.access)
        assertNull(read?.requiredAction)
        assertEquals(25, read?.maximumPayloadBytes)
        assertEquals(26, ServerPacketPolicies.byDiscriminator(PacketId.POWER)?.maximumPayloadBytes)
        assertEquals(25, ServerPacketPolicies.byDiscriminator(PacketId.R_POWER)?.maximumPayloadBytes)
    }

    @Test fun `ACTS 80 and 83 framing remains exact 33 and 25 byte payloads`() {
        val host = UYQTestWorld()
        val oldResolver = ActsWorldResolver.installed
        try {
            ActsWorldResolver.installed = object : ActsWorldResolver {
                override fun isActsWorld(world: World) = world === host
                override fun resolveActiveActsWorld(hostWorld: World, actsPos: Vec3I): World? = null
            }
            val cd = TileUYK43_CD().apply { xCoord = 3; yCoord = 64; zCoord = 5 }
            cd.setWorldObj(host)
            val mutation = Unpooled.buffer()
            SetLink11SettingMessage(cd, Link11Mode.Open, 123).toBytes(mutation)
            assertEquals(33, mutation.writerIndex())
            assertEquals(3, mutation.getInt(13))
            assertEquals(64, mutation.getInt(17))
            assertEquals(5, mutation.getInt(21))
            val decoded = SetLink11SettingMessage().also { it.fromBytes(mutation) }
            assertEquals(Link11Mode.Open, decoded.mode)
            assertEquals(123, decoded.number)

            val read = Unpooled.buffer()
            RequestLink11Setting(cd).toBytes(read)
            assertEquals(25, read.writerIndex())
            assertEquals(3, read.getInt(13))
        } finally {
            ActsWorldResolver.installed = oldResolver
        }
    }

    @Test fun `queued 80 applies to exact loaded current CD and rejects world or replacement`() {
        val world = UYQTestWorld(remote = true)
        val otherWorld = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD().apply { markLink11Dirty = {} }
        world.installLogical(7, 64, -3, cd)
        assertTrue(SetLink11SettingMessage.applyClientReceipt(world, { world }, true,
            { SetLink11SettingMessage.resolveLoaded(world, Vec3I(7, 64, -3)) }, Link11Mode.Open, 777, { 41L }))
        assertEquals(Link11Mode.Open, cd.link11mode)
        assertEquals(777, cd.link11ChannelNum)
        assertEquals(41L, cd.lastLink11Observation?.appliedClientTick)

        assertFalse(SetLink11SettingMessage.applyClientReceipt(world, { otherWorld }, true,
            { cd }, Link11Mode.Single, 0, { 42L }))
        assertFalse(SetLink11SettingMessage.applyClientReceipt(world, { world }, false,
            { cd }, Link11Mode.Single, 0, { 42L }), "ACTS receipt never applies")
        val replacement = TileUYK43_CD().apply { markLink11Dirty = {} }
        world.installLogical(7, 64, -3, replacement)
        assertFalse(SetLink11SettingMessage.applyClientReceipt(world, { world }, true,
            { cd }, Link11Mode.Single, 0, { 42L }), "queued packet cannot apply to replaced identity")
        assertEquals(Link11Mode.Single, replacement.link11mode)
    }

    @Test fun `queued legacy 50 and 51 radar data reject old World after client switch`() {
        val receiptWorld = UYQTestWorld(remote = true)
        val currentWorld = UYQTestWorld(remote = true)
        var applications = 0
        assertFalse(RadarDataNewMessage.applyQueuedForWorld(receiptWorld, { currentWorld }) { applications++ })
        assertFalse(RadarDataUpdateMessage.applyQueuedForWorld(receiptWorld, { null }) { applications++ })
        assertEquals(0, applications)
        assertTrue(RadarDataNewMessage.applyQueuedForWorld(receiptWorld, { receiptWorld }) { applications++ })
        assertTrue(RadarDataUpdateMessage.applyQueuedForWorld(receiptWorld, { receiptWorld }) { applications++ })
        assertEquals(2, applications)
    }
}
