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

    fun writeThisData(output: DataOutput) {
        output.writeByte(this.ally.memberID)
        if (this.complexTrackNo != null) {
            output.writeInt(this.complexTrackNo!!)
        } else {
            output.writeInt(-1)
        }
    }

    companion object {
        fun readThisData(input: java.io.DataInput, entityName: String, status: mil.usn.asm.radarEntity.RadarEntityStatus, trNo: Int, posBuff0: mil.usn.asm.vector.Vec3D, posBuff1: mil.usn.asm.vector.Vec3D, timeBuff1: Int): SingleClientRadarEntityData {
            val allyId = input.readByte().toInt()
            val ally = mil.usn.asm.radarEntity.Ally.values().firstOrNull { it.memberID == allyId } ?: mil.usn.asm.radarEntity.Ally.Unknown
            val cTrNo = input.readInt()
            val inst = SingleClientRadarEntityData(entityName, status, trNo, posBuff0, posBuff1, timeBuff1, -1, if (cTrNo != -1) cTrNo else null)
            inst.ally = ally
            return inst
        }

        fun fromRecording(recording: mil.usn.asm.radarEntity.recording.RecordingRadarEntity): SingleClientRadarEntityData {
            return SingleClientRadarEntityData(
                recording.name, recording.status, recording.trackNo,
                Vec3D(recording.posX, recording.posY, recording.posZ),
                Vec3D(recording.posX, recording.posY, recording.posZ),
                0, -1, recording.complexTrNo
            )
        }
    }
}
