package mil.usn.asm.toolStruct.math

import mil.usn.asm.vector.Vec3D
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * A range of angles in degrees, normalized to (-180, 180], correctly
 * handling ranges that wrap across the +/-180 boundary (e.g. 170° to -170°
 * covers the "back" of the circle, not the "front").
 *
 * Rewritten from `toolStruct/AngleRange.kt`. Used for turret/radar traverse
 * limits ([IPitchRange]/[IYawRange]).
 */
class AngleRange(min: Double, max: Double) {
    val min: Double = normalize(min)
    val max: Double = normalize(max)

    operator fun contains(angle: Double): Boolean {
        val a = normalize(angle)
        return if (max < min) {
            // Wraps across the +/-180 boundary.
            a >= min || a <= max
        } else {
            a in min..max
        }
    }

    companion object {
        private fun normalize(angle: Double): Double {
            var a = angle % 360.0
            if (a > 180.0) a -= 360.0
            if (a <= -180.0) a += 360.0
            return a
        }
    }
}

/**
 * A yaw/pitch pair (degrees), with the geometry to derive one from a
 * direction vector — the core "which way do I need to point to face this
 * direction" calculation used by every turret/radar-dish aiming system.
 *
 * Rewritten from `toolStruct/YawPitchPair.kt`.
 */
data class YawPitchPair(val yaw: Double, val pitch: Double) {
    companion object {
        private const val RAD_TO_DEG = 180.0 / Math.PI

        fun fromVector(direction: Vec3D): YawPitchPair {
            val yaw = atan2(direction.z, direction.x) * RAD_TO_DEG
            val horizontalDistance = sqrt(direction.x * direction.x + direction.z * direction.z)
            val pitch = -atan2(direction.y, horizontalDistance) * RAD_TO_DEG
            return YawPitchPair(yaw, pitch)
        }

        fun fromFromToPos(from: Vec3D, to: Vec3D): YawPitchPair = fromVector(to.minus(from))
    }
}