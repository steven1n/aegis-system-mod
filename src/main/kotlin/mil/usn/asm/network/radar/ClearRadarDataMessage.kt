package mil.usn.asm.network.radar

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.Logger
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.ServerTileAction
import mil.usn.asm.network.TileEntityMessage

/** Packet 49: an authorized operator clears the selected CD's server radar picture. */
class ClearRadarDataMessage : TileEntityMessage {
    constructor() : super()
    constructor(tileCD: TileUYK43_CD) : super(tileCD)

    override fun read(buf: ByteBuf) = Unit
    override fun write(buf: ByteBuf) = Unit

    companion object : IMessageHandler<ClearRadarDataMessage, IMessage> {
        override fun onMessage(message: ClearRadarDataMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.SERVER) return null
            val player = ctx.serverHandler.playerEntity
            TickEventManager.onServerTick {
                if (!ServerPacketGuard.canMutateTile(player, message, ServerTileAction.RADAR_CLEAR)) {
                    return@onServerTick
                }
                val tile = message.getTileEntity(ctx) as? TileUYK43_CD
                if (tile == null) {
                    Logger.error("ClearRadarDataMessage: ${message.pos} is not TileCD")
                    return@onServerTick
                }
                val access = tile.erAccess
                access.clearRadarData()
                access.shareRequestedEDP.forEach(access::sendRadarDataNewMessageTo)
            }
            return null
        }
    }
}
