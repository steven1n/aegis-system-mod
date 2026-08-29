package mil.usn.asm.radarEntity.recording

import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.radarEntity.debugPoint.DebugPointData
import mil.usn.asm.radarEntity.debugPoint.DebugPointInfo

class RadarDataRecorder {
    private val frames = mutableListOf<RecordingFrame?>()
    private var currentTime = -1

    private var removeEntities = mutableListOf<Int>()
    private var removePoints = mutableListOf<String>()
    private var addEntities = mutableListOf<RecordingRadarEntity>()
    private var updateEntities = mutableListOf<RecordingRadarEntity>()
    private var updatePoints = mutableListOf<RecordingPoint>()

    fun onSendPacket(
        era: ServerEntityRadarAccess,
        addMEL: List<ServerRadarEntityData>,
        upMEL: List<ServerRadarEntityData>,
        delMEL: List<ServerRadarEntityData>,
        updateMap: Map<String, DebugPointData?>
    ) {
        if (shouldSaveRecordingData()) return

        if (currentTime == -1) {
            // First tick: snapshot everything
            addEntities.addAll(era.entityList.map { RecordingRadarEntity(it) })
            updatePoints.addAll(era.getAllDebugPoint().map { 
                RecordingPoint(it.id, it.pos.x, it.pos.y, it.name) // assuming x, z here mapped to vector
            })
            currentTime = 0
            saveFrame()
            resetData()
        } else {
            currentTime += 10
            
            removeEntities.addAll(delMEL.map { it.trNo })
            addEntities.addAll(addMEL.map { RecordingRadarEntity(it) })
            updateEntities.addAll(upMEL.map { RecordingRadarEntity(it) })

            for ((key, value) in updateMap) {
                if (value == null) {
                    removePoints.add(key)
                } else {
                    updatePoints.add(RecordingPoint(value.id, value.pos.x, value.pos.z, value.name))
                }
            }

            while (currentTime >= 50) {
                currentTime -= 50
                removeDuplicates()
                saveFrame()
                resetData()
                if (shouldSaveRecordingData()) return
            }
        }
    }

    private fun removeDuplicates() {
        addEntities.removeAll { removeEntities.contains(it.trackNo) }
        updateEntities.removeAll { removeEntities.contains(it.trackNo) }
        updatePoints.removeAll { removePoints.contains(it.pointId) }

        // Deduplicate update points by pointId
        updatePoints = updatePoints.associateBy { it.pointId }.values.toMutableList()

        // Deduplicate update entities by trackNo
        val upMap = updateEntities.associateBy { it.trackNo }.toMutableMap()

        // Update initial added entities if they are also updated
        for (i in addEntities.indices) {
            val entity = addEntities[i]
            val updated = upMap[entity.trackNo]
            if (updated != null) {
                addEntities[i] = updated
                upMap.remove(entity.trackNo)
            }
        }

        updateEntities = upMap.values.toMutableList()
    }

    private fun saveFrame() {
        if (removeEntities.isEmpty() && removePoints.isEmpty() && addEntities.isEmpty() && updateEntities.isEmpty() && updatePoints.isEmpty()) {
            frames.add(null)
        } else {
            frames.add(RecordingFrame(removeEntities.toList(), removePoints.toList(), addEntities.toList(), updateEntities.toList(), updatePoints.toList()))
        }
    }

    private fun resetData() {
        removeEntities.clear()
        removePoints.clear()
        addEntities.clear()
        updateEntities.clear()
        updatePoints.clear()
    }

    private fun shouldSaveRecordingData(): Boolean = frames.size >= 1000

    fun saveRecordingData(): RecordingData {
        return RecordingData(frames.toList(), 50)
    }
}
