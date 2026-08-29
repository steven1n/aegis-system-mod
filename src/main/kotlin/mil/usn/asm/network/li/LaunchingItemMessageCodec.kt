package mil.usn.asm.network.li

import io.netty.buffer.ByteBuf
import mil.usn.asm.network.checkedNetworkCount
import mil.usn.asm.network.readBoundedGzip
import mil.usn.asm.network.requireFullyConsumed
import mil.usn.asm.toolStruct.launchingitem.MissileLaunchingItem
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.util.zip.GZIPOutputStream

internal object LaunchingItemMessageCodec {
    /** Matches the authoritative CD container limit and bounds gzip expansion. */
    const val MAX_ITEMS = 32
    const val MAX_COMPRESSED_BYTES = 256 * 1024
    const val MAX_EXPANDED_BYTES = 2 * 1024 * 1024

    fun write(buf: ByteBuf, items: Collection<MissileLaunchingItem>, trailing: (DataOutputStream) -> Unit = {}) {
        require(items.size <= MAX_ITEMS) { "too many launching items: ${items.size}" }
        val expanded = ByteArrayOutputStream()
        DataOutputStream(expanded).use { output ->
            output.writeInt(items.size)
            items.forEach { it.writeData(output) }
            trailing(output)
        }
        require(expanded.size() <= MAX_EXPANDED_BYTES) {
            "expanded launching-item payload exceeds $MAX_EXPANDED_BYTES bytes"
        }
        val compressed = ByteArrayOutputStream()
        GZIPOutputStream(compressed).use { gzip -> gzip.write(expanded.toByteArray()) }
        require(compressed.size() <= MAX_COMPRESSED_BYTES) {
            "compressed launching-item payload exceeds $MAX_COMPRESSED_BYTES bytes"
        }
        buf.writeBytes(compressed.toByteArray())
    }

    fun read(buf: ByteBuf, trailing: (DataInputStream) -> Unit = {}): List<MissileLaunchingItem> {
        buf.readBoundedGzip(MAX_COMPRESSED_BYTES, MAX_EXPANDED_BYTES).use { input ->
            val size = checkedNetworkCount(input.readInt(), MAX_ITEMS, "launching item")
            val items = MutableList(size) { MissileLaunchingItem.readData(input) }
            trailing(input)
            input.requireFullyConsumed()
            return items
        }
    }
}
