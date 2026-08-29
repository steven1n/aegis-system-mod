package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.TileEntityMessage

class RUYKMode : TileEntityMessage {
    constructor() : super()
    constructor(tile: TileUYK43) : super(tile)
    constructor(tile: mil.usn.asm.machineI.uyk44.TileUYK44) : super(tile)

    override fun read(buf: io.netty.buffer.ByteBuf) {}
    override fun write(buf: io.netty.buffer.ByteBuf) {}

    companion object : IMessageHandler<RUYKMode, IMessage> {
        override fun onMessage(message: RUYKMode, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.SERVER) return null
            val player = ctx.serverHandler.playerEntity
            TickEventManager.onServerTick {
                if (!ServerPacketGuard.canReadTile(player, message)) return@onServerTick
                val response = when (val tile = message.getTileEntity(ctx)) {
                    is TileUYK43 -> UYKModeSetMessage(tile, tile.mode)
                    is mil.usn.asm.machineI.uyk44.TileUYK44 -> UYK44ModeSetMessage(tile, tile.mode)
                    else -> null
                }
                if (response != null) PacketHandlerASM.sendPacketEPM(response, player)
            }
            return null
        }
    }
}
