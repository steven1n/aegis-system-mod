package mil.usn.asm.toolStruct

import java.util.Random

/**
 * 预生成 256 个随机数的查表式随机源。
 *
 * 与 `CMath` 的 3600 项正弦表是同一套性能哲学：**用一次性预计算换掉运行时的重复
 * 开销**。这里每次只做一次 `nextInt(256)` 去查表，而不是调用 `nextDouble()`。
 * 代价是随机值只有 256 种取值且全局共享——对弹着散布、粒子抖动这类用途足够。
 */
class ASMRandom : Random() {

    /** 在 [min]..[max] 之间取值；两参数顺序反了也能正确工作。 */
    fun getRandomDouble(max: Double, min: Double): Double {
        val index = tableIndex()
        return if (max > min) RAMS[index] * (max - min) + min
        else RAMS[index] * (min - max) + max
    }

    /** 在 0..[max] 之间取值。 */
    fun getRandomDouble(max: Double): Double = RAMS[tableIndex()] * max

    /** `nextInt` 理论上可返回负值，取绝对值保证下标合法。 */
    private fun tableIndex(): Int {
        val index = nextInt(TABLE_SIZE)
        return if (index < 0) -index else index
    }

    private companion object {
        const val TABLE_SIZE = 256

        val RAMS = DoubleArray(TABLE_SIZE).also { table ->
            val random = Random()
            for (i in 0..TABLE_SIZE - 1) table[i] = random.nextDouble()
        }
    }
}
