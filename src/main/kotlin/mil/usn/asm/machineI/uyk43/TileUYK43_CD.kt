package mil.usn.asm.machineI.uyk43

interface TileUYK43_CD : mil.usn.asm.cable.CableDevice {
    fun getThisRadarEnabled(): Boolean
    val erAccess: mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
    val xCoord: Int
    val yCoord: Int
    val zCoord: Int
}
