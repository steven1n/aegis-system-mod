package mil.usn.asm.proxy

import mil.usn.asm.toolStruct.EntityBasicInfo
import net.minecraft.world.World
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B

abstract class ASMProxy {
    val noneAssignEntityType = hashSetOf<String>()
    val dataAddUPIDTr = HashMap<Int, EntityBasicInfo>()
    
    abstract fun init()
    abstract fun callRegisterRenderer()

    open fun onWorldUnload(world: World) = Unit
    open fun showLink11PageNotice(world: World, text: String) = Unit
    open fun applyCIWSSnapshot(tile: TileCIWSBlock1B, packet: S35PacketUpdateTileEntity) = Unit
    open fun showCIWSFire(tile: TileCIWSBlock1B) = Unit
    open fun playCIWSSound(world: World, x: Int, y: Int, z: Int, event: String) = Unit
}
