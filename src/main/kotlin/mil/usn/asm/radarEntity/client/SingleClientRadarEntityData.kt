package mil.usn.asm.radarEntity.client

import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.ISingleRadarEntityData
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.vector.Vec3D
import java.io.DataOutput

class SingleClientRadarEntityData(
    entityName: String,
    status: RadarEntityStatus,
    trNo: Int,
    posBuff0: Vec3D,
    posBuff1: Vec3D,
    timeBuff1: Int,
    override val entityID: Int,
    var complexTrackNo: Int?
) : ClientRadarEntityData(entityName, status, trNo, posBuff0, posBuff1, timeBuff1), ISingleRadarEntityData {

    override fun updateValuesFromERA() {
        if (erAccess == null) return
        val basicInfo = erAccess!!.getEntityBasicInfo(entityID)
        if (basicInfo != null) {
            this.ally = basicInfo.ally
            this.complexTrackNo = basicInfo.complexTrackNo
        }
    }

    override fun writeData(output: DataOutput) {
        // Placeholder
    }
}
