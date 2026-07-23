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
 * Naval gun mount types. Rewritten from `enums/WeaponType.kt` (not fully
 * reverse-engineered during the original pass — reconstructed here from the
 * `weapon.*` package names and CD's `getListSPG`/`getTileNavGuns`-style
 * accessors seen during reverse engineering: CIWS Block 1B, the two 5-inch
 * Mk45 mods, OTO 127mm, and the two chaff/decoy launchers).
 *
 * TODO: verify memberID assignments against any remaining references once
 * the weapon module itself is rewritten; the values below are provisional.
 */
enum class WeaponType(val memberID: Int, val guiString: String, val color: Int) {
    CiwsBlock1B(0, "CIWS", 0xFF0000),
    Mk455InchMod2(1, "Mk45 Mod2", 0xFF6600),
    Mk455InchMod4(2, "Mk45 Mod4", 0xFF6600),
    OtoM127mm(3, "OTO 127mm", 0xFFAA00),
    Mk137ChLauncher(4, "Mk137 Chaff", 0x999999),
    Mk141HmLauncher(5, "Mk141 Harpoon", 0x666666),
    ;

    companion object {
        fun fromMemberIDOrNull(memberID: Int): WeaponType? = values().find { it.memberID == memberID }
    }
}