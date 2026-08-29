package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.tileentity.sendToLoadingPlayers
import cpw.mods.fml.relauncher.Side

class UYKModeSetMessage : TileEntityMessage {
    var mode: UYK43Type = UYK43Type.None

    constructor() : super()
    
    constructor(tile: TileUYK43, mode: UYK43Type) : super(tile) {
        this.mode = mode
    }

    override fun read(buf: ByteBuf) {
        
        val ordinal = buf.readInt()
        val values = UYK43Type.values()
        this.mode = if (ordinal in values.indices) values[ordinal] else UYK43Type.None
    }

    override fun write(buf: ByteBuf) {
        
        buf.writeInt(mode.ordinal)
    }

    companion object : IMessageHandler<UYKModeSetMessage, IMessage> {
        override fun onMessage(message: UYKModeSetMessage, ctx: MessageContext): IMessage? {
            val tile = message.getTileEntity(ctx)
            if (tile is TileUYK43) {
                if (ctx.side == Side.SERVER) {
                    tile.sendToLoadingPlayers(message)
                }
                tile.mode = message.mode
            }
            return null
        }
    }
}
