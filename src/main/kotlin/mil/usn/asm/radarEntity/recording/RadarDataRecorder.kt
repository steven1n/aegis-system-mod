package mil.usn.asm.radarEntity.recording

interface RadarDataRecorder {
    fun onSendPacket(era: Any?, added: Any?, updated: Any?, deleted: Any?, map: Any?)
}
