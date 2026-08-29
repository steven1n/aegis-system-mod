package mil.usn.asm.machineI.other

import mil.usn.asm.cable.CableDevice
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.cable.CableConnectableInfo

class TileUYK44SurfaceRadar : CustomTileEntity(), CableDevice {
    override val info = CableConnectableInfo(setOf())
    override fun doResetPhase() {}
    override fun doConnectPhase() {}
    override fun doSomethingPhase() {}
}
