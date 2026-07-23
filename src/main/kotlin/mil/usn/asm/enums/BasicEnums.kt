package mil.usn.asm.enums

/**
 * Friend-or-foe identification state.
 *
 * Rewritten from the original mod's `radarEntity/Ally.kt`. The original used a
 * non-contiguous custom integer encoding (-2..2, with -2 meaning "not yet
 * determined" / null). Kept here for compatibility with however upstream data
 * (e.g. NBT-stored tags) encodes this value.
 */
enum class Ally {
    Friend,
    Neutral,
    Enemy,
    Unknown;

    companion object {
        /**
         * @param code -2 => null (undetermined), -1 => Enemy, 0 => Unknown,
         *             1 => Neutral, 2 => Friend. Any other value => Unknown.
         */
        fun fromCode(code: Int): Ally? = when (code) {
            -2 -> null
            -1 -> Enemy
            0 -> Unknown
            1 -> Neutral
            2 -> Friend
            else -> Unknown
        }
    }
}

/**
 * Rewritten from `radarEntity/TargetKind.kt`.
 *
 * The original classified targets purely from world Y-coordinate, reusing
 * Minecraft's own world geometry instead of tagging entities with extra
 * metadata (sea level ~63 => below is Submarine, near it is Surface, well
 * above is Planes). Kept as-is: it's a clean use of engine semantics rather
 * than a workaround.
 */
enum class TargetKind {
    Planes,
    Surface,
    Submarine;

    companion object {
        fun fromYPos(yPos: Double): TargetKind = when {
            yPos > 70 -> Planes
            yPos >= 60 -> Surface
            else -> Submarine
        }
    }
}

/**
 * Whether a radar contact is currently visible on radar, and how "stale" it
 * is. Rewritten from `radarEntity/RadarEntityStatus.kt`.
 */
enum class RadarEntityStatus(val isVisibleFromRadar: Boolean) {
    Found(isVisibleFromRadar = true),
    NotFound(isVisibleFromRadar = false),
    Lost(isVisibleFromRadar = false),
}

/**
 * Rewritten from `enums/ActsMode.kt`.
 */
enum class ActsMode {
    Normal,
    ACTS,
}

/**
 * Target type for a launching item / update item: a fixed world-space point,
 * versus a tracked entity. Rewritten from `enums/TargetType.kt`.
 *
 * Referenced (in the original) by CD's interception solver to decide whether
 * to raise the guidance-update frequency for close, moving (Entity) targets.
 */
enum class TargetType {
    XYZ,
    Entity,
}

/**
 * Auto-mode synchronization actions for launching items. Rewritten from
 * `enums/MissileLaunchSyncAuto.kt`.
 */
enum class MissileLaunchSyncAuto {
    Add,
    Update,
    Del,
}

/**
 * Manual-mode synchronization actions for launching items. Rewritten from
 * `enums/MissileLaunchSyncManual.kt`. Notably richer than the Auto variant,
 * since manual fire control exposes finer-grained player actions.
 */
enum class MissileLaunchSyncManual {
    Assign,
    Cancel,
    Destroy,
    Clean,
    Fire,
    FireRecommendingOnly,
    Salvo,
}

/**
 * Shipboard electrical load categories. Rewritten from `enums/PowerCategory.kt`.
 *
 * Discovered during reverse-engineering but never deeply explored in the
 * original codebase; kept here as a placeholder category set for a future
 * power-management subsystem revisit.
 */
enum class PowerCategory {
    Radar,
    Network,
    WeaponMissile,
    WeaponGun,
    Gui,
}