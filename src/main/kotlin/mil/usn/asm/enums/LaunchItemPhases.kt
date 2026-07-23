package mil.usn.asm.enums

/**
 * Lifecycle phase of a missile launching item.
 *
 * Rewritten from `enums/MissileLaunchItemPhase.kt`. The original enum stored
 * each phase's "next possible phases" as a per-constant field, but Kotlin
 * enums cannot reference sibling constants while constructing an enum
 * constant — so the original worked around this by storing a lambda per
 * constant, then reflectively overwriting a private field *after* all
 * constants finished constructing (visible in Vineflower's decompile as a
 * failed "$VF: Failed to inline enum fields" companion-object static
 * initializer).
 *
 * This rewrite has no such problem: `nextPhases()` is a plain function using
 * `when`, which can freely reference any other enum constant since it's not
 * evaluated during construction. No reflection needed.
 */
enum class MissileLaunchItemPhase {
    Add,
    Standby,
    Launching,
    Launched,
    Flying,
    Hit,
    Destroyed,
    Hidden,
    Lost,
}

/** @see MissileLaunchItemPhase */
fun MissileLaunchItemPhase.nextPhases(): Set<MissileLaunchItemPhase> = when (this) {
    MissileLaunchItemPhase.Add -> setOf(MissileLaunchItemPhase.Standby)
    MissileLaunchItemPhase.Standby -> setOf(MissileLaunchItemPhase.Launching, MissileLaunchItemPhase.Lost)
    MissileLaunchItemPhase.Launching -> setOf(MissileLaunchItemPhase.Launched)
    MissileLaunchItemPhase.Launched -> setOf(MissileLaunchItemPhase.Flying)
    MissileLaunchItemPhase.Flying -> setOf(
        MissileLaunchItemPhase.Hit,
        MissileLaunchItemPhase.Destroyed,
        MissileLaunchItemPhase.Hidden,
        MissileLaunchItemPhase.Lost,
    )
    MissileLaunchItemPhase.Hidden -> setOf(MissileLaunchItemPhase.Flying, MissileLaunchItemPhase.Lost)
    MissileLaunchItemPhase.Hit, MissileLaunchItemPhase.Destroyed, MissileLaunchItemPhase.Lost -> emptySet()
}

fun MissileLaunchItemPhase.isBefore(that: MissileLaunchItemPhase): Boolean = this.ordinal < that.ordinal
fun MissileLaunchItemPhase.isAfter(that: MissileLaunchItemPhase): Boolean = this.ordinal > that.ordinal

val MissileLaunchItemPhase.isHidden: Boolean
    get() = this == MissileLaunchItemPhase.Lost || this == MissileLaunchItemPhase.Hidden

/**
 * Lifecycle phase of a gun (naval-gun) launching item.
 *
 * Rewritten from `enums/GunLaunchItemPhase.kt`. Mirrors
 * [MissileLaunchItemPhase] in shape (per the original's "unified
 * LaunchingItem state machine" design, shared between missile and gun
 * weapons), but with its own phase names and transition graph, since gun
 * fire-control has different real-world semantics than missile launch
 * (no true in-flight tracking phase equivalent to Flying, for instance,
 * ready/fire/hit is closer to the actual firing cadence of a naval gun).
 */
enum class GunLaunchItemPhase {
    Add,
    StandBy,
    Ready,
    Fire,
    Hit,
    Hidden,
    Lost,
    ManualFire,
    ManualReady,
}

/** @see GunLaunchItemPhase */
fun GunLaunchItemPhase.nextPhases(): Set<GunLaunchItemPhase> = when (this) {
    GunLaunchItemPhase.Add -> setOf(GunLaunchItemPhase.StandBy)
    GunLaunchItemPhase.StandBy -> setOf(GunLaunchItemPhase.Ready, GunLaunchItemPhase.Lost)
    GunLaunchItemPhase.Ready -> setOf(
        GunLaunchItemPhase.Fire,
        GunLaunchItemPhase.ManualFire,
        GunLaunchItemPhase.Lost,
        GunLaunchItemPhase.Hidden,
    )
    GunLaunchItemPhase.Fire, GunLaunchItemPhase.ManualFire -> setOf(GunLaunchItemPhase.Hit, GunLaunchItemPhase.Ready)
    GunLaunchItemPhase.Hidden -> setOf(GunLaunchItemPhase.Ready, GunLaunchItemPhase.Lost)
    GunLaunchItemPhase.ManualReady -> setOf(GunLaunchItemPhase.ManualFire, GunLaunchItemPhase.Ready)
    GunLaunchItemPhase.Hit, GunLaunchItemPhase.Lost -> emptySet()
}

fun GunLaunchItemPhase.isBefore(that: GunLaunchItemPhase): Boolean = this.ordinal < that.ordinal
fun GunLaunchItemPhase.isAfter(that: GunLaunchItemPhase): Boolean = this.ordinal > that.ordinal