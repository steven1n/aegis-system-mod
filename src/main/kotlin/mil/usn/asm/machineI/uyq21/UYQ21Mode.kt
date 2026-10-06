package mil.usn.asm.machineI.uyq21

enum class UYQ21Mode(val id: Int) {
    Missile(1), Gun(2);

    companion object {
        fun fromId(id: Int): UYQ21Mode? = when (id) {
            0 -> null
            1 -> Missile
            2 -> Gun
            else -> throw IllegalArgumentException("$id is not valid UYQ21 mode")
        }
    }
}
