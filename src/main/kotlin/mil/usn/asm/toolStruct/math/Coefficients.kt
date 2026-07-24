package mil.usn.asm.toolStruct.math

/**
 * A polynomial's coefficients, lowest-degree term first: `coef[0] + coef[1]*x
 * + coef[2]*x^2 + ...`.
 *
 * Rewritten from `toolStruct/Coefficients.kt`.
 */
class Coefficients(private val coef: DoubleArray) {

    val degree: Int get() = coef.size - 1

    fun calculate(x: Double): Double {
        var result = 0.0
        var xPow = 1.0
        for (c in coef) {
            if (c != 0.0) result += c * xPow
            xPow *= x
        }
        return result
    }

    companion object {
        /**
         * Least-squares polynomial fit of the given [maxDegree], via the
         * classical normal-equations + Gauss-Jordan elimination approach.
         *
         * If the normal-equations matrix is singular at [maxDegree] (not
         * enough distinct data points to determine that many coefficients),
         * automatically retries at `maxDegree - 1`, and so on down to degree
         * 0, rather than failing outright. This mirrors the original mod's
         * behavior, which is what lets a target-tracking history buffer with
         * too few samples still produce *some* usable curve instead of
         * throwing.
         */
        fun fitLeastSquares(maxDegree: Int, x: DoubleArray, y: DoubleArray): Coefficients? {
            require(x.size == y.size) { "x and y must be the same length" }
            var degree = maxDegree
            while (degree >= 0) {
                val result = trySolve(degree, x, y)
                if (result != null) return Coefficients(result)
                degree--
            }
            return null
        }

        private fun trySolve(degree: Int, x: DoubleArray, y: DoubleArray): DoubleArray? {
            val n = degree + 1

            // Power sums S[k] = sum(x^k) for k in 0..2*degree, and weighted
            // sums T[k] = sum(x^k * y) for k in 0..degree — the standard
            // normal-equations construction for polynomial least squares.
            val s = DoubleArray(2 * degree + 1)
            val t = DoubleArray(n)
            for (i in x.indices) {
                var xPow = 1.0
                for (k in s.indices) {
                    s[k] += xPow
                    if (k < n) t[k] += xPow * y[i]
                    xPow *= x[i]
                }
            }

            // Augmented matrix [S | T], solved via Gauss-Jordan elimination.
            val a = Array(n) { row -> DoubleArray(n + 1) { col -> if (col == n) t[row] else s[row + col] } }
            return sweepOut(a, n)
        }

        /** Gauss-Jordan elimination with partial pivoting. Returns null if the matrix is singular. */
        private fun sweepOut(a: Array<DoubleArray>, n: Int): DoubleArray? {
            for (pivotCol in 0 until n) {
                var pivotRow = pivotCol
                for (row in pivotCol + 1 until n) {
                    if (kotlin.math.abs(a[row][pivotCol]) > kotlin.math.abs(a[pivotRow][pivotCol])) pivotRow = row
                }
                if (kotlin.math.abs(a[pivotRow][pivotCol]) < 1e-12) return null
                if (pivotRow != pivotCol) {
                    val tmp = a[pivotRow]; a[pivotRow] = a[pivotCol]; a[pivotCol] = tmp
                }

                val pivotValue = a[pivotCol][pivotCol]
                for (col in pivotCol..n) a[pivotCol][col] /= pivotValue

                for (row in 0 until n) {
                    if (row == pivotCol) continue
                    val factor = a[row][pivotCol]
                    if (factor == 0.0) continue
                    for (col in pivotCol..n) a[row][col] -= factor * a[pivotCol][col]
                }
            }
            return DoubleArray(n) { row -> a[row][n] }
        }
    }
}