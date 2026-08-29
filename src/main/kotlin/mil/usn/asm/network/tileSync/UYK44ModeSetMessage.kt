package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk44.TileUYK44
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.ServerTileAction
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.tileentity.sendToLoadingPlayers

class UYK44ModeSetMessage : TileEntityMessage {
    var mode: UYK44Type = UYK44Type.None

    constructor() : super()
    constructor(tile: TileUYK44, mode: UYK44Type) : super(tile) {
        this.mode = mode
    }

    override fun read(buf: ByteBuf) {
        val ordinal = buf.readInt()
        val values = UYK44Type.values()
        mode = if (ordinal in values.indices) values[ordinal] else UYK44Type.None
    }

    override fun write(buf: ByteBuf) {
        buf.writeInt(mode.ordinal)
    }

    companion object : IMessageHandler<UYK44ModeSetMessage, IMessage> {
        override fun onMessage(message: UYK44ModeSetMessage, ctx: MessageContext): IMessage? {
            if (ctx.side == Side.SERVER) {
                val player = ctx.serverHandler.playerEntity
                TickEventManager.onServerTick {
                    if (!ServerPacketGuard.canMutateTile(player, message, ServerTileAction.MODE_CHANGE)) {
                        return@onServerTick
                    }
                    val tile = message.getTileEntity(ctx) as? TileUYK44 ?: return@onServerTick
                    tile.sendToLoadingPlayers(message)
                    tile.mode = message.mode
                }
            } else if (ctx.side == Side.CLIENT) {
                TickEventManager.onClientTick {
                    val tile = message.getTileEntity(ctx) as? TileUYK44 ?: return@onClientTick
                    tile.mode = message.mode
                }
            }
            return null
        }
    }
}
