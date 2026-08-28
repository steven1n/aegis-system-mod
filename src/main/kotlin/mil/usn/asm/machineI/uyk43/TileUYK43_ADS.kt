package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.SlavePort
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.cable.ICableUpdateTile
import mil.usn.asm.cable.CableDevice

abstract class TileUYK43_ADS : CustomTileEntity(), CableDevice {
    val cdPort: SlavePort<TileUYK43_ADS, TileUYK43_CD>? = null
}
