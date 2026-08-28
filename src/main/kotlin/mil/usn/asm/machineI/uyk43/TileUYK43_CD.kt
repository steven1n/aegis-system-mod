package mil.usn.asm.machineI.uyk43

interface TileUYK43_CD : mil.usn.asm.cable.CableDevice {
    fun getThisRadarEnabled(): Boolean
    val xCoord: Int
    val yCoord: Int
    val zCoord: Int
}
