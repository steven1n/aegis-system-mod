package mil.usn.asm.enums

import mil.usn.asm.vector.Vec3D

/**
 * Null-safe wrapper for [LaunchableMissileType.predictedSpeed]: a `null`
 * receiver (no missile type assigned yet) predicts zero speed rather than
 * requiring every call site to null-check first.
 *
 * Rewritten from `enums/MissileTypeKt.kt`.
 */
fun LaunchableMissileType?.predictedSpeed(age: Double, missilePos: Vec3D, targetPos: Vec3D): Double =
    this?.predictedSpeed(age, missilePos, targetPos) ?: 0.0