package mil.usn.asm.machineI.uyk43

import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.cable.SlavePort

class TileUYK43_SPY1D : CustomTileEntity(), mil.usn.asm.cable.CableDevice {
    override val info = mil.usn.asm.cable.CableConnectableInfo(setOf())

    val spy1dPort: SlavePort<TileUYK43_SPY1D, mil.usn.asm.radar.TileSPY1D> by lazy {
        SlavePort<TileUYK43_SPY1D, mil.usn.asm.radar.TileSPY1D>(this.pos)
    }
}
