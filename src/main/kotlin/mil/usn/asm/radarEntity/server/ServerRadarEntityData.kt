package mil.usn.asm.radarEntity.server

import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.IRadarEntityData
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.toolStruct.container.LateInitArray
import mil.usn.asm.toolStruct.math.Coefficients
import mil.usn.asm.vector.Vec3D
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.Entity
import net.minecraft.world.World

/** `ServerRadarEntityData` 的行为开关。`SRED` 即本类名缩写。 */
class SREDUpdateConfig(val surveillanceMaxHeight: Boolean) {
    companion object {
        val default = SREDUpdateConfig(false)
    }
}

/**
 * 服务端一条雷达航迹。分 [SingleServerRadarEntityData]（单实体）和
 * [ComplexServerRadarEntityData]（编队）两种，故为 sealed。
 *
 * ## 核心：对数时间轴历史缓冲区
 *
 * 三个长度 10 的并列缓冲（[posBuff] 位置 / [spdBuff] 速率 / [timeBuff] 相对时刻），
 * **索引 0 是最新**，越往后越旧。但它不是等间隔采样，而是"近密远疏"：
 *
 * - **槽 0..4**：每次 [update] 都整体后移一格，保存最近 5 次的高分辨率轨迹
 * - **槽 5..8**：每 5 次 update 才后移一格（`cntUP % 5 == 0`）
 * - **槽 9**：每 30 次 update 才吃进一格（`cntUP % 30 == 0`）
 *
 * 这样 10 个槽就能同时覆盖"最近几 tick 的精细机动"和"几十 tick 前的大势"，
 * 喂给 [Coefficients] 的最小二乘拟合时既能贴合当前机动、又有足够长的基线。
 * [timeBuff] 记录每个槽相对当前时刻的**时间差**，所以拟合时不需要等间隔假设。
 *
 * 这是拦截解算能预测目标未来位置的数据基础。
 */
sealed class ServerRadarEntityData(
    trNo: Int,
    override val entityName: String,
    entPosXYZ: Vec3D,
    worldTime: Long,
    val entityRadarAccess: ServerEntityRadarAccess,
) : IRadarEntityData {

    override val trNo: Int = trNo

    /** 哪些雷达系统当前能看见这条航迹（按雷达方块坐标记）。 */
    var visibleSystems: Set<Vec3I> = emptySet()
        internal set

    final override var status: RadarEntityStatus = RadarEntityStatus.Found
        private set(value) {
            if (value == RadarEntityStatus.Found) notFoundAt = -1L
            field = value
        }

    /** 追踪期间到达过的最大高度，仅在 [SREDUpdateConfig.surveillanceMaxHeight] 打开时维护。 */
    var buffMaxHeight: Double = 0.0
        internal set

    /** 连续"低于历史最高点"的次数。 */
    var underCnt: Int = 0
        internal set

    /**
     * 连续未被照到的次数。**达到 2 就降级为 [RadarEntityStatus.NotFound]**——
     * 允许漏扫一次，第二次才认为跟丢，避免单次扫描抖动就断航迹。
     */
    var lostCnt: Int = 0
        private set(value) {
            field = value
            status = if (value >= 2) RadarEntityStatus.NotFound else RadarEntityStatus.Found
        }

    var lastUpdateTime: Long = worldTime
        protected set

    /** 变成 [RadarEntityStatus.NotFound] 的那一刻；仍是 Found 时为 -1。 */
    var notFoundAt: Long = -1L
        internal set

    /** 拟合时实际取用的历史点数上限，默认 7（缓冲共 10 槽）。 */
    var usingDataSize: Int = 7
        internal set

    abstract val entityHeight: Float

    // ── 历史缓冲 ──────────────────────────────────────────────────────────
    private var updateCnt: Long = 1L
    private var cntUPFirst: Boolean = true
    private var cntUP: Int = 0
    private var buffEnabledLength: Int = 1
    private val posBuff = LateInitArray<Vec3D>(BUFF_SIZE)
    private val spdBuff = DoubleArray(BUFF_SIZE)
    private val timeBuff = IntArray(BUFF_SIZE)

    init {
        posBuff[0] = entPosXYZ
        posBuff[1] = entPosXYZ
    }

    // ── 位置/速度派生量 ───────────────────────────────────────────────────

    override val entityPos: Vec3D get() = posBuff[0]

    /** 上一个采样点的位置。 */
    val entityPosBuff1: Vec3D get() = posBuff[1]
    val entityTimeBuff1: Int get() = timeBuff[1]

    val entityX: Double get() = entityPos.x
    val entityY: Double get() = entityPos.y
    val entityZ: Double get() = entityPos.z

    /** 瞬时速度：最近两个采样点之差 / 时间差。 */
    val motion: Vec3D get() = (posBuff[0] - posBuff[1]) / timeBuff[1].toDouble()

    val motionX: Double get() = motion.x
    val motionY: Double get() = motion.y
    val motionZ: Double get() = motion.z

    /** 平均速度：取到槽 3，基线更长、抗抖动。 */
    val motionAve: Vec3D get() = (posBuff[0] - posBuff[3]) / timeBuff[3].toDouble()

    val motionXAve: Double get() = motionAve.x
    val motionYAve: Double get() = motionAve.y
    val motionZAve: Double get() = motionAve.z

    /** 按当前瞬时速度外推一步的位置。 */
    val prevTickPos: Vec3D get() = posBuff[0] + motion

    // ── 更新 ──────────────────────────────────────────────────────────────

    /** 本次扫描没照到：累加丢失计数，返回累加后的值。 */
    fun upLost(time: Long): Int {
        val wasFound = status == RadarEntityStatus.Found
        lostCnt += 1
        if (wasFound && status != RadarEntityStatus.Found) notFoundAt = time
        return lostCnt
    }

    /**
     * 收到一次新的观测，把 [current] 推入历史缓冲。
     *
     * 同一 tick 内重复调用直接忽略（[lostCnt] 仍会被清零）。
     */
    fun update(current: Vec3D, time: Long, config: SREDUpdateConfig) {
        lostCnt = 0
        if (time == lastUpdateTime) return

        updateCnt = time - lastUpdateTime
        lastUpdateTime = time

        if (config.surveillanceMaxHeight) {
            if (buffMaxHeight < current.y) {
                buffMaxHeight = current.y
                underCnt = 0
            } else if (underCnt < 9) {
                underCnt++
                // ⚠️ 原 mod 死代码（javap 确认反编译准确）：上面的守卫是 `underCnt < 9`，
                // 自增后最大只到 9，这个 == 10 永远不成立，posBuffClear 从未被调用过。
                // 照实保留——改成 `< 10` 会启用一条从未运行过的路径，属于行为变更，
                // 需要先确认原作者意图。详见 need-to-be-done.md。
                if (underCnt == 10) posBuffClear(10)
            }
        }

        val step = updateCnt.toInt()
        when {
            // 每 5 次：把 5..8 段整体后移，吃进一格慢采样
            cntUP % 5 == 0 && cntUP != 0 -> {
                if (cntUP % 30 == 0) {
                    // 每 30 次：最老的槽 9 吃进槽 8
                    posBuff[9] = posBuff[8]
                    spdBuff[9] = spdBuff[8]
                    timeBuff[9] = timeBuff[8]
                    cntUP = 1
                    if (buffEnabledLength < 10) buffEnabledLength++
                }
                for (i in 8 downTo 5) {
                    if (posBuff.isInitialized(i - 1)) posBuff[i] = posBuff[i - 1]
                    spdBuff[i] = spdBuff[i - 1]
                }
                for (i in 9 downTo 1) timeBuff[i] = timeBuff[i - 1] + step
                timeBuff[0] = 0
                if (buffEnabledLength < 9) buffEnabledLength++
                cntUP++
            }
            // 航迹刚建立、前 5 次：只有快采样段有效
            cntUPFirst -> {
                cntUP++
                for (i in 4 downTo 1) timeBuff[i] = timeBuff[i - 1] + step
                timeBuff[0] = 0
                if (cntUP >= 5) cntUPFirst = false else buffEnabledLength++
            }
            // 其余：慢采样段只累加时间、不移位
            else -> {
                cntUP++
                timeBuff[9] += step
                for (i in 8 downTo 5) timeBuff[i] += step
                for (i in 4 downTo 1) timeBuff[i] = timeBuff[i - 1] + step
                timeBuff[0] = 0
            }
        }

        // 快采样段 0..4 每次都后移，然后写入本次观测
        for (i in 4 downTo 1) {
            if (posBuff.isInitialized(i - 1)) posBuff[i] = posBuff[i - 1]
            spdBuff[i] = spdBuff[i - 1]
        }
        posBuff[0] = current
        spdBuff[0] = (posBuff[0] - posBuff[1]).norm / updateCnt
    }

    /**
     * 丢弃比 [clearTime] 更久远的历史，把缓冲截断到第一个"时间差 > clearTime"的槽。
     *
     * ⚠️ **相对原 mod 的修正**：原实现的清空循环里，计数器在自增但数组下标用的
     * 始终是起点 `i`（javap 逐条确认，非反编译 artifact）——结果是同一个槽被反复
     * 写 `size - i + 1` 次，`i` 之后的槽一个都没清干净。此处改为真正清空 `i..lastIndex`。
     *
     * 这个修正是**行为中性**的：唯一的调用点在 [update] 里那段永远不成立的
     * `underCnt == 10` 分支中，本方法目前根本执行不到。等哪天那个守卫被修好，
     * 这里才需要是对的。
     */
    fun posBuffClear(clearTime: Int) {
        var firstStale = 0
        for ((index, t) in timeBuff.withIndex()) {
            if (clearTime < t) {
                firstStale = index
                break
            }
        }
        buffEnabledLength = firstStale
        for (i in firstStale..timeBuff.lastIndex) {
            timeBuff[i] = 0
            posBuff[i] = Vec3D(0.0, 0.0, 0.0)
        }
        lostCnt = 0
        updateCnt = 1L
        cntUP = 0
    }

    // ── 轨迹拟合（喂给 CD 的拦截解算）────────────────────────────────────

    /** 实际参与拟合的点数。 */
    private val fitPointCount: Int get() = minOf(buffEnabledLength, usingDataSize) - 1

    /**
     * 以"实体年龄"为自变量、以某个坐标分量为因变量，做 [degree] 次最小二乘拟合。
     *
     * 自变量取 `entityAge - (该槽的时间差 + 当前时刻与最后更新时刻之差)`，
     * 即把历史采样点换算到与拦截弹同一条时间轴上，这样解出来的多项式可以直接
     * 外推到未来任意时刻求交会点。
     */
    private fun fitAgainstAge(
        degree: Int,
        totalWorldTime: Long,
        entityAge: Int,
        component: (Vec3D) -> Double,
    ): Coefficients? {
        val n = fitPointCount
        val lag = totalWorldTime - lastUpdateTime
        val ages = DoubleArray(n) { i -> (entityAge - (timeBuff[n - i] + lag)).toDouble() }
        val values = DoubleArray(n) { i -> component(posBuff[n - i]) }
        return Coefficients.fitLeastSquares(degree, ages, values)
    }

    fun getCoefficientsOfNThDegreeFunctionOfX(degree: Int, totalWorldTime: Long, entityAge: Int): Coefficients? =
        fitAgainstAge(degree, totalWorldTime, entityAge) { it.x }

    fun getCoefficientsOfNThDegreeFunctionOfY(degree: Int, totalWorldTime: Long, entityAge: Int): Coefficients? =
        fitAgainstAge(degree, totalWorldTime, entityAge) { it.y }

    fun getCoefficientsOfNThDegreeFunctionOfZ(degree: Int, totalWorldTime: Long, entityAge: Int): Coefficients? =
        fitAgainstAge(degree, totalWorldTime, entityAge) { it.z }

    /** 拟合 Z 关于 X 的函数——水平航路形状，与时间无关。 */
    fun getCoefficientsOfNThDegreeFunctionOfXZ(degree: Int): Coefficients? =
        fitBetweenComponents(degree, { it.x }, { it.z })

    /** 拟合 X 关于 Z 的函数。航向接近平行于 X 轴时用这个，避免 XZ 版本斜率发散。 */
    fun getCoefficientsOfNThDegreeFunctionOfZX(degree: Int): Coefficients? =
        fitBetweenComponents(degree, { it.z }, { it.x })

    private fun fitBetweenComponents(
        degree: Int,
        abscissa: (Vec3D) -> Double,
        ordinate: (Vec3D) -> Double,
    ): Coefficients? {
        val n = fitPointCount
        val xs = DoubleArray(n) { i -> abscissa(posBuff[n - i]) }
        val ys = DoubleArray(n) { i -> ordinate(posBuff[n - i]) }
        return Coefficients.fitLeastSquares(degree, xs, ys)
    }

    /**
     * 历史缓冲上的平均分速度。
     *
     * 注意这里是 `for (i in 1 until pointCount)` 的正常递增循环——反编译渲染成
     * `for (i in pointCount..1)` 是 Vineflower 的 resugar artifact，
     * 已用 javap 验证过（`AI_ONBOARDING.md` 4.2 节第 3 条）。
     */
    private inline fun speedAverage(component: (Vec3D) -> Double): Double {
        val pointCount = minOf(buffEnabledLength, usingDataSize)
        var sum = 0.0
        for (i in 1 until pointCount) {
            sum += (component(posBuff[i - 1]) - component(posBuff[i])) /
                (timeBuff[i] - timeBuff[i - 1])
        }
        return sum / (pointCount - 1)
    }

    fun getXSpeedAverage(): Double = speedAverage { it.x }

    fun getZSpeedAverage(): Double = speedAverage { it.z }

    // ── 抽象契约 ──────────────────────────────────────────────────────────

    abstract override var ally: Ally

    /** 绕开雷达数据，直接取世界里的真实位置（用于校验/调试）。 */
    abstract fun realEntityPos(world: World): Vec3D

    abstract fun realEntityMotion(world: World): Vec3D

    abstract fun realEntities(world: World): List<Entity>

    /** 该航迹的代表实体（Single 时就是自身实体，Complex 时取第一个成员）。 */
    abstract val representativeEntity: Entity

    abstract fun sync(radarData: ServerEntityRadarAccess)

    open fun onRemove() {}

    // ── 生命周期 ──────────────────────────────────────────────────────────

    fun lost() {
        status = RadarEntityStatus.Lost
    }

    /** 航迹号是身份，同类且同航迹号即同一条航迹。 */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        return trNo == (other as ServerRadarEntityData).trNo
    }

    override fun hashCode(): Int = trNo

    override fun toString(): String = "$entityName ( TrNo=$trNo, status=$status )"

    companion object {
        /** 历史缓冲槽数。0..4 快采样，5..8 慢采样，9 最慢。 */
        const val BUFF_SIZE = 10
    }
}
