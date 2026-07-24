package mil.usn.asm.vector

import io.netty.buffer.ByteBuf
import java.io.DataInput
import java.io.DataOutput

/*
 * Network / stream (de)serialization helpers for the vector types.
 *
 * Rewritten from the original mod's `vector/UtilKt.kt`. The original provided
 * both java.io.DataInput/DataOutput variants (used for e.g. NBT-adjacent or
 * generic stream I/O) and Netty ByteBuf variants (used directly by Forge's
 * network packet handling, which is built on Netty). Both are kept here since
 * different parts of the codebase (network module) rely on either depending
 * on context.
 */

// ---------- java.io.DataInput / DataOutput ----------

fun DataOutput.writeVec3D(v: Vec3D) {
    writeDouble(v.x)
    writeDouble(v.y)
    writeDouble(v.z)
}

fun DataInput.readVec3D(): Vec3D =
    Vec3D(readDouble(), readDouble(), readDouble())

fun DataOutput.writeVec3I(v: Vec3I) {
    writeInt(v.x)
    writeInt(v.y)
    writeInt(v.z)
}

fun DataInput.readVec3I(): Vec3I =
    Vec3I(readInt(), readInt(), readInt())

// ---------- io.netty.buffer.ByteBuf (Forge network packets) ----------

fun ByteBuf.writeVec3D(v: Vec3D): ByteBuf {
    writeDouble(v.x)
    writeDouble(v.y)
    writeDouble(v.z)
    return this
}

fun ByteBuf.readVec3D(): Vec3D =
    Vec3D(readDouble(), readDouble(), readDouble())

fun ByteBuf.writeVec3I(v: Vec3I): ByteBuf {
    writeInt(v.x)
    writeInt(v.y)
    writeInt(v.z)
    return this
}

fun ByteBuf.readVec3I(): Vec3I =
    Vec3I(readInt(), readInt(), readInt())

// ---------- misc collection / geometry helpers ----------

/**
 * Centroid of a list of positions.
 *
 * Uses incremental averaging (accumulate `pos / size` per element) rather than
 * `sum() / size`, matching the original implementation's approach — this avoids
 * a large intermediate sum when averaging many/far-apart points (relevant for
 * e.g. formation/complex radar-track centroid computation, where positions can
 * be tens of thousands of blocks apart).
 */
fun List<Vec3D>.average(): Vec3D {
    if (isEmpty()) return Vec3D(0.0, 0.0, 0.0)
    val size = size.toDouble()
    var totalX = 0.0
    var totalY = 0.0
    var totalZ = 0.0
    for (pos in this) {
        totalX += pos.x / size
        totalY += pos.y / size
        totalZ += pos.z / size
    }
    return Vec3D(totalX, totalY, totalZ)
}

// ---------- six-neighbor helpers (block-adjacency, used by cable/machineO lookups) ----------

fun Vec3I.up(): Vec3I = Vec3I(x, y + 1, z)
fun Vec3I.down(): Vec3I = Vec3I(x, y - 1, z)
fun Vec3I.north(): Vec3I = Vec3I(x, y, z - 1)
fun Vec3I.south(): Vec3I = Vec3I(x, y, z + 1)
fun Vec3I.east(): Vec3I = Vec3I(x + 1, y, z)
fun Vec3I.west(): Vec3I = Vec3I(x - 1, y, z)

// ---------- Vec3D <-> Vec3I conversions ----------

fun Vec3D.toVec3I(): Vec3I = Vec3I(x.toInt(), y.toInt(), z.toInt())

fun Vec3D.floor(): Vec3D = Vec3D(Math.floor(x), Math.floor(y), Math.floor(z))

fun Vec3D.ceil(): Vec3D = Vec3D(Math.ceil(x), Math.ceil(y), Math.ceil(z))

fun Vec3I.toVec3D(): Vec3D = Vec3D(x.toDouble(), y.toDouble(), z.toDouble())

// ---------- Minecraft block-facing rotation ----------

/**
 * Rotates [vec] (assumed authored facing "south", Minecraft's canonical
 * reference direction) around the Y axis to match the given block-facing
 * [rotations] (in units of 90 degrees: 0=south, 1=west, 2=north, 3=east —
 * matching Minecraft's `EnumFacing` horizontal rotation order), pivoting
 * around [blockCenter].
 *
 * Rewritten from the original mod's `vector/UtilKt.kt` (used to reposition
 * hitboxes/model offsets for blocks placed facing different directions, e.g.
 * a SPY-1D array face's [mil.usn.asm.vector] offset, or a HitBox-to-core
 * click coordinate transform).
 */
fun rotateFromSouthAroundBlockCenter(vec: Vec3D, blockCenter: Vec3D, rotations: Int): Vec3D {
    val normalizedRotations = ((rotations % 4) + 4) % 4
    val angle = normalizedRotations * (Math.PI / 2)
    val relative = vec.minus(blockCenter)
    val cos = Math.cos(angle)
    val sin = Math.sin(angle)
    val rotated = Vec3D(
        relative.x * cos - relative.z * sin,
        relative.y,
        relative.x * sin + relative.z * cos,
    )
    return rotated.plus(blockCenter)
}