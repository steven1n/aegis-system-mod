package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World

/**
 * Looks up the TileEntity at a world position.
 *
 * TODO: this is a placeholder wired to whatever this project's actual MCP
 * mapping calls the 1.7.10 "get tile entity at x,y,z" method (it was
 * `func_147438_o` in the original obfuscated mod, deobfuscated name depends
 * on the mapping in use here). Replace the body with the real call once
 * confirmed; every other file in `cable` only depends on this function's
 * *signature*, not its implementation, so fixing it here is a one-line change.
 */
fun World.getTileEntityAt(pos: Vec3I): TileEntity? =
    this.getTileEntity(pos.x, pos.y, pos.z)

/** Convenience: is a tile entity still valid (not removed / not invalidated)? */
val TileEntity.isRemovedFromWorld: Boolean
    get() = this.isInvalid