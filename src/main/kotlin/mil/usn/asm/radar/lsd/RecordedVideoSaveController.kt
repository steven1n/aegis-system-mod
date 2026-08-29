package mil.usn.asm.radar.lsd

import mil.usn.asm.Logger
import mil.usn.asm.radarEntity.recording.RecordingData
import mil.usn.asm.network.isSafeRecordingName
import com.google.gson.Gson
import net.minecraftforge.common.DimensionManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

class RecordedVideoSaveController {
    private val recordedVideoLocation: File by lazy {
        File(DimensionManager.getCurrentSaveRootDirectory(), "AegisSystemMod/Radar")
    }

    fun getAllRecordedDataNames(): List<String> {
        if (!recordedVideoLocation.exists() || !recordedVideoLocation.isDirectory) {
            return emptyList()
        }
        val files = recordedVideoLocation.listFiles() ?: return emptyList()
        return files
            .filter { it.name.endsWith(".json") }
            .map { it.nameWithoutExtension }
    }

    fun saveRecorded(name: String, data: RecordingData) {
        require(isSafeRecordingName(name)) { "recording name must be a safe basename" }
        if (recordedVideoLocation.exists() && !recordedVideoLocation.isDirectory) {
            recordedVideoLocation.delete()
        }
        if (!recordedVideoLocation.exists()) {
            recordedVideoLocation.mkdirs()
        }
        val file = File(recordedVideoLocation, "$name.json")
        file.writeText(gson.toJson(data))
        Logger.info("saved recording data named $name")
    }

    fun saveRecorded(date: Date, data: RecordingData): String {
        val name = "record-at-${dateFormat.format(date)}"
        saveRecorded(name, data)
        return name
    }

    fun getRecorded(name: String): RecordingData? {
        if (!isSafeRecordingName(name)) return null
        if (!recordedVideoLocation.exists() || !recordedVideoLocation.isDirectory) {
            return null
        }
        val file = File(recordedVideoLocation, "$name.json")
        if (!file.exists()) {
            return null
        }
        Logger.info("loading recording data named $name")
        return gson.fromJson(file.readText(), RecordingData::class.java)
    }

    companion object {
        private val gson = Gson()
        private val dateFormat = SimpleDateFormat("yyyy-MM-dd_HH.mm.ss")
    }
}
