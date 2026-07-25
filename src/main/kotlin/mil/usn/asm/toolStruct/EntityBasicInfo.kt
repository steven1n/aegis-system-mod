package mil.usn.asm.toolStruct

import java.io.Serializable
import mil.usn.asm.radarEntity.Ally

/**
 * 挂在被追踪实体上的一小块雷达身份信息：它的航迹号、敌我判定、以及（如果它被并入
 * 编队的话）所属编队的航迹号。
 *
 * 这是雷达系统与实体之间的连接件——`SingleServerRadarEntityData` 持有它，改敌我
 * 状态时会同步刷进搭乘者列表里的每一份。
 *
 * **注意 [equals]/[hashCode] 只看 [trackNo]**，刻意覆盖掉 data class 的默认实现：
 * 航迹号是身份，[ally]/[complexTrackNo] 是会变的状态，不参与相等判定。
 */
data class EntityBasicInfo(
    val trackNo: Int,
    var ally: Ally,
    var complexTrackNo: Int?,
) : Serializable {

    constructor(trackNo: Int, complexTrackNo: Int?) : this(trackNo, Ally.Unknown, complexTrackNo)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        return trackNo == (other as EntityBasicInfo).trackNo
    }

    override fun hashCode(): Int = trackNo

    companion object {
        private const val serialVersionUID: Long = 0L
    }
}
