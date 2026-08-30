package mil.usn.asm.roateModelBase

import net.minecraft.nbt.NBTTagCompound

abstract class RotateModelTile : RotateModelTileBase() {
    private var previousAngle: Float = 0f
    private var currentAngle: Float = 0f

    /** Current logical angle, kept normalized for persistence and render interpolation. */
    var angle: Float
        get() = currentAngle
        internal set(value) {
            currentAngle = normalizeAngle(value)
            // A placement/NBT/network correction is a discontinuity, not an animation.
            previousAngle = currentAngle
        }

    /** Interpolated angle for a frame rendered between the last two world ticks. */
    fun renderAngle(partialTicks: Float): Float = interpolateAngle(previousAngle, currentAngle, partialTicks)

    override fun onUpdate() {
        super.onUpdate()
        previousAngle = currentAngle
        if (this.rotateONOFF) {
            currentAngle = normalizeAngle(currentAngle - angleSPD)
        }
    }

    override fun readFromNBT(compound: NBTTagCompound) {
        super.readFromNBT(compound)
        this.angle = compound.getFloat("angle")
        this.angleSPD = compound.getFloat("angleSPD")
        this.rotateONOFF = compound.getBoolean("rotateONOFF")
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        compound.setFloat("angle", this.angle)
        compound.setFloat("angleSPD", this.angleSPD)
        compound.setBoolean("rotateONOFF", this.rotateONOFF)
    }
}

/** Normalizes arbitrary angles into Minecraft/OpenGL's conventional [0, 360) range. */
internal fun normalizeAngle(angle: Float): Float {
    val normalized = angle % 360f
    return if (normalized < 0f) normalized + 360f else normalized
}

/**
 * Interpolates through the shortest arc so a 359° -> 0° rotation does not visibly spin backwards.
 * The function is kept free of client classes so its wrap-around behavior is unit-testable.
 */
internal fun interpolateAngle(previous: Float, current: Float, partialTicks: Float): Float {
    val clampedTicks = partialTicks.coerceIn(0f, 1f)
    val delta = normalizeAngle(current - previous + 180f) - 180f
    return normalizeAngle(previous + delta * clampedTicks)
}
