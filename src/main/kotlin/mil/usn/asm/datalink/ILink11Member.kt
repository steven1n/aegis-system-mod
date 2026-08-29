package mil.usn.asm.datalink
interface ILink11Member {
    fun setLink11SettingForcibly(mode: Link11Mode, channel: Int)
    fun getRadarSysteminfo(): RadarSystemInfo
}
