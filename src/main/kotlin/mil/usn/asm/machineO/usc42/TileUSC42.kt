package mil.usn.asm.machineO.usc42
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.tileentity.CustomTileEntity
class TileUSC42 : CustomTileEntity(), CableDevice {
    override val info = mil.usn.asm.cable.CableConnectableInfo(setOf())
}