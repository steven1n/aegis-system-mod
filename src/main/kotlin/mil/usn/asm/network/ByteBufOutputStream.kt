package mil.usn.asm.network

import io.netty.buffer.ByteBuf
import java.io.OutputStream

/**
 * Adapts a Netty [ByteBuf] to a [java.io.OutputStream] so stream-oriented
 * writers (e.g. [java.io.DataOutputStream], [java.util.zip.GZIPOutputStream])
 * can write straight into a packet buffer.
 *
 * Rewritten from `network/ByteBufOutputStream.kt`. Package-internal like the
 * original — callers reach it through the [ByteBuf.outputStream] extension in
 * [NetworkSerialization].
 */
internal class ByteBufOutputStream(private val buf: ByteBuf) : OutputStream() {

    override fun write(b: Int) {
        buf.writeByte(b)
    }

    override fun write(b: ByteArray, off: Int, len: Int) {
        buf.writeBytes(b, off, len)
    }
}
