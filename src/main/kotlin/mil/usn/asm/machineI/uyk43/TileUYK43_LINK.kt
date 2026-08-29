package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.SlavePort

class TileUYK43_LINK : TileUYK43(UYK43Type.LINK), CableDevice {
    val cdPort = SlavePort<TileUYK43_LINK, TileUYK43_CD>(this)
    override val info = CableConnectableInfo(setOf(SignalKind.Gray, SignalKind.White))
    override val portContainer = PortsContainer(this, cdPort)
    override fun doSomethingPhase() {}
    override fun onUpdate() {}
}
