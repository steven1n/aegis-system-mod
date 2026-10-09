package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B

/** Original packet 70 body, admitted for CIWS S2C only. */
class RotateONOFFMessage : TileEntityMessage {
    var rotating = false
        private set
    constructor() : super()
    constructor(tile: TileCIWSBlock1B, rotating: Boolean) : super(tile) { this.rotating = rotating }
    override fun read(buf: ByteBuf) {
        require(buf.readableBytes() >= 1)
        rotating = buf.readBoolean()
    }
    override fun write(buf: ByteBuf) { buf.writeBoolean(rotating) }

    companion object : IMessageHandler<RotateONOFFMessage, IMessage> {
        override fun onMessage(message: RotateONOFFMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            val receiptWorld = runCatching { ctx.currentWorld }.getOrNull() ?: return null
            TickEventManager.onClientTick {
                CIWSMessageGuard.apply(receiptWorld, { runCatching { ctx.currentWorld }.getOrNull() },
                    message.pos, message.actsPos == null) { it.applyClientRotate(message.rotating) }
            }
            return null
        }
    }
}
