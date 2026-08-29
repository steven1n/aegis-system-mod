package mil.usn.asm.network.radar

import mil.usn.asm.AegisSystemMod

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.ModAegisSystem

class ClearRadarDataMessage : IMessage {
    override fun fromBytes(buf: ByteBuf) {}
    override fun toBytes(buf: ByteBuf) {}

    companion object : IMessageHandler<ClearRadarDataMessage, IMessage> {
        override fun onMessage(message: ClearRadarDataMessage, ctx: MessageContext): IMessage? {
            val proxy = AegisSystemMod.proxy as? mil.usn.asm.proxy.ASMClientProxy ?: return null
            proxy.radarData.onRadarDataNewMessage(emptyList(), emptyList(), null)
            return null
        }
    }
}
