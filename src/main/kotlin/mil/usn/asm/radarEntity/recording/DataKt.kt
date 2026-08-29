package mil.usn.asm.radarEntity.recording

import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.radarEntity.client.ClientRadarEntityData
import mil.usn.asm.radarEntity.client.ComplexClientRadarEntityData
import mil.usn.asm.radarEntity.client.SingleClientRadarEntityData
import mil.usn.asm.radarEntity.server.ComplexServerRadarEntityData
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.radarEntity.server.SingleServerRadarEntityData

data class RecordingData(val frames: List<RecordingFrame?>, val intervalTick: Int)

data class RecordingFrame(
    val removeEntities: List<Int>,
    val removePoints: List<String>,
    val addEntities: List<RecordingRadarEntity>,
    val updateEntities: List<RecordingRadarEntity>,
    val updatePoints: List<RecordingPoint>
)

data class RecordingPoint(
    val pointId: String,
    val x: Double,
    val z: Double,
    val name: String
)

data class RecordingRadarEntity(
    val trackNo: Int,
    val posX: Double,
    val posY: Double,
    val posZ: Double,
    val motionX: Double,
    val motionZ: Double,
    val name: String,
    val ally: Ally,
    val status: RadarEntityStatus,
    val complexTrNo: Int?,
    val complexElements: Set<Int>?
) {
    fun toRadarEntity(): ClientRadarEntityData {
        return if (complexElements != null) {
            ComplexClientRadarEntityData.fromRecording(this)
        } else {
            SingleClientRadarEntityData.fromRecording(this)
        }
    }

    constructor(data: ServerRadarEntityData) : this(
        trackNo = data.trNo,
        posX = if (data.entityPos.x.isNaN()) 0.0 else data.entityPos.x,
        posY = if (data.entityPos.y.isNaN()) 0.0 else data.entityPos.y,
        posZ = if (data.entityPos.z.isNaN()) 0.0 else data.entityPos.z,
        motionX = if (data.motion.x.isNaN()) 0.0 else data.motion.x,
        motionZ = if (data.motion.z.isNaN()) 0.0 else data.motion.z,
        name = data.entityName,
        ally = data.ally,
        status = data.status,
        complexTrNo = if (data is SingleServerRadarEntityData) data.registerComplex?.trNo else null,
        complexElements = if (data is ComplexServerRadarEntityData) data.entityList.map { it.trNo }.toSet() else null
    )
}
