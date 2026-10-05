package mil.usn.asm.machineI.cicClearBoard

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.tileentity.CustomTileEntity
import net.minecraft.util.AxisAlignedBB

class TileClearBoard : CustomTileEntity() {
    override fun canUpdate(): Boolean = false

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB = AxisAlignedBB.getBoundingBox(
        xCoord - 1.0, yCoord - 0.5, zCoord - 1.0,
        xCoord + 2.0, yCoord + 1.05, zCoord + 2.0,
    )
}
