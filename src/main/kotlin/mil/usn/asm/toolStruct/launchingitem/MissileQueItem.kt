package mil.usn.asm.toolStruct.launchingitem

import mil.usn.asm.enums.LaunchableMissileType

/**
 * A queued, delayed missile launch: created the moment CD decides to fire,
 * but the actual launch only happens [WAIT_TICKS] later.
 *
 * Rewritten from `toolStruct/MissileQueItem.kt`. This is the concrete
 * mechanism behind `TileUYK43_CD`'s intercept-solving math using a
 * `missileAgeOffset` of 80 ticks to account for "launch response delay" —
 * that 80-tick figure isn't an arbitrary fudge factor, it's exactly how
 * long this class waits before actually launching, modeling the real
 * mechanical/electronic delay between "fire control computer decides to
 * shoot" and "missile actually leaves the tube" (hatch opening, computer
 * handoff, etc).
 */
class MissileQueItem(
    val missileID: MissileId,
    val target: MissileTarget,
    val cell: Int,
    val type: LaunchableMissileType,
) {
    companion object {
        const val WAIT_TICKS = 80
    }

    var wait: Int = WAIT_TICKS
        private set

    /**
     * @param onLaunch called once [wait] reaches zero — should actually
     *   spawn/launch the missile and (per the original) remove this item
     *   from whatever queue holds it.
     */
    fun tick(onLaunch: (MissileQueItem) -> Unit) {
        wait--
        if (wait <= 0) {
            onLaunch(this)
        }
    }
}