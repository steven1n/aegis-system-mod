package mil.usn.asm.machineO.bmdRUHF

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.machineO.bmd.TileBMD
import net.minecraft.util.AxisAlignedBB

class TileBMDR : TileBMD() {
    init { angleSPD = 18f }

    override val info: CableConnectableInfo
        get() = BlockBMDR.getConnectableInfo(pos)

    override fun initEntity() {
        TickEventManager.setUpdate()
        super.validate()
    }

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB = AxisAlignedBB.getBoundingBox(
        xCoord - 0.3, yCoord.toDouble(), zCoord - 0.3,
        xCoord + 1.3, yCoord + 2.75, zCoord + 1.3,
    )
}
