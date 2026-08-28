package mil.usn.asm.gui

enum class GuiId {
    Any,
    EntityRadar,
    UYQ21EntryGui,
    TargetEntity,
    VLSPage0,
    VLSPage1,
    TargetPos,
    TargetTrNo,
    Power,
    UYK43,
    UYK44,
    RadarCommand,
    RecordedRadar,
    RecordingRadar,
    WaypointSet,
    GunManualFire;

    val id: Int get() = this.ordinal

    companion object {
        fun getById(id: Int): GuiId? = values().find { it.id == id }
    }
}
