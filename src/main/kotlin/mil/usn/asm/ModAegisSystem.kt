package mil.usn.asm
class ModAegisSystem {
    companion object {
        val proxy: Any = object {
            fun getDataAddUPIDTr(): java.util.HashMap<Int, mil.usn.asm.toolStruct.EntityBasicInfo> = java.util.HashMap()
        }
        
        val INSTANCE = ModAegisSystem()
    }
}
