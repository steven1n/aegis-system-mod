package mil.usn.asm.enums

/**
 * Common tag for "what kind of weapon is this launching item for", used to
 * serialize a launching item's weapon reference as a single integer
 * (`memberID`) over the network.
 *
 * Rewritten from `enums/LaunchingItemWeaponType.kt` + its two subclasses
 * (`LaunchingItemWeapon` for guns, `LaunchingItemWeaponMissile` for
 * missiles). This is the piece of the original design that unifies missile
 * and gun launching items under one abstraction: `memberID` uses the
 * hundreds digit as a discriminator (0xx reserved/none, 1xx = missile,
 * 2xx = gun), with the remainder identifying the specific type.
 */
sealed class LaunchingItemWeaponType {
    abstract val memberID: Int
    abstract val guiString: String
    abstract val color: Int
    abstract fun canUseFor(target: TargetType): Boolean

    companion object {
        fun fromMemberID(memberID: Int): LaunchingItemWeaponType? = when (memberID / 100) {
            0 -> null
            1 -> LaunchableMissileType.fromOrdinalOrNull(memberID % 100)
                ?.let { LaunchingItemWeaponMissile(it) }
            2 -> WeaponType.fromMemberIDOrNull(memberID % 100)
                ?.let { LaunchingItemWeapon(it) }
            else -> throw IllegalArgumentException("invalid LaunchingItemWeaponType memberID: $memberID")
        }
    }
}

data class LaunchingItemWeapon(val weaponType: WeaponType) : LaunchingItemWeaponType() {
    override val memberID: Int get() = 200 + weaponType.memberID
    override val guiString: String get() = weaponType.guiString
    override val color: Int get() = weaponType.color
    override fun canUseFor(target: TargetType): Boolean = true
}

data class LaunchingItemWeaponMissile(val missileType: LaunchableMissileType) : LaunchingItemWeaponType() {
    override val memberID: Int get() = 100 + missileType.memberID
    override val guiString: String get() = missileType.toStringGui()
    override val color: Int get() = missileType.guiColor
    override fun canUseFor(target: TargetType): Boolean = missileType.canUseFor(target)
}

/**
 * Naval **gun** mount types — specifically the weapons driven by
 * [mil.usn.asm.weapon.TileNavalGun] (manual/automatic aim via a connected
 * fire-control radar, fed through [GunLIController]).
 *
 * Rewritten from `weapon/WeaponType.kt`, confirmed via reverse engineering
 * of the weapon module: there are exactly **4** naval-gun types. CIWS,
 * chaff (Mk137), and Harpoon (Mk141) launchers are *not* naval guns in this
 * mod's architecture and must not be added here — see the module-level
 * note below for why.
 *
 * ## Why only 4, and why CIWS/Mk137/Mk141 don't belong here
 *
 * Reverse engineering the original `weapon` package revealed three
 * genuinely different weapon architectures, only one of which uses this
 * enum:
 *  - **Naval guns** (`Oto76mm`/`Oto127mm`/`Mk45mod2`/`Mk45mod4`, listed
 *    here): extend `TileNavalGun`, require a connected fire-control radar
 *    (FCS-2 or SPQ-9) to power on, and are assigned targets through
 *    `GunLIController` + manual-aim player interaction.
 *  - **CIWS** (Block 1B): extends `TileAutoWeapon`, is a fully autonomous
 *    point-defense system that queries the radar engine directly
 *    (`EntityRadar.autoWeaponRadar`) and fires without any `GunLIController`
 *    involvement at all.
 *  - **Chaff (Mk137) / Harpoon (Mk141) launchers**: extend
 *    `TileLauncherNormal`, i.e. they're architecturally "mini VLS" launchers
 *    using the missile launching-item queue (`mqiLaunchSer`), not the gun
 *    launching-item system — chaff fires immediately on right-click,
 *    Harpoon is properly wired into the UYK44→WCS→CD command chain.
 *
 * So this `WeaponType` enum — and the `LaunchingItemWeapon` wrapper that
 * uses it — should only ever be constructed for the 4 naval-gun types.
 * CIWS/chaff/Harpoon need their own tagging scheme when their launching-item
 * (or "fire immediately" / "missile-queue") mechanics are modeled.
 * The `memberID` ordering below (1=Oto76mm, 2=Oto127mm, 3=Mk45Mod2, 4=Mk45Mod4)
 * is directly confirmed from the original `WeaponType.Companion.getTypeOrNull`
 * factory method. `guiString`/`color` exact values were not captured during
 * reverse engineering (the constructor call site wasn't in the extracted
 * material) — the ones below are placeholders pending real values.
 */
enum class WeaponType(val memberID: Int, val guiString: String, val color: Int) {
    Oto76mm(1, "OTO 76mm", 0xFFAA00),
    Oto127mm(2, "OTO 127mm", 0xFFAA00),
    Mk45Mod2(3, "Mk45 Mod2", 0xFF6600),
    Mk45Mod4(4, "Mk45 Mod4", 0xFF6600),
    ;

    companion object {
        fun fromMemberIDOrNull(memberID: Int): WeaponType? = values().find { it.memberID == memberID }
    }
}
