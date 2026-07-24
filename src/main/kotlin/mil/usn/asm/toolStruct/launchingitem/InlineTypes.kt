package mil.usn.asm.toolStruct.launchingitem

import io.netty.buffer.ByteBuf
import java.io.DataInput
import java.io.DataOutput

/**
 * A type-safe wrapper around a raw `Int` missile ID, so a `MissileId` can't
 * be accidentally passed where a `GunLIId` (or a plain unrelated `Int`) is
 * expected.
 *
 * Rewritten from `toolStruct/InlineTypesKt.kt`'s `MissileId` value class —
 * confirmed to be a genuine Kotlin `value class` in the original (via
 * `unbox-impl()` name-mangling seen in the decompiled `.class` files), which
 * compiles down to a plain `Int` at runtime with zero wrapper-object
 * overhead while still catching ID-type mixups at compile time.
 */
@JvmInline
value class MissileId(val value: Int)

/** Same idea as [MissileId], for gun launching-item IDs. */
@JvmInline
value class GunLIId(val value: Int)

fun DataOutput.writeMissileId(id: MissileId) = writeInt(id.value)
fun DataInput.readMissileId(): MissileId = MissileId(readInt())
fun ByteBuf.writeMissileId(id: MissileId): ByteBuf = writeInt(id.value)
fun ByteBuf.readMissileId(): MissileId = MissileId(readInt())

fun DataOutput.writeGunLIId(id: GunLIId) = writeInt(id.value)
fun DataInput.readGunLIId(): GunLIId = GunLIId(readInt())
fun ByteBuf.writeGunLIId(id: GunLIId): ByteBuf = writeInt(id.value)
fun ByteBuf.readGunLIId(): GunLIId = GunLIId(readInt())