package mil.usn.asm.weapon.mk141HMLauncher
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.tileentity.CustomTileEntity
class TileHMLauncher : CustomTileEntity(), CableDevice {
    override val info = mil.usn.asm.cable.CableConnectableInfo(setOf())
}