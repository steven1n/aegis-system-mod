package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.SlavePort
import mil.usn.asm.cable.CableDevice

class TileUYK43_ADS : TileUYK43(UYK43Type.ADS), CableDevice {
    val cdPort = SlavePort<TileUYK43_CD, TileUYK43_ADS>(this.pos)
    // uyq21Ports, radarPort... to be added when needed.
}
