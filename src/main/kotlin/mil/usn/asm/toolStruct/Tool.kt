package mil.usn.asm.toolStruct

object Tool {
    val INSTANCE = this
    fun getAngFromMeta_Math(meta: Int): Double {
        return (meta * 90).toDouble()
    }
}
