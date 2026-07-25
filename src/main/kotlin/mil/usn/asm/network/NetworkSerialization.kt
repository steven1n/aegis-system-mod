package mil.usn.asm.network

import cpw.mods.fml.common.network.ByteBufUtils
import io.netty.buffer.ByteBuf
import java.io.DataInput
import java.io.DataInputStream
import java.io.DataOutput
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/*
 * Network (de)serialization utility library.
 *
 * Rewritten from `network/KotlinUtilKt.kt`. The original mod wrapped Forge/Netty
 * with its own small helper set — GZIP stream wrappers, stream-to-DataStream
 * adapters, generic list/collection read/write, and UTF-8 string helpers — so
 * the many per-packet `toBytes`/`fromBytes` methods stay terse. Kept as
 * standalone extension functions so every message class can reuse them.
 *
 * NOTE: Vec3D/Vec3I (de)serialization for both DataInput/DataOutput and ByteBuf
 * already lives in `vector/VectorSerialization.kt`; not duplicated here.
 */

// ---------- GZIP stream wrappers ----------

/**
 * Matches the original's default 512-byte buffer. `syncFlush=false` because the
 * whole payload is written then closed in one shot (per-packet compression),
 * not streamed incrementally.
 */
fun OutputStream.gzip(size: Int = 512, syncFlush: Boolean = false): GZIPOutputStream =
    GZIPOutputStream(this, size, syncFlush)

fun InputStream.gunzip(size: Int = 512): GZIPInputStream =
    GZIPInputStream(this, size)

// ---------- stream <-> DataStream adapters ----------

fun OutputStream.forData(): DataOutputStream = DataOutputStream(this)

fun InputStream.toData(): DataInputStream = DataInputStream(this)

// ---------- generic list / collection read/write ----------
//
// The original's decompiled `readList`/`readCollectionTo` show a `for (i in
// size..0)` loop — that's the known Vineflower resugar artifact (an ascending
// `for (i = 0; i < size; i++)` mis-rendered as a reversed empty range; verified
// against Mat3x3D.pow / getXSpeedAverage). The correct behavior is "read `size`
// elements", written here with `repeat`.

inline fun <T> DataInput.readList(block: (DataInput) -> T): List<T> {
    val size = readInt()
    val list = ArrayList<T>(size)
    repeat(size) { list.add(block(this)) }
    return list
}

inline fun <T> DataOutput.writeList(list: List<T>, block: (DataOutput, T) -> Unit) {
    writeInt(list.size)
    for (element in list) block(this, element)
}

inline fun <T, C : MutableCollection<T>> DataInput.readCollectionTo(
    collection: C,
    block: (DataInput) -> T,
): C {
    val size = readInt()
    repeat(size) { collection.add(block(this)) }
    return collection
}

inline fun <T> DataOutput.writeCollection(collection: Collection<T>, block: (DataOutput, T) -> Unit) {
    writeInt(collection.size)
    for (element in collection) block(this, element)
}

// ---------- ByteBuf helpers ----------

fun ByteBuf.readUTF8String(): String = ByteBufUtils.readUTF8String(this)

fun ByteBuf.writeUTF8String(string: String) {
    ByteBufUtils.writeUTF8String(this, string)
}

/** Wraps this buffer as an [OutputStream] so stream writers can target it directly. */
fun ByteBuf.outputStream(): OutputStream = ByteBufOutputStream(this)
