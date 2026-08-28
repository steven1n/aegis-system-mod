package mil.usn.asm.radar

import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.Entity

interface IRadarAntenna {
    fun canSeeEntityAt(pos: Vec3D, entity: Entity): Boolean
}
