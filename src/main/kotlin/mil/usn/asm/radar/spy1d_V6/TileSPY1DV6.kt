package mil.usn.asm.radar.spy1d_V6

import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.radar.TileSPY1D
import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.util.AxisAlignedBB

class TileSPY1DV6 : TileSPY1D() {
    override val powerName = "SPY-1D Radar"

    override val info: CableConnectableInfo
        get() = CableConnectableInfo(setOf(SignalKind.White))

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB {
        return AxisAlignedBB.getBoundingBox(
            xCoord.toDouble() - 2.0,
            yCoord.toDouble() - 2.0,
            zCoord.toDouble() - 2.0,
            xCoord.toDouble() + 3.0,
            yCoord.toDouble() + 3.0,
            zCoord.toDouble() + 3.0
        )
    }
}
