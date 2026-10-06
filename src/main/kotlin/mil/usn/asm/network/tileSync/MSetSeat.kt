package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import mil.usn.asm.block.seat.client.SeatClientSync
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.network.requireReadableBytes
import mil.usn.asm.toolStruct.ISeat

/** Original Packet68: Tile header then seat index -1 and runtime entity ID. */
class MSetSeat : TileEntityMessage {
    var seatId: Int = -1
        private set
    var seatEntityID: Int = 0
        private set
    internal val isNormalAssociation: Boolean
        get() = actsPos == null && seatId == -1 && seatEntityID > 0

    constructor() : super()
    constructor(tile: ISeat, entityId: Int) : super(requireNotNull(tile.seatTile)) {
        seatEntityID = entityId
    }

    override fun read(buf: ByteBuf) {
        buf.requireReadableBytes(8, "seat association")
        seatId = buf.readInt()
        seatEntityID = buf.readInt()
    }

    override fun write(buf: ByteBuf) {
        buf.writeInt(seatId)
        buf.writeInt(seatEntityID)
    }

    companion object : IMessageHandler<MSetSeat, IMessage> {
        override fun onMessage(message: MSetSeat, ctx: MessageContext): IMessage? {
            if (ctx.side == Side.CLIENT && message.isNormalAssociation) {
                val receiptWorld = runCatching { ctx.currentWorld }.getOrNull() ?: return null
                TickEventManager.onClientTick { SeatClientSync.receive(receiptWorld, message.pos, message.seatEntityID) }
            }
            return null
        }
    }
}
