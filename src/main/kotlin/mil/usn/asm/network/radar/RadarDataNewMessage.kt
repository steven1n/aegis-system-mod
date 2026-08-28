package mil.usn.asm.network.radar

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf

class RadarDataNewMessage : IMessage {
    constructor() : super()
    constructor(arg1: Any, arg2: Any, arg3: Any) : super()
    override fun fromBytes(buf: ByteBuf) {}
    override fun toBytes(buf: ByteBuf) {}

    companion object : IMessageHandler<RadarDataNewMessage, IMessage> {
        override fun onMessage(message: RadarDataNewMessage, ctx: MessageContext): IMessage? {
            return null
        }
    }
}
