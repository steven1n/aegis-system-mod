package mil.usn.asm.weapon
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.tileentity.CustomTileEntity
abstract class TileNavalGun : CustomTileEntity(), CableDevice {
    enum class FCSType { Type1, Type2 } // Placeholder
    abstract val fcsType: FCSType
}