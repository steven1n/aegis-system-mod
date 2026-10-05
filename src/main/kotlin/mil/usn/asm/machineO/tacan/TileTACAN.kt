package mil.usn.asm.machineO.tacan

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.tileentity.CustomTileEntity
import net.minecraft.util.AxisAlignedBB

class TileTACAN : CustomTileEntity() {
    var netChannelNum: Int = 1
        set(num) {
            var wrapped = num
            while (wrapped < 0) wrapped += 40
            while (wrapped >= 40) wrapped -= 40
            field = wrapped
        }

    val enabled: Boolean = true

    override fun canUpdate(): Boolean = false

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB = AxisAlignedBB.getBoundingBox(
        xCoord - 0.3, yCoord.toDouble(), zCoord - 0.3,
        xCoord + 1.3, yCoord + 4.0, zCoord + 1.3,
    )
}
