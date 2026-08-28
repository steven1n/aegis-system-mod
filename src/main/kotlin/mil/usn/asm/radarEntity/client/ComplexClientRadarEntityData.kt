package mil.usn.asm.radarEntity.client

import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.vector.Vec3D
import java.io.DataOutput

class ComplexClientRadarEntityData(
    entityName: String,
    status: RadarEntityStatus,
    trNo: Int,
    posBuff0: Vec3D,
    posBuff1: Vec3D,
    timeBuff1: Int,
    var entityCount: Int
) : ClientRadarEntityData(entityName, status, trNo, posBuff0, posBuff1, timeBuff1) {

    override fun updateValuesFromERA() {
        if (erAccess == null) return
        var maxAlly = Ally.Unknown
        for (entity in erAccess!!.entityList) {
            if (entity is SingleClientRadarEntityData && entity.complexTrackNo == this.trNo) {
                // Determine group ally based on singles
                if (entity.ally == Ally.Friend) maxAlly = Ally.Friend
                else if (entity.ally == Ally.Enemy && maxAlly != Ally.Friend) maxAlly = Ally.Enemy
            }
        }
        this.ally = maxAlly
    }

    override fun writeData(output: DataOutput) {
        // Placeholder
    }
}
