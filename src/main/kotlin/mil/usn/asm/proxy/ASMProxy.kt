package mil.usn.asm.proxy

import mil.usn.asm.toolStruct.EntityBasicInfo
import net.minecraft.world.World

abstract class ASMProxy {
    val noneAssignEntityType = hashSetOf<String>()
    val dataAddUPIDTr = HashMap<Int, EntityBasicInfo>()
    
    abstract fun init()
    abstract fun callRegisterRenderer()

    open fun onWorldUnload(world: World) = Unit
    open fun showLink11PageNotice(world: World, text: String) = Unit
}
