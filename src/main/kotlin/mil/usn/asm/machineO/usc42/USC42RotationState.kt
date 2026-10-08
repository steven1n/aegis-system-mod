package mil.usn.asm.machineO.usc42

import net.minecraft.nbt.NBTTagCompound
import kotlin.math.abs

/** USC-local transplant of RotateModelTile2's no-range, pass-180 path. */
internal class USC42RotationState {
    var angYaw = 0.0
        private set
    var angPitch = 0.0
        private set
    var tangYaw = 0.0
        private set
    var tangPitch = 0.0
        private set
    private var fY = false
    private var fP = false

    val isAngOK: Boolean get() = fY && fP

    fun setTYP(yaw: Double, pitch: Double): Boolean {
        tangYaw = yaw
        tangPitch = pitch
        fP = abs(tangPitch - angPitch) < 0.001
        fY = abs(tangYaw - angYaw) < 0.001
        if (fP) angPitch = tangPitch
        if (fY) angYaw = tangYaw
        return isAngOK
    }

    fun setAngPitchYaw(pitch: Double, yaw: Double) {
        tangPitch = pitch
        tangYaw = yaw
    }

    /** The source sends tick sync only when both pre-step deltas are nonzero. */
    fun tick(metadata: Int, angleSPD: Float, rotateONOFF: Boolean): Boolean {
        if (!rotateONOFF) return false
        val fromMetadata = when (metadata % 4) {
            0 -> 90.0
            1 -> 180.0
            2 -> -90.0
            3 -> 0.0
            else -> throw IllegalArgumentException("Tool.getAngFromMeta_Math meta: $metadata isn't Supported!")
        }
        val targetYaw = wrap(tangYaw - fromMetadata)
        var currentYaw = wrap(angYaw - fromMetadata)
        val d0 = targetYaw - currentYaw
        val dPlus = d0 + 360.0
        val dMinus = d0 - 360.0
        val yawDelta = if (abs(d0) < abs(dPlus)) {
            if (abs(d0) < abs(dMinus)) d0 else dMinus
        } else {
            if (abs(dPlus) < abs(dMinus)) dPlus else dMinus
        }
        val pitchDelta = tangPitch - angPitch
        val speed = angleSPD.toDouble()
        if (yawDelta < 0) {
            if (yawDelta < -speed) {
                currentYaw -= speed
                fY = false
            } else {
                currentYaw += yawDelta
                fY = true
            }
        } else if (yawDelta > 0) {
            if (yawDelta > speed) {
                currentYaw += speed
                fY = false
            } else {
                currentYaw += yawDelta
                fY = true
            }
        }
        if (pitchDelta < 0) {
            if (pitchDelta < -speed) {
                angPitch -= speed
                fP = false
            } else {
                angPitch += pitchDelta
                fP = true
            }
        } else if (pitchDelta > 0) {
            if (pitchDelta > speed) {
                angPitch += speed
                fP = false
            } else {
                angPitch += pitchDelta
                fP = true
            }
        }
        angYaw = wrap(currentYaw + fromMetadata)
        angPitch = wrap(angPitch)
        return pitchDelta != 0.0 && yawDelta != 0.0
    }

    fun readFromNBT(compound: NBTTagCompound) {
        tangYaw = compound.getDouble("tangYaw")
        angPitch = tangYaw
        tangPitch = compound.getDouble("tangPitch")
        angPitch = tangPitch // Confirmed original double assignment; angYaw remains unchanged.
    }

    fun writeToNBT(compound: NBTTagCompound) {
        compound.setDouble("tangYaw", tangYaw)
        compound.setDouble("tangPitch", tangPitch)
    }

    private fun wrap(angle: Double): Double {
        var value = angle % 360.0
        if (value > 180.0) value -= 360.0
        if (value < -180.0) value += 360.0
        return value
    }
}
