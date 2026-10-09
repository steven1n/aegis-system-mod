package mil.usn.asm.display

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.AxisAlignedBB

/** No-argument, non-ticking render anchor; the installed Block supplies display identity. */
class TileMissileDisplay : TileEntity() {
    override fun canUpdate(): Boolean = false

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB {
        val world = worldObj ?: return AxisAlignedBB.getBoundingBox(xCoord.toDouble(), yCoord.toDouble(), zCoord.toDouble(),
                xCoord + 1.0, yCoord + 1.0, zCoord + 1.0)
        val kind = MissileDisplayCatalog.kindFor(world.getBlock(xCoord, yCoord, zCoord))
            ?: return AxisAlignedBB.getBoundingBox(xCoord.toDouble(), yCoord.toDouble(), zCoord.toDouble(),
                xCoord + 1.0, yCoord + 1.0, zCoord + 1.0)
        val bounds = MissileDisplayGeometry.renderBounds(kind, world.getBlockMetadata(xCoord, yCoord, zCoord))
        return AxisAlignedBB.getBoundingBox(
            xCoord + bounds.minX, yCoord + bounds.minY, zCoord + bounds.minZ,
            xCoord + bounds.maxX, yCoord + bounds.maxY, zCoord + bounds.maxZ,
        )
    }
}
