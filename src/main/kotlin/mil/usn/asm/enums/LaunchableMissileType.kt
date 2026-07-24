package mil.usn.asm.enums

import mil.usn.asm.vector.Vec3D
import kotlin.math.abs

/**
 * A launchable missile type: its physical envelope (range/altitude/kill
 * energy) plus its flight-speed model.
 *
 * Rewritten from `enums/LaunchableMissileType.kt`. Kept the original's field
 * set (it's a solid, physically-motivated parameter set — see kdoc on each
 * field) but replaced the "0.0/-1.0 defaults mean unimplemented" pattern with
 * an honest [ImplementationStatus] so it's obvious in code (and in any admin/
 * debug UI) which types are fully modeled versus provisional.
 */
sealed class LaunchableMissileType(
    val memberID: Int,
    /** Maximum intercept altitude, in blocks (≈ meters). */
    val maxHeight: Double,
    /** Minimum intercept altitude, in blocks. */
    val minHeight: Double,
    /** Minimum effective range, in blocks. */
    val minFlightLong: Double,
    /** Maximum effective range, in blocks. */
    val maxFlightLong: Double,
    /** Effective engagement range band. */
    val effectiveRange: ClosedFloatingPointRange<Double>,
    /** Radius at which normal (non-BMD) intercept solving begins. */
    val interceptionStartRadius: Double,
    /** Radius at which intercept solving begins while CD is in BMD mode. */
    val interceptionStartRadiusOnBMD: Double = interceptionStartRadius,
    /** Minimum closing speed required to count as a kill (kinetic-kill threshold). */
    val destroySpd: Double,
    val launchCoolTimeModule: Int = 20,
    val launchCoolTimeVls: Int = 10,
    val implementationStatus: ImplementationStatus = ImplementationStatus.FULL,
) : MissileItemKind {
    /** How faithfully this type's flight model has been (re)implemented. */
    enum class ImplementationStatus {
        /** Full, data-fitted flight model (currently: SM-2 only). */
        FULL,

        /** Simplified model using real reference performance figures (see docs/99_Rebuild/装备参照表.md). */
        SIMPLIFIED,

        /** Placeholder only; not yet given a meaningful flight model. */
        PLACEHOLDER,
    }

    abstract fun toStringGui(): String
    abstract val guiColor: Int

    /** Predicted missile speed (blocks/tick) at the given flight [age] (ticks since launch). */
    abstract fun predictedSpeed(age: Double, missilePos: Vec3D, targetPos: Vec3D): Double

    open fun canUseFor(target: TargetType): Boolean = true

    val interceptionStartRadiusPow2: Double by lazy { interceptionStartRadius * interceptionStartRadius }
    val interceptionStartRadiusOnBMDPow2: Double by lazy { interceptionStartRadiusOnBMD * interceptionStartRadiusOnBMD }

    fun interceptionStartRadiusPow2For(isBmdMode: Boolean): Double =
        if (isBmdMode) interceptionStartRadiusOnBMDPow2 else interceptionStartRadiusPow2

    companion object {
        val values: List<LaunchableMissileType> by lazy {
            listOf(MissileTypeSM2, MissileTypeVla, MissileTypeTcTM, MissileTypeEssm,
                MissileTypeSrboc, MissileTypeSm3, MissileTypeSm2Block4)
        }

        fun fromOrdinalOrNull(memberID: Int): LaunchableMissileType? = values.find { it.memberID == memberID }
    }
}

// ---------------------------------------------------------------------------
// SM-2 (Standard Missile 2 / RIM-66/67) — the only fully data-fitted model,
// both in the original mod and here. Parameters match real RIM-67 figures
// (flight ceiling 24,400 m matched Wikipedia's RIM-67 entry exactly — this
// was confirmed during reverse engineering, giving high confidence the
// original author sourced these from public references).
// ---------------------------------------------------------------------------

object MissileTypeSM2 : LaunchableMissileType(
    memberID = 1,
    maxHeight = 24400.0,
    minHeight = 0.0,
    minFlightLong = 2740.0,
    maxFlightLong = 160000.0,
    effectiveRange = 20000.0..160000.0,
    interceptionStartRadius = 30000.0,
    interceptionStartRadiusOnBMD = 0.0,
    destroySpd = 11.0,
    launchCoolTimeModule = 0,
    launchCoolTimeVls = 0,
    implementationStatus = ImplementationStatus.FULL,
) {
    override fun toStringGui() = "SM-2"
    override val guiColor = 0x3399FF

    /**
     * A cubic-in-altitude coefficient, evaluated at a given altitude to
     * produce one coefficient of the age-cubic below. E.g. for the age^2
     * term: `c0 + c1*alt + c2*alt^2 + c3*alt^3`.
     */
    private class AltCubic(val c0: Double, val c1: Double, val c2: Double, val c3: Double) {
        operator fun invoke(alt: Double): Double = c0 + c1 * alt + c2 * alt * alt + c3 * alt * alt * alt
    }

    /** speed(age, alt) = age3(alt)*age^3 + age2(alt)*age^2 + age1(alt)*age + age0(alt) */
    private class AgeCubicByAlt(val age3: AltCubic, val age2: AltCubic, val age1: AltCubic, val age0: AltCubic) {
        fun evaluate(age: Double, alt: Double): Double =
            age3(alt) * age * age * age + age2(alt) * age * age + age1(alt) * age + age0(alt)
    }

    /** One altitude band: applies while `alt < ceiling` (last band in a list has no ceiling check). */
    private class AltBand(val ceiling: Double, val model: AgeCubicByAlt)

    private fun bands(vararg bands: AltBand) = bands.toList()

    // 175 < age <= 750 : boost/mid-course, altitude bands 6000/11000/18000
    private val midCourseBands = bands(
        AltBand(6000.0, AgeCubicByAlt(
            AltCubic(-2.66E-5, 2.25E-8, -3.15E-12, 1.04E-16),
            AltCubic(-0.00328, 2.11E-6, -6.4E-10, 5.11E-14),
            AltCubic(0.586, -3.08E-4, 6.69E-8, -4.25E-12),
            AltCubic(19.3, 0.00369, -6.93E-7, 3.97E-11),
        )),
        AltBand(11000.0, AgeCubicByAlt(
            AltCubic(3.72E-4, -1.24E-7, 1.41E-11, -5.29E-16),
            AltCubic(-0.0322, 1.04E-5, -1.19E-9, 4.56E-14),
            AltCubic(0.0319, 6.83E-5, -7.26E-9, 2.76E-13),
            AltCubic(23.2, 9.06E-4, -1.31E-7, 5.36E-12),
        )),
        AltBand(18000.0, AgeCubicByAlt(
            AltCubic(-6.57E-5, 2.27E-8, -2.07E-12, -5.4E-17),
            AltCubic(0.0195, -5.79E-6, 4.85E-10, -1.2E-14),
            AltCubic(-1.11, 3.38E-4, -2.6E-8, 6.1E-13),
            AltCubic(38.9, -0.00332, 2.43E-7, -5.52E-12),
        )),
        AltBand(Double.MAX_VALUE, AgeCubicByAlt(
            AltCubic(3.36E-4, -6.01E-8, 3.25E-12, -5.53E-17),
            AltCubic(-0.0724, 1.19E-5, -6.06E-10, 9.91E-15),
            AltCubic(3.71, -5.48E-4, 2.71E-8, -4.34E-13),
            AltCubic(-6.82, 0.00483, -2.35E-7, 3.71E-12),
        )),
    )

    // 750 < age <= 1000: altitude bands 6000/14000/16000/22000
    private val lateCourseBands = bands(
        AltBand(6000.0, AgeCubicByAlt(
            AltCubic(-6.3E-7, 3.07E-8, 1.37E-12, -2.42E-16),
            AltCubic(0.0193, -1.52E-5, 1.79E-9, 2.48E-14),
            AltCubic(-1.51, 7.18E-4, -1.05E-7, 8.32E-13),
            AltCubic(34.6, 0.00898, -9.38E-7, -5.8E-11),
        )),
        AltBand(14000.0, AgeCubicByAlt(
            AltCubic(0.00122, -4.22E-7, 5.05E-11, -1.74E-15),
            AltCubic(-0.101, 3.78E-5, -4.36E-9, 1.44E-13),
            AltCubic(1.19, -7.07E-4, 7.7E-8, -2.38E-12),
            AltCubic(56.7, -0.00522, 5.85E-7, -1.82E-11),
        )),
        AltBand(16000.0, AgeCubicByAlt(
            AltCubic(-0.953, 1.92E-4, -1.28E-8, 2.85E-13),
            AltCubic(24.1, -0.00478, 3.13E-7, -6.81E-12),
            AltCubic(710.0, -0.143, 9.63E-6, -2.16E-10),
            AltCubic(-4093.0, 0.827, -5.51E-5, -1.22E-9),
        )),
        AltBand(22000.0, AgeCubicByAlt(
            AltCubic(-0.0342, 5.51E-6, -2.97E-10, 5.32E-15),
            AltCubic(2.79, -4.52E-4, 2.44E-8, -4.4E-13),
            AltCubic(-69.9, 0.0114, -6.17E-7, 1.11E-11),
            AltCubic(449.0, -0.0657, 3.56E-6, -6.32E-11),
        )),
        AltBand(Double.MAX_VALUE, AgeCubicByAlt(
            AltCubic(-0.18, 2.34E-5, -1.01E-9, 1.44E-14),
            AltCubic(8.81, -0.00116, 5.07E-8, -7.33E-13),
            AltCubic(141.0, -0.0171, 6.87E-7, -9.22E-12),
            AltCubic(-1229.0, 0.162, -6.48E-6, 9.49E-11),
        )),
    )

    // age > 1000: altitude bands 6000/14000/16000/22000 (note: shares the
    // exact same 14000/16000 bands as lateCourseBands — verified against the
    // original decompile, not a copy/paste error).
    private val terminalBands = bands(
        AltBand(6000.0, AgeCubicByAlt(
            AltCubic(-2.49E-4, 2.3E-7, -4.07E-11, 2.21E-15),
            AltCubic(0.00911, -6.66E-6, -1.22E-9, 3.43E-13),
            AltCubic(-1.74, 9.01E-4, -1.32E-7, 1.3E-12),
            AltCubic(11.4, 0.0286, -5.75E-6, 3.09E-10),
        )),
        AltBand(14000.0, lateCourseBands[1].model),
        AltBand(16000.0, lateCourseBands[2].model),
        AltBand(22000.0, AgeCubicByAlt(
            AltCubic(-0.0398, 5.58E-6, -2.59E-10, 3.98E-15),
            AltCubic(2.25, -3.18E-4, 1.5E-8, -2.33E-13),
            AltCubic(-24.6, 0.0034, -1.57E-7, 2.43E-12),
            AltCubic(-263.0, 0.0459, -2.39E-6, 4.3E-11),
        )),
        AltBand(Double.MAX_VALUE, AgeCubicByAlt(
            AltCubic(-0.222, 2.9E-5, -1.26E-9, 1.82E-14),
            AltCubic(4.77, -6.47E-4, 2.92E-8, -4.37E-13),
            AltCubic(-6.91, 0.00147, -8.8E-8, 1.61E-12),
            AltCubic(7341.0, -0.927, 3.92E-5, -5.5E-10),
        )),
    )

    private fun evaluate(bands: List<AltBand>, age: Double, alt: Double): Double {
        val band = bands.first { alt < it.ceiling }
        return band.model.evaluate(age, alt)
    }

    override fun predictedSpeed(age: Double, missilePos: Vec3D, targetPos: Vec3D): Double = when {
        age <= 175.0 -> 1.37E-4 * age * age + 0.122 * age + 0.0495
        else -> {
            // For age <= 750, "alt" is a lookahead estimate of the missile's
            // predicted altitude (from a lofted-trajectory heuristic: target
            // altitude, plus a term proportional to remaining horizontal
            // distance, plus a fixed offset). For age > 750 the original
            // simply used the missile's current altitude directly (the
            // `age < 750` guard inside those branches is always false once
            // you're already inside an `age > 750` branch, so it collapses
            // to `missilePos.y` — reproduced here without the dead check).
            val alt = if (age <= 750.0) {
                targetPos.y + targetPos.minus(missilePos).normOnXZ / 50.0 + 600.0
            } else {
                missilePos.y
            }
            when {
                age <= 750.0 -> evaluate(midCourseBands, age, alt)
                age <= 1000.0 -> evaluate(lateCourseBands, age, alt)
                else -> evaluate(terminalBands, age, alt)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SM-2 Block IV (RIM-156A) / SM-3 (RIM-161) — real-world these two share an
// airframe/booster lineage (SM-3 is literally built on the RIM-156 booster
// plus a 3rd stage + LEAP kinetic kill vehicle). Modeled here as SIMPLIFIED:
// real range/altitude/speed envelopes from public references, but without
// SM-2's fully data-fitted polynomial — see docs/99_Rebuild/装备参照表.md
// for the reasoning and TODOs on refining these further (in particular,
// giving SM-3 a genuinely staged speed curve that "hands off" from a
// SM2Block4-like boost phase into a much faster 2nd/3rd-stage + LEAP phase).
// ---------------------------------------------------------------------------

object MissileTypeSm2Block4 : LaunchableMissileType(
    memberID = 7,
    maxHeight = 29000.0,
    minHeight = 0.0,
    minFlightLong = 2740.0,
    maxFlightLong = 370000.0,
    effectiveRange = 20000.0..370000.0,
    interceptionStartRadius = 30000.0,
    // Limited terminal-BMD capability (SBT), but no IR seeker — modeled as a
    // smaller, less capable BMD envelope than SM-3's.
    interceptionStartRadiusOnBMD = 60000.0,
    destroySpd = 12.0,
    launchCoolTimeModule = 0,
    launchCoolTimeVls = 0,
    implementationStatus = ImplementationStatus.SIMPLIFIED,
) {
    override fun toStringGui() = "SM-2 Block IV"
    override val guiColor = 0x3399FF

    /** Simple two-phase speed model: quick boost to ~Mach 3.5, then steady cruise. */
    override fun predictedSpeed(age: Double, missilePos: Vec3D, targetPos: Vec3D): Double {
        val cruiseSpeed = 60.0 // ~Mach 3.5 in blocks/tick, matched to SM-2's terminal-phase order of magnitude
        val boostTicks = 175.0
        return if (age <= boostTicks) cruiseSpeed * (age / boostTicks) else cruiseSpeed
    }
}

object MissileTypeSm3 : LaunchableMissileType(
    memberID = 6,
    maxHeight = 160000.0, // Block IA exo-atmospheric intercept altitude
    minHeight = 0.0,
    minFlightLong = 20000.0,
    maxFlightLong = 600000.0, // Block IA range; Block IIA would be much larger
    effectiveRange = 50000.0..600000.0,
    interceptionStartRadius = 200000.0,
    interceptionStartRadiusOnBMD = 600000.0,
    // Pure kinetic kill (LEAP kill vehicle, no warhead) => much higher closing
    // speed required than a conventional-warhead missile.
    destroySpd = 30.0,
    launchCoolTimeModule = 0,
    launchCoolTimeVls = 0,
    implementationStatus = ImplementationStatus.SIMPLIFIED,
) {
    override fun toStringGui() = "SM-3"
    override val guiColor = 0xFFFFFF

    /**
     * Two-stage model: reuses [MissileTypeSm2Block4]'s boost-phase speed
     * curve for the shared early flight (same airframe/booster lineage in
     * real life), then switches to a much faster 2nd/3rd-stage + LEAP-vehicle
     * cruise speed once the booster phase ends.
     *
     * TODO: this is still a simplification of a genuinely staged burn
     * profile; refine with real stage-separation timing if/when available.
     */
    override fun predictedSpeed(age: Double, missilePos: Vec3D, targetPos: Vec3D): Double {
        val boostPhaseTicks = 200.0
        return if (age <= boostPhaseTicks) {
            MissileTypeSm2Block4.predictedSpeed(age, missilePos, targetPos)
        } else {
            180.0 // ~3-3.5 km/s order of magnitude for the 2nd/3rd-stage + LEAP terminal phase
        }
    }
}

// ---------------------------------------------------------------------------
// ESSM (RIM-162) — near-term, highly maneuverable point-defense missile.
// Real-world: ~50km+ range, Mach 4+, thrust-vectored, ~50G maneuvering.
// Modeled here with a short, small envelope and a fast, near-constant speed
// (its flight profile doesn't need SM-2's high-altitude aerodynamic layering
// since its engagement envelope stays low/close).
// ---------------------------------------------------------------------------

object MissileTypeEssm : LaunchableMissileType(
    memberID = 4,
    maxHeight = 15000.0,
    minHeight = 0.0,
    minFlightLong = 500.0,
    maxFlightLong = 50000.0,
    effectiveRange = 500.0..50000.0,
    interceptionStartRadius = 8000.0,
    interceptionStartRadiusOnBMD = 0.0, // ESSM is not a BMD weapon
    destroySpd = 10.0,
    launchCoolTimeModule = 0,
    launchCoolTimeVls = 0,
    implementationStatus = ImplementationStatus.SIMPLIFIED,
) {
    override fun toStringGui() = "ESSM"
    override val guiColor = 0xFFCC00

    /** Fast boost to ~Mach 4, then sustained — no need for SM-2's altitude layering at ESSM's short ranges. */
    override fun predictedSpeed(age: Double, missilePos: Vec3D, targetPos: Vec3D): Double {
        val cruiseSpeed = 68.0 // ~Mach 4 in blocks/tick
        val boostTicks = 60.0
        return if (age <= boostTicks) cruiseSpeed * (age / boostTicks) else cruiseSpeed
    }
}

// ---------------------------------------------------------------------------
// VLA (RUM-139 Vertical Launch ASROC) — anti-submarine rocket-torpedo, not an
// anti-air missile; kept in this hierarchy because the original mod modeled
// it here (canUseFor is overridden accordingly).
// ---------------------------------------------------------------------------

object MissileTypeVla : LaunchableMissileType(
    memberID = 2,
    maxHeight = 0.0,
    minHeight = -64.0, // can engage underwater targets (submarines)
    minFlightLong = 1500.0,
    maxFlightLong = 22000.0, // ~11nmi typical VLA range
    effectiveRange = 1500.0..22000.0,
    interceptionStartRadius = 20000.0, // matches the one real parameter the original set explicitly
    destroySpd = 5.0,
    implementationStatus = ImplementationStatus.SIMPLIFIED,
) {
    override fun toStringGui() = "VLA"
    override val guiColor = 0x0066CC
    override fun canUseFor(target: TargetType): Boolean = true // ASW payload targets submarines specifically; refine once TargetKind.Submarine wiring exists

    override fun predictedSpeed(age: Double, missilePos: Vec3D, targetPos: Vec3D): Double {
        val cruiseSpeed = 30.0
        val boostTicks = 100.0
        return if (age <= boostTicks) cruiseSpeed * (age / boostTicks) else cruiseSpeed
    }
}

// ---------------------------------------------------------------------------
// TcTM — training/target control missile (not a real-world combat weapon).
// The original's parameters (very long range, very low destroySpd, and
// canUseFor restricted to a fixed MissileTargetPosition rather than a
// tracked entity) strongly suggested this exists purely so CD's
// auto-engagement logic has something to practice intercepting.
// That design intent is preserved here.
// ---------------------------------------------------------------------------

object MissileTypeTcTM : LaunchableMissileType(
    memberID = 3,
    maxHeight = 256.0,
    minHeight = 0.0,
    minFlightLong = 2740.0,
    maxFlightLong = 1600000.0,
    effectiveRange = 20000.0..1600000.0,
    interceptionStartRadius = 700000.0,
    destroySpd = 4.0,
    launchCoolTimeModule = 200,
    launchCoolTimeVls = 100,
    implementationStatus = ImplementationStatus.SIMPLIFIED,
) {
    override fun toStringGui() = "TcTM"
    override val guiColor = 0x00FF00

    /** Target/training drone: only engageable against a fixed practice point, not a live radar contact. */
    override fun canUseFor(target: TargetType): Boolean = target == TargetType.XYZ

    override fun predictedSpeed(age: Double, missilePos: Vec3D, targetPos: Vec3D): Double = 20.0
}

// ---------------------------------------------------------------------------
// SRBOC (Super Rapid Bloom Offboard Chaff) — a chaff/decoy round, not
// really a "missile" in the interception sense; kept as a minimal
// placeholder since chaff dispensing logic belongs elsewhere (a future
// countermeasures subsystem) rather than in the interception solver.
// ---------------------------------------------------------------------------

object MissileTypeSrboc : LaunchableMissileType(
    memberID = 5,
    maxHeight = 200.0,
    minHeight = 0.0,
    minFlightLong = 0.0,
    maxFlightLong = 500.0,
    effectiveRange = 0.0..500.0,
    interceptionStartRadius = 0.0,
    destroySpd = 0.0,
    implementationStatus = ImplementationStatus.PLACEHOLDER,
) {
    override fun toStringGui() = "SRBOC"
    override val guiColor = 0x888888
    override fun predictedSpeed(age: Double, missilePos: Vec3D, targetPos: Vec3D): Double = 0.0
}