package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.Logger
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.TileEntityMessage

class RequestRadarEnabledMessage : TileEntityMessage {
    constructor() : super()
    constructor(tileCD: TileUYK43_CD) : super(tileCD)

    override fun write(buf: ByteBuf) {}
    override fun read(buf: ByteBuf) {}

    companion object : IMessageHandler<RequestRadarEnabledMessage, IMessage> {
        override fun onMessage(message: RequestRadarEnabledMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.SERVER) return null
            val player = ctx.serverHandler.playerEntity
            TickEventManager.onServerTick {
                if (!ServerPacketGuard.canReadTile(player, message)) return@onServerTick
                val tile = message.getTileEntity(ctx) as? TileUYK43_CD
                if (tile != null) {
                    PacketHandlerASM.sendPacketEPM(
                        RadarEnabledMessage(tile, tile.getThisRadarEnabled()),
                        player,
                    )
                } else {
                    Logger.error("RequestRadarEnabledMessage: ${message.pos} is not TileCD")
                }
            }
            return null
        }
    }
}
