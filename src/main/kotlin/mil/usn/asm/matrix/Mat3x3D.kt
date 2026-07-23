package mil.usn.asm.matrix

import mil.usn.asm.vector.Vec3D
import mil.usn.asm.vector.Vec3I
import kotlin.math.cos
import kotlin.math.sin

/**
 * A non-mutable 3x3 matrix of [Double].
 *
 * Rewritten from the original mod's `matrix/Mat3x3D.kt`. Layout is row-major:
 * `v{row}{col}`, so `v12` is row 1, column 2.
 *
 * This class only has the basic linear-algebra operations; please use
 * extension functions for anything higher level.
 *
 * Note on `pow()`: the original decompiled source appeared to have an inverted
 * loop range (`times..0`), which looked like a functional bug. Bytecode
 * inspection (javap) confirmed this was a Vineflower decompiler rendering
 * defect, not a real bug — the actual bytecode is a normal `for (i in 0 until
 * times)` loop. This rewrite uses the correct, unambiguous form directly.
 */
data class Mat3x3D(
    val v11: Double, val v12: Double, val v13: Double,
    val v21: Double, val v22: Double, val v23: Double,
    val v31: Double, val v32: Double, val v33: Double,
) {
    constructor(row1: Vec3D, row2: Vec3D, row3: Vec3D) : this(
        row1.x, row1.y, row1.z,
        row2.x, row2.y, row2.z,
        row3.x, row3.y, row3.z,
    )

    val row1: Vec3D by lazy { Vec3D(v11, v12, v13) }
    val row2: Vec3D by lazy { Vec3D(v21, v22, v23) }
    val row3: Vec3D by lazy { Vec3D(v31, v32, v33) }

    val col1: Vec3D by lazy { Vec3D(v11, v21, v31) }
    val col2: Vec3D by lazy { Vec3D(v12, v22, v32) }
    val col3: Vec3D by lazy { Vec3D(v13, v23, v33) }

    val rows: Array<Vec3D> get() = arrayOf(row1, row2, row3)
    val cols: Array<Vec3D> get() = arrayOf(col1, col2, col3)

    operator fun get(i: Int, j: Int): Double {
        require(j in 0..2) { "j" }
        val row = when (i) {
            0 -> row1
            1 -> row2
            2 -> row3
            else -> throw IndexOutOfBoundsException("i")
        }
        return when (j) {
            0 -> row.x
            1 -> row.y
            2 -> row.z
            else -> throw IndexOutOfBoundsException("j")
        }
    }

    operator fun plus(other: Mat3x3D): Mat3x3D = Mat3x3D(
        v11 + other.v11, v12 + other.v12, v13 + other.v13,
        v21 + other.v21, v22 + other.v22, v23 + other.v23,
        v31 + other.v31, v32 + other.v32, v33 + other.v33,
    )

    operator fun minus(other: Mat3x3D): Mat3x3D = Mat3x3D(
        v11 - other.v11, v12 - other.v12, v13 - other.v13,
        v21 - other.v21, v22 - other.v22, v23 - other.v23,
        v31 - other.v31, v32 - other.v32, v33 - other.v33,
    )

    operator fun times(other: Double): Mat3x3D = Mat3x3D(
        v11 * other, v12 * other, v13 * other,
        v21 * other, v22 * other, v23 * other,
        v31 * other, v32 * other, v33 * other,
    )

    operator fun div(other: Double): Mat3x3D = Mat3x3D(
        v11 / other, v12 / other, v13 / other,
        v21 / other, v22 / other, v23 / other,
        v31 / other, v32 / other, v33 / other,
    )

    operator fun times(other: Mat3x3D): Mat3x3D = Mat3x3D(
        row1 dot other.col1, row1 dot other.col2, row1 dot other.col3,
        row2 dot other.col1, row2 dot other.col2, row2 dot other.col3,
        row3 dot other.col1, row3 dot other.col2, row3 dot other.col3,
    )

    operator fun times(other: Vec3D): Vec3D = Vec3D(row1 dot other, row2 dot other, row3 dot other)

    operator fun times(other: Vec3I): Vec3D = Vec3D(row1 dot other, row2 dot other, row3 dot other)

    /**
     * Matrix power: `this` raised to [times]. `pow(0)` returns the identity,
     * `pow(1)` returns `this`, `pow(n)` for n>=2 repeatedly multiplies by `this`.
     *
     * (See class kdoc: the original decompiled `times..0` range was a
     * decompiler artifact, not a real bug — this is the straightforward
     * correct implementation.)
     */
    infix fun pow(times: Int): Mat3x3D {
        require(times >= 0) { "times must be >= 0, was $times" }
        var result = identity
        repeat(times) {
            result *= this
        }
        return result
    }

    fun transposed(): Mat3x3D = Mat3x3D(
        v11, v21, v31,
        v12, v22, v32,
        v13, v23, v33,
    )

    fun determinant(): Double =
        v11 * v22 * v33 +
                v12 * v23 * v31 +
                v13 * v21 * v32 -
                v13 * v22 * v31 -
                v12 * v21 * v33 -
                v11 * v23 * v32

    /**
     * Inverse via the classical adjugate/cofactor method (Cramer's rule).
     * Throws [ArithmeticException] if the matrix is singular (determinant is
     * zero); the original mod did not guard this and would have silently
     * produced NaN/Infinity via division by zero — this rewrite fails loudly
     * instead, consistent with the project's [mil.usn.asm.toolStruct.NanBlocker]
     * philosophy of surfacing numeric problems rather than propagating them
     * silently.
     */
    fun inverse(): Mat3x3D {
        val det = determinant()
        if (det == 0.0) throw ArithmeticException("Mat3x3D is singular, cannot invert: $this")

        val c11 = v22 * v33 - v23 * v32
        val c12 = v12 * v33 - v13 * v32
        val c13 = v12 * v23 - v13 * v22
        val c21 = v21 * v33 - v23 * v31
        val c22 = v11 * v33 - v13 * v31
        val c23 = v11 * v23 - v13 * v21
        val c31 = v21 * v32 - v22 * v31
        val c32 = v11 * v32 - v12 * v31
        val c33 = v11 * v22 - v12 * v21

        return Mat3x3D(
            c11 / det, -c12 / det, c13 / det,
            -c21 / det, c22 / det, -c23 / det,
            c31 / det, -c32 / det, c33 / det,
        )
    }

    companion object {
        @JvmField
        val identity: Mat3x3D = Mat3x3D(1.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 1.0)

        /**
         * Rodrigues' rotation formula: the rotation matrix for rotating by
         * angle [phi] (radians) around the (not-necessarily-unit) axis
         * [vector].
         *
         * R = cos(phi)*I + sin(phi)*[v]_x + (1-cos(phi))*(v (x) v)
         *
         * where `v` is the normalized axis, `[v]_x` is the cross-product
         * matrix, and `v (x) v` is the outer product. Verified term-by-term
         * against the original mod's implementation, which matched the
         * standard formula exactly.
         */
        fun rotateMatrix(phi: Double, vector: Vec3D): Mat3x3D {
            val v = vector.normalized()
            val cosPhi = cos(phi)
            val sinPhi = sin(phi)
            val oneMinusCos = 1 - cosPhi

            return Mat3x3D(
                cosPhi + v.x * v.x * oneMinusCos,
                v.x * v.y * oneMinusCos - v.z * sinPhi,
                v.x * v.z * oneMinusCos + v.y * sinPhi,

                v.y * v.x * oneMinusCos + v.z * sinPhi,
                cosPhi + v.y * v.y * oneMinusCos,
                v.y * v.z * oneMinusCos - v.x * sinPhi,

                v.z * v.x * oneMinusCos - v.y * sinPhi,
                v.z * v.y * oneMinusCos + v.x * sinPhi,
                cosPhi + v.z * v.z * oneMinusCos,
            )
        }

        fun rotateMatrix(phi: Double, x: Double, y: Double, z: Double): Mat3x3D =
            rotateMatrix(phi, Vec3D(x, y, z))
    }
}