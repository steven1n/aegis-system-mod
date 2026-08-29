package mil.usn.asm.radarEntity.recording

import mil.usn.asm.radarEntity.client.ClientEntityRadarAccess

class RecordingDataPlayer(val radarData: ClientEntityRadarAccess, val data: RecordingData) {
    var speed: Int = 1
    private var currentTick = data.intervalTick
    private val iterator = data.frames.iterator()

    fun nextTick(): Boolean {
        currentTick += speed
        while (currentTick >= data.intervalTick) {
            currentTick -= data.intervalTick
            if (!iterator.hasNext()) return true
            val frame = iterator.next()
            if (frame != null) drawFrame(frame)
        }
        return false
    }

    private fun drawFrame(frame: RecordingFrame) {
        frame.addEntities.forEach { radarData.addRadarEntity(it.toRadarEntity()) }
        frame.updateEntities.forEach { 
            radarData.getEntityDataFromTrack(it.trackNo)?.update(it.toRadarEntity())
        }
        frame.removeEntities.forEach { radarData.lostRadarEntityByTrack(it) }

        frame.updatePoints.forEach { radarData.setDebugPoint(it.pointId, mil.usn.asm.vector.Vec3D(it.x, 0.0, it.z), it.name) }
        frame.removePoints.forEach { radarData.removeDebugPoint(it) }
    }
}
