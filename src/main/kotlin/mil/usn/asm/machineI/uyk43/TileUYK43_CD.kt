package mil.usn.asm.machineI.uyk43

import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import mil.usn.asm.cable.CableDevice

class TileUYK43_CD : TileUYK43(UYK43Type.CD), CableDevice {
    fun getThisRadarEnabled(): Boolean = false
    var erAccess: ServerEntityRadarAccess? = null
    
    override fun doResetPhase() {}
    override fun doConnectPhase() {}
    override fun doSomethingPhase() {}
}
