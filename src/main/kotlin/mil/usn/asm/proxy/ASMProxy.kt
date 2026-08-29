package mil.usn.asm.proxy

import mil.usn.asm.toolStruct.EntityBasicInfo

abstract class ASMProxy {
    val noneAssignEntityType = hashSetOf<String>()
    val dataAddUPIDTr = HashMap<Int, EntityBasicInfo>()
    
    abstract fun init()
    abstract fun callRegisterRenderer()
}
