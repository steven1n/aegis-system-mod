package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.machineI.uyk44.TileUYK44
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.network.TileEntityMessage

class UYK44ModeSetMessage : TileEntityMessage {
    var mode: UYK44Type = UYK44Type.None

    constructor() : super()
    constructor(tile: TileUYK44, mode: UYK44Type) : super(tile) {
        this.mode = mode
    }

    override fun read(buf: ByteBuf) {
        mode = UYK44Type.values()[buf.readInt()]
    }

    override fun write(buf: ByteBuf) {
        buf.writeInt(mode.ordinal)
    }

    companion object : IMessageHandler<UYK44ModeSetMessage, IMessage> {
        override fun onMessage(message: UYK44ModeSetMessage, ctx: MessageContext): IMessage? {
            val tile = message.getTileEntity(ctx)
            if (tile is TileUYK44) {
                tile.mode = message.mode
            }
            return null
        }
    }
}
