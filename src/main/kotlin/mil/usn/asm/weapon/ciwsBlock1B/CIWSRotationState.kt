package mil.usn.asm.weapon.ciwsBlock1B

import net.minecraft.nbt.NBTTagCompound
import kotlin.math.abs

/** Device-local RotateModelTile2 path.  The raw NBT load preserves the original yaw quirk. */
internal class CIWSRotationState {
    var angYaw = 0.0
        private set
    var angPitch = 0.0
        private set
    var tangYaw = 0.0
        private set
    var tangPitch = 0.0
        private set
    private var reachedYaw = false
    private var reachedPitch = false

    fun initialize(metadata: Int) {
        tangYaw = metadataYaw(metadata)
        angYaw = tangYaw
    }

    fun setTYP(yaw: Double, pitch: Double): Boolean {
        if (!yaw.isFinite() || !pitch.isFinite()) return false
        tangYaw = yaw
        tangPitch = pitch
        reachedPitch = abs(tangPitch - angPitch) < 0.001
        reachedYaw = abs(tangYaw - angYaw) < 0.001
        if (reachedPitch) angPitch = tangPitch
        if (reachedYaw) angYaw = tangYaw
        return reachedYaw && reachedPitch
    }

    fun applyClientAngles(pitch: Double, yaw: Double) {
        if (pitch.isFinite() && yaw.isFinite()) {
            tangPitch = pitch
            tangYaw = yaw
        }
    }

    /** Original non-pass-180 branch, including the pitch/yaw AND sync condition. */
    fun tick(metadata: Int, speed: Float, rotate: Boolean): Boolean {
        if (!rotate || !speed.isFinite() || speed < 0 || !tangYaw.isFinite() || !tangPitch.isFinite() ||
            !angYaw.isFinite() || !angPitch.isFinite()) return false
        val base = metadataYaw(metadata)
        if (!base.isFinite()) return false
        var relativeYaw = wrap(angYaw - base)
        val yawDelta = wrap(tangYaw - base) - relativeYaw
        val pitchDelta = tangPitch - angPitch
        val step = speed.toDouble()
        if (yawDelta < 0) {
            val amount = maxOf(yawDelta, -step)
            relativeYaw = wrapRange(relativeYaw, amount, -150.0, 150.0)
            reachedYaw = amount == yawDelta
        } else if (yawDelta > 0) {
            val amount = minOf(yawDelta, step)
            relativeYaw = wrapRange(relativeYaw, amount, -150.0, 150.0)
            reachedYaw = amount == yawDelta
        }
        if (pitchDelta < 0) {
            val amount = maxOf(pitchDelta, -step)
            angPitch = wrapRange(angPitch, amount, -25.0, 85.0)
            reachedPitch = amount == pitchDelta
        } else if (pitchDelta > 0) {
            val amount = minOf(pitchDelta, step)
            angPitch = wrapRange(angPitch, amount, -25.0, 85.0)
            reachedPitch = amount == pitchDelta
        }
        angYaw = wrap(relativeYaw + base)
        angPitch = wrap(angPitch)
        return pitchDelta != 0.0 && yawDelta != 0.0
    }

    fun readFromNBT(tag: NBTTagCompound) {
        tangYaw = tag.getDouble("tangYaw")
        angPitch = tangYaw
        tangPitch = tag.getDouble("tangPitch")
        angPitch = tangPitch // Original bytecode assigns pitch twice; yaw retains its previous value.
    }

    fun writeToNBT(tag: NBTTagCompound) {
        tag.setDouble("tangYaw", tangYaw)
        tag.setDouble("tangPitch", tangPitch)
    }

    fun valid(): Boolean = angYaw.isFinite() && angPitch.isFinite() && tangYaw.isFinite() && tangPitch.isFinite()

    companion object {
        // Tool.getAngFromMeta_Math switches on Kotlin remainder; positive 4..15 normalize.
        fun metadataYaw(metadata: Int): Double = when (metadata % 4) {
            0 -> 90.0
            1 -> 180.0
            2 -> -90.0
            3 -> 0.0
            else -> Double.NaN // Negative remainder is unsupported by the original four-state switch.
        }

        private fun wrapRange(from: Double, step: Double, min: Double, max: Double): Double {
            val next = from + step
            return if (wrap(next) in min..max) next else if (step > 0) max else min
        }

        private fun wrap(angle: Double): Double {
            var value = angle % 360.0
            if (value > 180.0) value -= 360.0
            if (value < -180.0) value += 360.0
            return value
        }
    }
}
