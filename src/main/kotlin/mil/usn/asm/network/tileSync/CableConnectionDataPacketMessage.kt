package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.serializer.CableConnectionSyncClient
import mil.usn.asm.network.NetworkPayloadLimits
import mil.usn.asm.network.readRemainingBytes
import mil.usn.asm.network.requireReadableBytes
import net.minecraft.client.Minecraft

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
        buf.requireReadableBytes(4, "cable packet id")
        packetId = buf.readInt()
        data = buf.readRemainingBytes(NetworkPayloadLimits.CABLE_CHUNK_BYTES, "cable chunk")
    }

    override fun toBytes(buf: ByteBuf) {
        buf.writeInt(packetId)
        buf.writeBytes(data)
    }

    companion object : IMessageHandler<CableConnectionDataPacketMessage, IMessage> {
        override fun onMessage(message: CableConnectionDataPacketMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            val id = message.packetId
            val bytes = message.data.copyOf()
            val receiptWorld = Minecraft.getMinecraft().theWorld ?: return null
            TickEventManager.onClientTick { CableConnectionSyncClient.receive(receiptWorld, id, bytes) }
            return null
        }
    }
}
