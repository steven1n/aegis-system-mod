package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.InfinitySlavePorts
import mil.usn.asm.machineI.uyk44.TileUYK44CIWS

class TileUYK43_WCS : TileUYK43(UYK43Type.WCS), CableDevice {
    val cdPort = MasterPort<TileUYK43_WCS, TileUYK43_CD>(
        this,
        listOf(TileUYK43_CD::class.java),
        SignalKind.Gray,
        { it.wcsPort },
    )
    val uyq21Ports = InfinitySlavePorts<TileUYK43_WCS, mil.usn.asm.machineI.uyq21.TileUYQ21>(this)
    val ciwsPorts = InfinitySlavePorts<TileUYK43_WCS, TileUYK44CIWS>(this)
    override val info = CableConnectableInfo(setOf(SignalKind.Gray, SignalKind.White))
    override val portContainer = PortsContainer(this, cdPort, uyq21Ports, ciwsPorts)
    override fun doSomethingPhase() {}
    override fun onUpdate() {}
}
