package mil.usn.asm.radarEntity

/**
 * 敌我识别四态。
 *
 * [memberID] 是**网络/NBT 上的线格式值，不是 ordinal**——注意 `Enemy = -1` 是负数，
 * 这套 `-1..2` 的编码直接对应原 mod 实体上存的敌我标记值。改动这些数字会破坏
 * 存档兼容性。（实参已用 javap 从原 jar 的 `<clinit>` 取回，Vineflower 把枚举
 * 构造实参全丢了。）
 */
enum class Ally(val memberID: Int) {
    Friend(2),
    Neutral(1),
    Enemy(-1),
    Unknown(0),
    ;

    companion object {
        /**
         * 由线格式值反查。
         *
         * `-2` 语义是"尚未判定"，返回 null；未知值一律兜底为 [Unknown]
         * （原 mod 即如此，不抛异常）。
         */
        fun getFFFromInt(memberID: Int): Ally? = when (memberID) {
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
 * 目标类型。
 *
 * 亮点：**不给实体额外打"这是飞机还是船"的标记，直接用 Minecraft 世界的 Y 轴高度
 * 推断**（海平面约 Y=63）。善用引擎自身规则简化实现。
 *
 * [memberID] 同样是线格式值：2/3/5。**4 是故意跳过的空档**——[getFromId] 收到 4
 * 会抛异常，说明原作者预留了一个未启用的类型（推测是"陆地/地面目标"）。
 */
enum class TargetKind(val memberID: Int) {
    Planes(2),
    Surface(3),
    Submarine(5),
    ;

    companion object {
        /** Y>70 判飞机，60..70 判水面，更低判潜航。 */
        fun getByYPos(yPos: Double): TargetKind = when {
            yPos > 70 -> Planes
            yPos >= 60 -> Surface
            else -> Submarine
        }

        /** 由线格式值反查；非法值（含预留的 4）抛异常，与原 mod 一致。 */
        fun getFromId(memberID: Int): TargetKind = when (memberID) {
            2 -> Planes
            3 -> Surface
            5 -> Submarine
            else -> throw IllegalArgumentException("invalid memberID")
        }
    }
}

/**
 * 航迹状态。
 *
 * [isVisibleFromRadar] 只有 [Found] 为 true——[NotFound]（本次扫描没照到，但航迹
 * 还在维持）和 [Lost]（航迹已丢失）都不该画在雷达屏上。
 */
enum class RadarEntityStatus(val id: Int, val isVisibleFromRadar: Boolean) {
    Found(0, true),
    NotFound(1, false),
    Lost(2, false),
    ;

    companion object {
        fun getRadarEntityStatusFromInt(id: Int): RadarEntityStatus = when (id) {
            0 -> Found
            1 -> NotFound
            2 -> Lost
            else -> throw IllegalArgumentException("RadarEntityStatus getType Argument is Illegal")
        }
    }
}
