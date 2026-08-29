package mil.usn.asm.machineI.uyk43

enum class OperatingMode(val memberID: Int, val modeName: String) {
    Manual(0, "Manual"),
    ManualTarget(1, "ManualTarget"),
    HalfAuto(2, "HalfAuto"),
    FullAuto(3, "FullAuto"),
    BMD(4, "BMD");

    fun isAuto(): Boolean {
        return this === FullAuto || this === HalfAuto
    }

    companion object {
        fun getOperatingModeFromInt(memberID: Int): OperatingMode {
            return values().find { it.memberID == memberID }
                ?: throw IllegalArgumentException("Exception OperatingMode getFromInt : $memberID")
        }
    }
}
