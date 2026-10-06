package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.InfinitySlavePorts
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind

class TileUYK43_ADS : TileUYK43(UYK43Type.ADS), CableDevice {
    val cdPort = SlavePort<TileUYK43_ADS, TileUYK43_CD>(this)
    val lsdPorts = InfinitySlavePorts<TileUYK43_ADS, mil.usn.asm.radar.lsd.TileLSD>(this)
    val uyq21Ports = InfinitySlavePorts<TileUYK43_ADS, mil.usn.asm.machineI.uyq21.TileUYQ21>(this)
    override val info = CableConnectableInfo(setOf(SignalKind.Gray))
    override val portContainer = PortsContainer(this, cdPort, lsdPorts, uyq21Ports)
}
