package mil.usn.asm.datalink

import mil.usn.asm.enums.RadarType
import mil.usn.asm.radar.IRadarAntenna
import mil.usn.asm.toolStruct.IFriendIdentification
import mil.usn.asm.toolStruct.math.AngleRange

/**
 * 一个雷达系统的完整配置信息，由 CD (TileUYK43_CD) 组装后传入 EntityRadar.updateRadar()。
 * 每个 RadarSystemInfo 代表一部已连接并启用的雷达。
 */
class RadarSystemInfo {
    lateinit var radarType: RadarType
    var radarAntennas: List<IRadarAntenna> = listOf()
    var searchLength: Int = 0
    var isMain: Boolean = false
    var tileCD: mil.usn.asm.machineI.uyk43.TileUYK43_CD? = null
    var bmdExtraRadarInfo: BmdExtraRadarInfo? = null
    var radarAngles: Array<AngleRange>? = null
    var iff: IFriendIdentification? = null
}
