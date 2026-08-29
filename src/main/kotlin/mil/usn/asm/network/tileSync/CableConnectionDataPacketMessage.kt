package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.serializer.CableConnectionSyncClient

/** Packet 96: one ordered chunk of the GZIP-compressed cable snapshot. */
class CableConnectionDataPacketMessage() : IMessage {
    var packetId: Int = 0
        private set
    var data: ByteArray = ByteArray(0)
        private set

    constructor(packetId: Int, data: ByteArray) : this() {
        this.packetId = packetId
        this.data = data
    }

    override fun fromBytes(buf: ByteBuf) {
        packetId = buf.readInt()
        data = ByteArray(buf.readableBytes())
        buf.readBytes(data)
    }

    override fun toBytes(buf: ByteBuf) {
        buf.writeInt(packetId)
        buf.writeBytes(data)
    }

    companion object : IMessageHandler<CableConnectionDataPacketMessage, IMessage> {
        override fun onMessage(message: CableConnectionDataPacketMessage, ctx: MessageContext): IMessage? {
            val id = message.packetId
            val bytes = message.data.copyOf()
            TickEventManager.onClientTick { CableConnectionSyncClient.receive(id, bytes) }
            return null
        }
    }
}
