package mil.usn.asm.machineI.uyk43

import mil.usn.asm.missile.entity.EntityMissile
import mil.usn.asm.vector.Vec3D
import kotlin.math.max

/** Pure, deterministic portion of CD's mid-course intercept calculation. */
internal data class MissileGuidanceSolution(val aim: PosSpeed, val ticksToCollision: Int)

internal object MissileGuidanceSolver {
    private const val MAX_LOOKAHEAD_TICKS = 1000

    fun solve(
        missile: EntityMissile,
        targetPosition: Vec3D,
        targetVelocity: Vec3D,
    ): MissileGuidanceSolution? {
        if (!targetPosition.isFinite() || !targetVelocity.isFinite() || !missile.pos.isFinite()) return null

        val speedOffset = missile.speed - missile.missileType.predictedSpeed(
            missile.entityAge.toDouble(),
            missile.pos,
            targetPosition,
        )
        var previousSpeed = max(0.0, missile.speed + missile.acceleration)
        var travelled = previousSpeed

        for (elapsed in 1..MAX_LOOKAHEAD_TICKS) {
            val predictedTarget = targetPosition + targetVelocity * elapsed
            val predictedSpeed = max(
                0.0,
                missile.missileType.predictedSpeed(
                    (missile.entityAge + elapsed).toDouble(),
                    missile.pos,
                    predictedTarget,
                ) + speedOffset,
            )
            travelled += (previousSpeed + predictedSpeed) / 2.0
            if ((predictedTarget - missile.pos).normPow2 <= travelled * travelled) {
                val loft = when {
                    elapsed >= 300 -> 100.0
                    elapsed >= 150 -> 10.0
                    else -> 0.0
                }
                return MissileGuidanceSolution(
                    aim = PosSpeed(
                        predictedTarget.x,
                        predictedTarget.y + loft,
                        predictedTarget.z,
                        predictedSpeed,
                    ),
                    ticksToCollision = elapsed,
                )
            }
            previousSpeed = predictedSpeed
        }
        return null
    }

    private fun Vec3D.isFinite(): Boolean = x.isFinite() && y.isFinite() && z.isFinite()
}
