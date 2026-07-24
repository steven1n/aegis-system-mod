package mil.usn.asm.enums

/**
 * Common marker for anything that can occupy a VLS cell's item slot: either
 * a loaded, launchable missile ([LaunchableMissileType]) or an empty
 * canister ([CanisterType]) left behind after firing.
 *
 * The original mod modeled both under one `MissileType` base class;
 * `LaunchableMissileType` and `CanisterType` are kept as two separate
 * sealed hierarchies here (they don't share fields, only this "can occupy
 * a VLS slot" marker), which is enough for the one place that needs to tell
 * them apart: [isNotCanister].
 */
sealed interface MissileItemKind

/**
 * A missile canister/storage-tube type — what a VLS cell's item slot shows
 * once its missile has been fired.
 *
 * Rewritten from `enums/CanisterType.kt` + its 6 concrete subtypes
 * (`CanisterType13/14/15/21/214/25`, named after the real Mk13/14/15/21/
 * 214/25 canister/launcher-tube family).
 */
sealed class CanisterType(val memberID: Int, val viewName: String) : MissileItemKind {
    companion object {
        val values: List<CanisterType> by lazy {
            listOf(CanisterType13, CanisterType14, CanisterType15, CanisterType21, CanisterType214, CanisterType25)
        }

        fun fromMemberIDOrNull(memberID: Int): CanisterType? = values.find { it.memberID == memberID }
    }
}

object CanisterType13 : CanisterType(13, "Mk13")
object CanisterType14 : CanisterType(14, "Mk14")
object CanisterType15 : CanisterType(15, "Mk15")
object CanisterType21 : CanisterType(21, "Mk21")
object CanisterType214 : CanisterType(214, "Mk214")
object CanisterType25 : CanisterType(25, "Mk25")

/**
 * True if [kind] represents a genuinely loaded/launchable missile — false
 * if it's empty (a bare [CanisterType], or `null`/no item at all).
 *
 * Rewritten from `MissileType.Companion.isNotCanister`. This is what
 * `TileVLS.init()` uses to decide whether a pre-loaded VLS cell should
 * start in [mil.usn.asm.enums.CellMissileStatus] `STARE` (a real missile is
 * loaded, ready) versus `NONE` (empty).
 */
fun isNotCanister(kind: MissileItemKind?): Boolean = kind != null && kind !is CanisterType

/**
 * Which [CanisterType] a fired [LaunchableMissileType] leaves behind in its
 * VLS cell. Rewritten from `MissileType.Companion.getCanister`.
 */
fun getCanisterFor(type: LaunchableMissileType): CanisterType = when (type) {
    MissileTypeSM2 -> CanisterType13
    MissileTypeSm2Block4 -> CanisterType13
    MissileTypeVla -> CanisterType15
    MissileTypeTcTM -> CanisterType14
    MissileTypeEssm -> CanisterType25
    MissileTypeSrboc -> CanisterType214
    MissileTypeSm3 -> CanisterType21
}