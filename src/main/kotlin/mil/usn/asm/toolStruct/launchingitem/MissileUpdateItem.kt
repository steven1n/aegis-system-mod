package mil.usn.asm.toolStruct.launchingitem

import mil.usn.asm.vector.Vec3D
import mil.usn.asm.missile.entity.EntityMissile
import mil.usn.asm.radarEntity.server.ServerRadarEntityData

/**
 * The real-time physical flight state of one *currently airborne* missile —
 * distinct from [MissileLaunchingItem] (which represents "the intent to
 * engage a target with this missile" across its *entire* lifecycle,
 * including before/after flight).
 *
 * Rewritten from `toolStruct/MissileUpdateItem.kt`. This is what CD's
 * intercept solver (`calcTimeToCollision` et al.) actually reads/writes each
 * tick; [Comparable] by [timeToCollision] so CD can prioritize handling
 * whichever airborne missile is closest to impact first.
 */
class MissileUpdateItem(
    var targetPos: Vec3D,
    val missile: EntityMissile? = null,
    /** Authoritative moving radar track; null for a fixed XYZ target. */
    var trackedTarget: ServerRadarEntityData? = null,
) : Comparable<MissileUpdateItem> {

    /** Guidance-update interval in ticks; shrinks as the missile nears impact (see [tightenIntervalIfClose]). */
    var interval: Int = 50
    var upDateCount: Int = 0
    var needUpdate: Boolean = true

    var timeToCollision: Int = Int.MAX_VALUE
    var speedAtCollision: Double = 0.0

    /** Set once the missile's altitude drops below -400 (a simple "burrowing into terrain" detection heuristic from the original). */
    var yLessThanMinus400At: Long? = null

    /** Once within this many ticks of predicted collision, poll for guidance updates every tick instead of every [interval] ticks. */
    fun tightenIntervalIfClose(ticksToCollision: Int) {
        if (ticksToCollision < 200) interval = 0
    }

    override fun compareTo(other: MissileUpdateItem): Int = timeToCollision.compareTo(other.timeToCollision)
}
