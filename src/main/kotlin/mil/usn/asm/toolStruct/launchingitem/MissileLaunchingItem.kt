package mil.usn.asm.toolStruct.launchingitem

import mil.usn.asm.enums.GunLaunchItemPhase
import mil.usn.asm.enums.LaunchableMissileType
import mil.usn.asm.enums.LaunchingItemWeaponMissile
import mil.usn.asm.enums.MissileLaunchItemPhase
import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.vector.Vec3D
import mil.usn.asm.vector.readVec3D
import mil.usn.asm.vector.writeVec3D
import java.io.DataInput
import java.io.DataOutput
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

    /** True when CD created this engagement automatically from an enemy radar track. */
    var isAddedByAuto: Boolean = false
        internal set

    /** Cached IFF label used by the client even when the live radar track is unavailable. */
    var targetEntityAllyBuff: Ally? = (target as? MissileTargetEntity)?.target?.ally

    /** Minecraft entity id of the launched missile, or -1 before launch. */
    var entityMissileId: Int = NO_ENTITY_MISSILE

    /** Full-auto recommendation flag displayed by the original launch UI. */
    var isRecommendingFire: Boolean = false

    /** Only meaningful for [mil.usn.asm.enums.LaunchableMissileType]s with waypoint support (TcTM). */
    var waypoints: MutableList<Vec3D>? = null

    public override fun clone(): MissileLaunchingItem =
        MissileLaunchingItem(missileID, target, missileType).also {
            it.phase = phase
            it.isAddedByAuto = isAddedByAuto
            it.targetEntityAllyBuff = targetEntityAllyBuff
            it.entityMissileId = entityMissileId
            it.isRecommendingFire = isRecommendingFire
            it.waypoints = waypoints?.toMutableList()
        }

    /**
     * Packet 18/19 wire representation. The field order and the special
     * TcTM tag match the original mod; fields which are not yet represented
     * in this rewrite are written with the original neutral values.
     */
    fun writeData(out: DataOutput) {
        val isTcTM = missileType?.memberID == TCTM_MEMBER_ID
        out.writeByte(if (isTcTM) TCTM_TAG else NORMAL_TAG)
        if (!isTcTM) {
            out.writeInt(missileType?.let { LaunchingItemWeaponMissile(it).memberID } ?: 0)
        }
        out.writeMissileId(missileID)
        out.writeByte(phase.toWireId())
        out.writeByte(targetEntityAllyBuff?.memberID ?: NO_ALLY)
        out.writeInt(entityMissileId)
        out.writeBoolean(isRecommendingFire)
        target.writeData(out)
        if (isTcTM) {
            val points = waypoints.orEmpty()
            out.writeInt(points.size)
            points.forEach(out::writeVec3D)
        }
    }

    companion object {
        private const val NORMAL_TAG = 0
        private const val TCTM_TAG = 1
        private const val GUN_VIEW_TAG = 2
        private const val TCTM_MEMBER_ID = 3
        private const val NO_ALLY = -2
        private const val NO_ENTITY_MISSILE = -1

        fun readData(input: DataInput): MissileLaunchingItem {
            val tag = input.readUnsignedByte()
            require(tag == NORMAL_TAG || tag == TCTM_TAG) {
                if (tag == GUN_VIEW_TAG) {
                    "gun launching-item views are disabled until the weapon runtime is restored"
                } else {
                    "invalid MissileLaunchingItem tag: $tag"
                }
            }

            val missileType = if (tag == TCTM_TAG) {
                LaunchableMissileType.fromOrdinalOrNull(TCTM_MEMBER_ID)
            } else {
                val weapon = mil.usn.asm.enums.LaunchingItemWeaponType.fromMemberID(input.readInt())
                (weapon as? LaunchingItemWeaponMissile)?.missileType
            }
            val missileId = input.readMissileId()
            val phase = missilePhaseFromWireId(input.readUnsignedByte())
            val targetEntityAllyBuff = Ally.getFFFromInt(input.readByte().toInt())
            val entityMissileId = input.readInt()
            val isRecommendingFire = input.readBoolean()
            val item = MissileLaunchingItem(missileId, MissileTarget.readData(input), missileType)
            item.phase = phase
            item.targetEntityAllyBuff = targetEntityAllyBuff
            item.entityMissileId = entityMissileId
            item.isRecommendingFire = isRecommendingFire
            if (tag == TCTM_TAG) {
                val size = input.readBoundedSize(MAX_WAYPOINTS, "TcTM waypoints")
                item.waypoints = MutableList(size) { input.readVec3D() }
            }
            return item
        }

        private fun DataInput.readBoundedSize(max: Int, label: String): Int {
            val size = readInt()
            require(size in 0..max) { "$label size $size is outside 0..$max" }
            return size
        }

        private const val MAX_WAYPOINTS = 1024

        private fun MissileLaunchItemPhase.toWireId(): Int = when (this) {
            MissileLaunchItemPhase.Add -> 0
            MissileLaunchItemPhase.Standby -> 1
            MissileLaunchItemPhase.Launching -> 2
            MissileLaunchItemPhase.Launched -> 3
            MissileLaunchItemPhase.Flying -> 4
            MissileLaunchItemPhase.Destroyed -> 5
            MissileLaunchItemPhase.Hit -> 6
            MissileLaunchItemPhase.Hidden -> 7
            MissileLaunchItemPhase.Lost -> 8
        }

        private fun missilePhaseFromWireId(id: Int): MissileLaunchItemPhase = when (id) {
            0 -> MissileLaunchItemPhase.Add
            1 -> MissileLaunchItemPhase.Standby
            2 -> MissileLaunchItemPhase.Launching
            3 -> MissileLaunchItemPhase.Launched
            4 -> MissileLaunchItemPhase.Flying
            5 -> MissileLaunchItemPhase.Destroyed
            6 -> MissileLaunchItemPhase.Hit
            7 -> MissileLaunchItemPhase.Hidden
            8 -> MissileLaunchItemPhase.Lost
            else -> throw IllegalArgumentException("invalid MissileLaunchItemPhase wire id: $id")
        }
    }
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
