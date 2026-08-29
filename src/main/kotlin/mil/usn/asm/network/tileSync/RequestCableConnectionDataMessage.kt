package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.serializer.CableConnectionSyncServer
import mil.usn.asm.network.ServerPacketRateLimits

/** Packet 99: client request for the latest complete cable snapshot. */
class RequestCableConnectionDataMessage : IMessage {
    override fun fromBytes(buf: ByteBuf) {
        require(!buf.isReadable) { "request-cable packet must have an empty payload" }
    }
    override fun toBytes(buf: ByteBuf) = Unit

    companion object : IMessageHandler<RequestCableConnectionDataMessage, IMessage> {
        override fun onMessage(message: RequestCableConnectionDataMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.SERVER) return null
            val player = ctx.serverHandler.playerEntity
            TickEventManager.onServerTick {
                if (ServerPacketRateLimits.allowCableSnapshot(player)) {
                    CableConnectionSyncServer.sendTo(player)
                }
            }
            return null
        }
    }
}
