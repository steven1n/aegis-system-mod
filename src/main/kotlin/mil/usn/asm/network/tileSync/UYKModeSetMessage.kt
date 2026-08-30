package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.ServerTileAction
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
            if (ctx.side == Side.SERVER) {
                val player = ctx.serverHandler.playerEntity
                TickEventManager.onServerTick {
                    if (!ServerPacketGuard.canMutateTile(player, message, ServerTileAction.MODE_CHANGE)) {
                        return@onServerTick
                    }
                    val tile = message.getTileEntity(ctx) as? TileUYK43 ?: return@onServerTick
                    tile.mode = message.mode
                    val installed = message.getTileEntity(ctx) as? TileUYK43 ?: return@onServerTick
                    if (installed.mode == message.mode) installed.sendToLoadingPlayers(message)
                }
            } else if (ctx.side == Side.CLIENT) {
                TickEventManager.onClientTick {
                    val tile = message.getTileEntity(ctx) as? TileUYK43 ?: return@onClientTick
                    tile.mode = message.mode
                }
            }
            return null
        }
    }
}
