package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.network.PacketHandlerASM

class RUYKMode : TileEntityMessage {
    constructor() : super()
    constructor(tile: TileUYK43) : super(tile)
    constructor(tile: mil.usn.asm.machineI.uyk44.TileUYK44) : super(tile)

    override fun read(buf: io.netty.buffer.ByteBuf) {}
    override fun write(buf: io.netty.buffer.ByteBuf) {}

    companion object : IMessageHandler<RUYKMode, IMessage> {
        override fun onMessage(message: RUYKMode, ctx: MessageContext): IMessage? {
            val tile = message.getTileEntity(ctx)
            if (tile is TileUYK43) {
                return UYKModeSetMessage(tile, tile.mode)
            } else if (tile is mil.usn.asm.machineI.uyk44.TileUYK44) {
                return UYK44ModeSetMessage(tile, tile.mode)
            }
            return null
        }
    }
}
