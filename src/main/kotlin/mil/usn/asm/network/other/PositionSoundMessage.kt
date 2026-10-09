package mil.usn.asm.network.other

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.util.zip.GZIPOutputStream
import java.util.zip.CRC32
import java.util.zip.Inflater

/** Original packet 3 wire: gzip(Int x, Int y, Int z, modified-UTF event). */
class PositionSoundMessage : IMessage {
    var event: String = ""
        private set
    var x = 0
        private set
    var y = 0
        private set
    var z = 0
        private set

    constructor()
    constructor(event: String, x: Int, y: Int, z: Int) {
        require(event in EVENTS)
        this.event = event
        this.x = x
        this.y = y
        this.z = z
    }

    override fun toBytes(buf: ByteBuf) {
        val raw = ByteArrayOutputStream()
        DataOutputStream(raw).use { out ->
            out.writeInt(x)
            out.writeInt(y)
            out.writeInt(z)
            out.writeUTF(event)
        }
        val compressed = ByteArrayOutputStream()
        GZIPOutputStream(compressed).use { it.write(raw.toByteArray()) }
        val bytes = compressed.toByteArray()
        require(bytes.size <= 1024)
        buf.writeBytes(bytes)
    }

    override fun fromBytes(buf: ByteBuf) {
        val length = buf.readableBytes()
        require(length in 1..1024)
        val compressed = ByteArray(length)
        buf.readBytes(compressed)
        val bytes = inflateOneOriginalMember(compressed)
        require(bytes.size >= 14)
        val utfLength = (bytes[12].toInt() and 255) * 256 + (bytes[13].toInt() and 255)
        require(utfLength <= 64 && bytes.size == 14 + utfLength)
        DataInputStream(ByteArrayInputStream(bytes)).use { input ->
            x = input.readInt()
            y = input.readInt()
            z = input.readInt()
            event = input.readUTF()
            require(input.available() == 0 && event in EVENTS)
        }
    }

    companion object : IMessageHandler<PositionSoundMessage, IMessage> {
        /** GZIPOutputStream's single deflate member, with exact trailer and no suffix/member. */
        internal fun inflateOneOriginalMember(compressed: ByteArray): ByteArray {
            require(compressed.size in 18..1024 && (compressed[0].toInt() and 255) == 0x1f &&
                (compressed[1].toInt() and 255) == 0x8b && (compressed[2].toInt() and 255) == 8 &&
                compressed[3].toInt() == 0) { "unsupported CIWS gzip header" }
            val deflateSize = compressed.size - 18
            val inflater = Inflater(true)
            val expanded = ByteArrayOutputStream()
            try {
                inflater.setInput(compressed, 10, deflateSize)
                val chunk = ByteArray(256)
                while (!inflater.finished()) {
                    val count = inflater.inflate(chunk)
                    if (count == 0) {
                        require(!inflater.needsInput() && !inflater.needsDictionary()) { "truncated CIWS deflate" }
                        throw IllegalArgumentException("invalid CIWS deflate progress")
                    }
                    require(expanded.size() + count <= 256) { "CIWS sound inflated payload exceeds 256 bytes" }
                    expanded.write(chunk, 0, count)
                }
                require(inflater.remaining == 0) { "trailing CIWS deflate bytes" }
            } finally { inflater.end() }
            val bytes = expanded.toByteArray()
            val crc = CRC32().apply { update(bytes) }.value
            fun trailerInt(offset: Int): Long = (0..3).fold(0L) { result, index ->
                result or ((compressed[offset + index].toLong() and 255L) shl (index * 8))
            }
            require(crc == trailerInt(compressed.size - 8) && bytes.size.toLong() == trailerInt(compressed.size - 4)) {
                "CIWS gzip trailer mismatch"
            }
            return bytes
        }

        val EVENTS = mapOf(
            "aegissystemmod:ciws_start" to "asm:ciws_start",
            "aegissystemmod:ciws_launch" to "asm:ciws_launch",
            "aegissystemmod:ciws_stop" to "asm:ciws_stop",
        )

        /** Apply the queued client effect without requiring its source chunk to be loaded. */
        internal fun dispatchQueued(
            receiptWorld: net.minecraft.world.World,
            currentWorld: () -> net.minecraft.world.World?,
            side: Side,
            event: String,
            x: Int,
            y: Int,
            z: Int,
            play: (net.minecraft.world.World, Int, Int, Int, String) -> Unit,
        ): Boolean {
            if (side != Side.CLIENT || !receiptWorld.isRemote ||
                runCatching(currentWorld).getOrNull() !== receiptWorld || y !in 0..255) return false
            val sound = EVENTS[event] ?: return false
            if (runCatching(currentWorld).getOrNull() !== receiptWorld) return false
            play(receiptWorld, x, y, z, sound)
            return true
        }

        override fun onMessage(message: PositionSoundMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            val receiptWorld = runCatching { ctx.currentWorld }.getOrNull() ?: return null
            TickEventManager.onClientTick {
                dispatchQueued(receiptWorld, { runCatching { ctx.currentWorld }.getOrNull() }, ctx.side,
                    message.event, message.x, message.y, message.z, AegisSystemMod.proxy::playCIWSSound)
            }
            return null
        }
    }
}
