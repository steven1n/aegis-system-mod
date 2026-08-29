package mil.usn.asm.radarEntity.client

import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.IComplexRadarEntityData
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
    var elementsCount: Int
) : ClientRadarEntityData(entityName, status, trNo, posBuff0, posBuff1, timeBuff1), IComplexRadarEntityData {

    override fun updateValuesFromERA() {
        // Placeholder for complex ERA updates
    }

    fun writeThisData(output: DataOutput) {
        output.writeInt(this.elementsCount)
        output.writeByte(this.ally.memberID)
    }

    companion object {
        fun readThisData(input: java.io.DataInput, entityName: String, status: mil.usn.asm.radarEntity.RadarEntityStatus, trNo: Int, posBuff0: mil.usn.asm.vector.Vec3D, posBuff1: mil.usn.asm.vector.Vec3D, timeBuff1: Int): ComplexClientRadarEntityData {
            val elementsCount = input.readInt()
            val allyId = input.readByte().toInt()
            val ally = mil.usn.asm.radarEntity.Ally.values().firstOrNull { it.memberID == allyId } ?: mil.usn.asm.radarEntity.Ally.Unknown
            val inst = ComplexClientRadarEntityData(entityName, status, trNo, posBuff0, posBuff1, timeBuff1, elementsCount)
            inst.ally = ally
            return inst
        }

        fun fromRecording(recording: mil.usn.asm.radarEntity.recording.RecordingRadarEntity): ComplexClientRadarEntityData {
            return ComplexClientRadarEntityData(
                recording.name, recording.status, recording.trackNo,
                Vec3D(recording.posX, recording.posY, recording.posZ),
                Vec3D(recording.posX, recording.posY, recording.posZ),
                0, recording.complexElements?.size ?: 0
            )
        }
    }
}
