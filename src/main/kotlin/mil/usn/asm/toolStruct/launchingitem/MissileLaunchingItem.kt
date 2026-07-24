package mil.usn.asm.toolStruct.launchingitem

import mil.usn.asm.enums.GunLaunchItemPhase
import mil.usn.asm.enums.LaunchableMissileType
import mil.usn.asm.enums.MissileLaunchItemPhase
import mil.usn.asm.vector.Vec3D
import java.io.Serializable

/**
 * "The intent to engage a target with this missile" across its *entire*
 * lifecycle (from before it's even fired through to hit/destroyed/lost) —
 * distinct from [MissileUpdateItem], which only exists while the missile is
 * actually airborne.
 *
 * Rewritten from `toolStruct/MissileLaunchingItem.kt`.
 *
 * Note: `STARE` (seen in `weapon.vls`'s `CellMissileStatus`, e.g. "this VLS
 * cell is loaded and ready" / "this missile has settled into steady
 * cruise flight") is a *different* state machine on a *different* enum —
 * it isn't a value of [MissileLaunchItemPhase] at all, so there's no
 * `setSTARE()`-type method on this class. `CellMissileStatus` belongs to
 * the not-yet-rewritten `weapon.vls` module; nothing here needs to
 * reference it.
 */
open class MissileLaunchingItem(
    val missileID: MissileId,
    var target: MissileTarget,
    var missileType: LaunchableMissileType?,
) : Serializable, Cloneable, ILaunchingItemGuiInfo<MissileId> {

    open var phase: MissileLaunchItemPhase = MissileLaunchItemPhase.Add
        protected set

    /** Only meaningful for [mil.usn.asm.enums.LaunchableMissileType]s with waypoint support (TcTM). */
    var waypoints: MutableList<Vec3D>? = null

    public override fun clone(): MissileLaunchingItem =
        MissileLaunchingItem(missileID, target, missileType).also { it.phase = this.phase }
}

/** Mirrors [MissileLaunchingItem] in shape for gun (naval-gun) weapons — see `enums.GunLaunchItemPhase`. */
open class GunLaunchingItem(
    val gunLIId: GunLIId,
    var target: MissileTarget,
) : Serializable, Cloneable {

    open var phase: GunLaunchItemPhase = GunLaunchItemPhase.Add
        protected set

    /** Which player currently has manual-fire control of this gun, if any (see `network.gunLi`'s multi-player turret-control protocol). */
    var manualFiringPlayerId: Int? = null

    fun manualReady(playerId: Int) {
        manualFiringPlayerId = playerId
        phase = GunLaunchItemPhase.Ready
    }

    fun manualFire(playerId: Int) {
        require(manualFiringPlayerId == playerId) { "only the player holding manual control can fire" }
        phase = GunLaunchItemPhase.ManualFire
    }

    public override fun clone(): GunLaunchingItem =
        GunLaunchingItem(gunLIId, target).also { it.phase = this.phase }
}

/** Minimal GUI-facing contract a launching item needs to satisfy for the generic `UYQ21LaunchSetGuiBase<LaunchingItem, LIId, WeaponType>`. */
interface ILaunchingItemGuiInfo<LIId>