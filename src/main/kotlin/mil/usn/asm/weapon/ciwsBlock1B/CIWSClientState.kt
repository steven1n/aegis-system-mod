package mil.usn.asm.weapon.ciwsBlock1B

import net.minecraft.nbt.NBTTagCompound
import net.minecraft.world.World

/** Qualified client receipt only; the constructor's default false is Unknown. */
internal class CIWSClientState {
    data class Observation(val value: Boolean, val appliedClientTick: Long)
    private var observation: Observation? = null
    val powerObservation get() = observation

    fun clearObservation() { observation = null }

    fun observed(tile: TileCIWSBlock1B, world: World): Boolean? {
        if (!installed(tile, world)) { clearObservation(); return null }
        val receipt = observation ?: return null
        if (world.totalWorldTime < receipt.appliedClientTick) { clearObservation(); return null }
        return receipt.value
    }

    fun record(tile: TileCIWSBlock1B, value: Boolean, tick: Long) {
        val world = tile.worldObj ?: return
        if (!world.isRemote || tile.isInvalid || !installed(tile, world)) return
        observation = Observation(value, tick)
    }

    companion object {
        fun installed(tile: TileCIWSBlock1B, world: World): Boolean =
            tile.worldObj === world && !tile.isInvalid &&
                world.blockExists(tile.xCoord, tile.yCoord, tile.zCoord) &&
                world.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) === tile

        fun validSnapshot(tag: NBTTagCompound): Boolean =
            tag.hasKey("tangYaw", 6) && tag.hasKey("tangPitch", 6) &&
                tag.hasKey("angleSPD", 5) && tag.hasKey("rotateONOFF", 1) &&
                tag.hasKey("power", 1) && tag.hasKey("StackSize", 3) &&
                tag.getDouble("tangYaw").isFinite() && tag.getDouble("tangPitch").isFinite() &&
                tag.getFloat("angleSPD").isFinite() && tag.getFloat("angleSPD") >= 0f &&
                tag.getInteger("StackSize") in 0..1550
    }
}
