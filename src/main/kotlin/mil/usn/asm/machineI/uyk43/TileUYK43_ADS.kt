package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.InfinitySlavePorts
import mil.usn.asm.cable.CableDevice

class TileUYK43_ADS : TileUYK43(UYK43Type.ADS), CableDevice {
    val cdPort = SlavePort<TileUYK43_ADS, TileUYK43_CD>(this)
    val lsdPorts = InfinitySlavePorts<TileUYK43_ADS, mil.usn.asm.radar.lsd.TileLSD>(this)
}
