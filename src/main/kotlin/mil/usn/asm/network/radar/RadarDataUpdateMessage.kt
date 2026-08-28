package mil.usn.asm.network.radar

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf

class RadarDataUpdateMessage : IMessage {
    constructor() : super()
    constructor(addMEL: Any, UpMEL: Any, delMEL: Any, updateMap: Any) : super()
    override fun fromBytes(buf: ByteBuf) {}
    override fun toBytes(buf: ByteBuf) {}

    companion object : IMessageHandler<RadarDataUpdateMessage, IMessage> {
        override fun onMessage(message: RadarDataUpdateMessage, ctx: MessageContext): IMessage? {
            return null
        }
    }
}
