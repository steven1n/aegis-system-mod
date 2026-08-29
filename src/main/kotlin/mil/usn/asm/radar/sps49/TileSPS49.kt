package mil.usn.asm.radar.sps49

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.enums.RadarType
import mil.usn.asm.radar.TileSurfaceRadarBase
import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.Entity
import net.minecraft.util.AxisAlignedBB
import kotlin.math.sqrt

class TileSPS49 : TileSurfaceRadarBase() {
    override val powerName = "Radar"

    override val radarType: RadarType = RadarType.SPS49

    override val info: CableConnectableInfo
        get() = CableConnectableInfo(setOf(SignalKind.White))

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB {
        return AxisAlignedBB.getBoundingBox(
            xCoord.toDouble() - 3.15,
            yCoord.toDouble(),
            zCoord.toDouble() - 3.15,
            xCoord.toDouble() + 4.15,
            yCoord.toDouble() + 6.3,
            zCoord.toDouble() + 4.15
        )
    }

    override fun canSeeEntityAt(pos: Vec3D, entity: Entity): Boolean {
        if (!rotateONOFF) return false

        var maxlongOPS = (26.06 + 4.12 * sqrt(pos.y - 62.0)) * 1000.0
        if (maxlongOPS > 30000.0) {
            maxlongOPS = 30000.0
        }

        val entlong = pos.minus(Vec3D(xCoord.toDouble() + 0.5, yCoord.toDouble() + 1.25, zCoord.toDouble() + 0.5)).norm
        if (entlong < 20.0) return false
        
        if (entlong > maxlongOPS) return false

        return worldObj.rayTraceBlocks(
            Vec3D(xCoord.toDouble() + 0.5, yCoord.toDouble() + 1.25, zCoord.toDouble() + 0.5).toVec3(),
            pos.toVec3()
        ) == null
    }
}
