package mil.usn.asm.radar.lsd

import mil.usn.asm.radarEntity.recording.RadarDataRecorder
import mil.usn.asm.radarEntity.recording.RecordingDataPlayer
import java.util.Date

sealed class LSDMode {
    object ShowRadarOnly : LSDMode()
    class RecordingRadar(val recorder: RadarDataRecorder, val startAt: Date) : LSDMode()
    class RecordedRadar(val player: RecordingDataPlayer, var paused: Boolean) : LSDMode()
}
