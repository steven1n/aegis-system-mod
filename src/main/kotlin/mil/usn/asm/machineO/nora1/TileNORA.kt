package mil.usn.asm.machineO.nora1
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.tileentity.CustomTileEntity
class TileNORA : CustomTileEntity(), CableDevice {
    override val info = mil.usn.asm.cable.CableConnectableInfo(setOf())
}