package mil.usn.asm.enums

/**
 * VLS (vertical launch system) model variants. Rewritten from `enums/VLSType.kt`.
 *
 * Correctly has only these two values — `Mk41` is *not* missing from here.
 * An earlier version of this rewrite incorrectly guessed this enum was
 * missing a `Mk41` entry; that was wrong. In the original mod, "Mk41" names
 * an *abstract base class* (`weapon.vls.mk41.TileMk41VLSBase`) shared by
 * both concrete launcher variants below — it isn't a selectable variant
 * itself, matching how the real Mk 41 VLS is a launcher *family*, with
 * Mk158/Mk159 as specific configurations built on it.
 */
enum class VLSType {
    Mk158,
    Mk159,
}

/** Surface/air search radar model variants. Rewritten from `enums/RadarType.kt`. */
enum class RadarType {
    OPS20,
    OPS24B,
    OPS28,
    SPS49,
}

/**
 * VLS launcher hardware variants. Rewritten from `enums/LauncherType.kt`.
 *
 * Confirmed via direct decompilation of `weapon.vls.mk158/TileMk158VLS.kt`
 * and `weapon.vls.mk159/TileMk159VLS.kt` (both declare
 * `val launcherType: LauncherType = LauncherType.Mk158` /
 * `.Mk159` respectively) — an earlier version of this rewrite incorrectly
 * guessed a placeholder single value here without verifying against the
 * real source; this is the corrected, confirmed version.
 */
enum class LauncherType {
    Mk158,
    Mk159,
}

/**
 * A GUI-only sentinel representing "the player is browsing the naval-gun
 * category menu" — not a real, launchable weapon selection. Deliberately
 * fails loudly if anything tries to actually serialize/use it as a real
 * [LaunchingItemWeaponType], since that would indicate a real bug (this
 * should never leave the menu-selection UI layer).
 *
 * Rewritten from `enums/NavalGunForSelectLaunchingItemWeaponType.kt`.
 */
object NavalGunForSelectLaunchingItemWeaponType : LaunchingItemWeaponType() {
    override val memberID: Int
        get() = error("NavalGunForSelectLaunchingItemWeaponType is a menu-selection sentinel and cannot be serialized")
    override val guiString: String = "NavalGun"
    override val color: Int = 0xAAAAAA
    override fun canUseFor(target: TargetType): Boolean = false
}