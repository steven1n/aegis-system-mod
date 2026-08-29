package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.serializer.CableConnectionSyncServer

/** Packet 99: client request for the latest complete cable snapshot. */
class RequestCableConnectionDataMessage : IMessage {
    override fun fromBytes(buf: ByteBuf) = Unit
    override fun toBytes(buf: ByteBuf) = Unit

    companion object : IMessageHandler<RequestCableConnectionDataMessage, IMessage> {
        override fun onMessage(message: RequestCableConnectionDataMessage, ctx: MessageContext): IMessage? {
            val player = ctx.serverHandler.playerEntity
            TickEventManager.onServerTick { CableConnectionSyncServer.sendTo(player) }
            return null
        }
    }
}
