package mil.usn.asm.toolStruct.math

import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * A lookup-table-based trig library for hot paths (turret/radar rotation
 * math called every tick for many devices at once), plus a couple of small
 * numeric helpers used throughout the intercept solver.
 *
 * Rewritten from `toolStruct/CMath.kt`. The original precomputed a 3600-entry
 * sine table (0.1-degree resolution) rather than calling `Math.sin` directly;
 * `cos` is then just `sin` shifted by a quarter turn, so only one table is
 * needed.
 */
object CMath {
    private const val TABLE_SIZE = 3600
    private val sinTable = DoubleArray(TABLE_SIZE) { i -> kotlin.math.sin(i.toDouble() / TABLE_SIZE * 2 * PI) }

    private fun wrapToTwoPi(angle: Double): Double {
        val twoPi = 2 * PI
        var a = angle % twoPi
        if (a < 0) a += twoPi
        return a
    }

    fun sin(angleRadians: Double): Double {
        val index = (wrapToTwoPi(angleRadians) / (2 * PI) * TABLE_SIZE).roundToInt() % TABLE_SIZE
        return sinTable[index]
    }

    fun cos(angleRadians: Double): Double = sin(angleRadians + PI / 2)

    /** Real roots of `a*x^2 + b*x + c = 0`. Empty if none (or the equation is degenerate). */
    fun resolveQuadraticEquation(a: Double, b: Double, c: Double): Set<Double> {
        if (a == 0.0) {
            return if (b == 0.0) emptySet() else setOf(-c / b)
        }
        val discriminant = b * b - 4 * a * c
        return when {
            discriminant < 0 -> emptySet()
            discriminant == 0.0 -> setOf(-b / (2 * a))
            else -> {
                val sqrtD = sqrt(discriminant)
                setOf((-b + sqrtD) / (2 * a), (-b - sqrtD) / (2 * a))
            }
        }
    }
}