package mil.usn.asm.radar.ops24b

import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.enums.RadarType
import mil.usn.asm.radar.TileSurfaceRadarBase
import mil.usn.asm.vector.Vec3D
import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.entity.Entity
import net.minecraft.util.AxisAlignedBB
import kotlin.math.sqrt

class TileOPS24B : TileSurfaceRadarBase() {
    override val powerName: String = "Radar"
    override val radarType: RadarType = RadarType.OPS24B

    override fun canSeeEntityAt(pos: Vec3D, entity: Entity): Boolean {
        if (!this.rotateONOFF) return false
        
        var maxlongOPS = (26.06 + 4.12 * Math.sqrt(pos.y - 62)) * 1000
        if (maxlongOPS > 30000.0) {
            maxlongOPS = 30000.0
        }

        val entlong = kotlin.math.sqrt((pos.x - this.xCoord) * (pos.x - this.xCoord) + (pos.y - this.yCoord) * (pos.y - this.yCoord) + (pos.z - this.zCoord) * (pos.z - this.zCoord))
        if (entlong < 20) return false
        
        if (entlong > maxlongOPS) return false
        
        val center = Vec3D(this.xCoord + 0.5, this.yCoord + 1.25, this.zCoord + 0.5)
        return this.worldObj?.rayTraceBlocks(center.toVec3(), pos.toVec3()) == null
    }

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB {
        return AxisAlignedBB.getBoundingBox(
            xCoord - 1.0, yCoord.toDouble(), zCoord - 1.0,
            xCoord + 2.0, yCoord + 3.0, zCoord + 2.0
        )
    }
}
