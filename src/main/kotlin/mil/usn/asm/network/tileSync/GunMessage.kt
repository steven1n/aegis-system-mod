package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.vector.Vec3I
import mil.usn.asm.weapon.ciwsBlock1B.CIWSClientState
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import net.minecraft.world.World

/** Exact NORMAL CIWS client application guard shared by packets 64/67/70/75. */
internal object CIWSMessageGuard {
    fun apply(receiptWorld: World, currentWorld: () -> World?, pos: Vec3I,
              normal: Boolean, action: (TileCIWSBlock1B) -> Unit): Boolean {
        if (!normal || !receiptWorld.isRemote || runCatching(currentWorld).getOrNull() !== receiptWorld ||
            !runCatching { receiptWorld.blockExists(pos.x, pos.y, pos.z) }.getOrDefault(false)) return false
        val tile = runCatching { receiptWorld.getTileEntity(pos.x, pos.y, pos.z) }.getOrNull() as? TileCIWSBlock1B ?: return false
        if (!CIWSClientState.installed(tile, receiptWorld) ||
            tile.xCoord != pos.x || tile.yCoord != pos.y || tile.zCoord != pos.z ||
            runCatching(currentWorld).getOrNull() !== receiptWorld) return false
        action(tile)
        return true
    }
}

/** Original packet 67: Tile header only, one client visual event. */
class GunMessage : TileEntityMessage {
    constructor() : super()
    constructor(tile: TileCIWSBlock1B) : super(tile)
    override fun read(buf: ByteBuf) = Unit
    override fun write(buf: ByteBuf) = Unit

    companion object : IMessageHandler<GunMessage, IMessage> {
        override fun onMessage(message: GunMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            val receiptWorld = runCatching { ctx.currentWorld }.getOrNull() ?: return null
            TickEventManager.onClientTick {
                CIWSMessageGuard.apply(receiptWorld, { runCatching { ctx.currentWorld }.getOrNull() },
                    message.pos, message.actsPos == null) { it.fire() }
            }
            return null
        }
    }
}
