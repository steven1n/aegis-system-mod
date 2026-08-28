package mil.usn.asm.datalink
import mil.usn.asm.radar.IRadarAntenna
import mil.usn.asm.toolStruct.math.AngleRange
import mil.usn.asm.enums.RadarType

class RadarSystemInfo {
    lateinit var radarType: RadarType
    val radarAntennas: List<IRadarAntenna> = listOf()
    val searchLength: Int = 0
    val isMain: Boolean = false
    val tileCD: mil.usn.asm.machineI.uyk43.TileUYK43_CD? = null
    val bmdExtraRadarInfo: mil.usn.asm.datalink.BmdExtraRadarInfo? = null
    val radarAngles: Array<AngleRange>? = null
    val iff: mil.usn.asm.toolStruct.IFriendIdentification? = null
}
