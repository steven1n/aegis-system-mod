package mil.usn.asm.proxy

abstract class ASMProxy {
    val noneAssignEntityType = hashSetOf<String>()
    
    abstract fun init()
    abstract fun callRegisterRenderer()
}
