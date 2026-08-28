package mil.usn.asm.radar.lsd

import mil.usn.asm.gui.GuiId
import mil.usn.asm.radarEntity.recording.RadarDataRecorder
import mil.usn.asm.radarEntity.recording.RecordingDataPlayer
import java.util.Date

sealed class LSDMode(val guiId: GuiId, val name: String) {

    class RecordedRadar(val player: RecordingDataPlayer) : LSDMode(GuiId.RecordedRadar, "recorded") {
        var paused: Boolean = false
            internal set
    }

    class RecordingRadar(var recorder: RadarDataRecorder) : LSDMode(GuiId.RecordingRadar, "recording") {
        val startAt: Date = Date()
    }

    object ShowRadarOnly : LSDMode(GuiId.EntityRadar, "radar")
}
