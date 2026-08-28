package mil.usn.asm.network.radar

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf

class ClearRadarDataMessage : IMessage {
    override fun fromBytes(buf: ByteBuf) {}
    override fun toBytes(buf: ByteBuf) {}

    companion object : IMessageHandler<ClearRadarDataMessage, IMessage> {
        override fun onMessage(message: ClearRadarDataMessage, ctx: MessageContext): IMessage? {
            return null
        }
    }
}
