package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf

class RequestRadarEnabledMessage : IMessage {
    override fun fromBytes(buf: ByteBuf) {}
    override fun toBytes(buf: ByteBuf) {}

    companion object : IMessageHandler<RequestRadarEnabledMessage, IMessage> {
        override fun onMessage(message: RequestRadarEnabledMessage, ctx: MessageContext): IMessage? {
            return null
        }
    }
}
