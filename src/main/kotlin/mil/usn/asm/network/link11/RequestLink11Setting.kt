package mil.usn.asm.network.link11

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.datalink.Link11
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.network.Link11ServerReceipt
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.TileEntityMessage

class RequestLink11Setting : TileEntityMessage {
    constructor() : super()
    constructor(cd: TileUYK43_CD) : super(cd)
    override fun write(buf: ByteBuf) = Unit
    override fun read(buf: ByteBuf) = Unit

    companion object : IMessageHandler<RequestLink11Setting, IMessage> {
        override fun onMessage(message: RequestLink11Setting, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.SERVER || message.actsPos != null) return null
            val player = ctx.serverHandler.playerEntity
            val receipt = Link11ServerReceipt(player)
            TickEventManager.onServerTick {
                if (!receipt.permitsExecution(player)) return@onServerTick
                val world = player.worldObj ?: return@onServerTick
                if (!world.blockExists(message.pos.x, message.pos.y, message.pos.z)) return@onServerTick
                val cd = world.getTileEntity(message.pos.x, message.pos.y, message.pos.z) as? TileUYK43_CD
                    ?: return@onServerTick
                if (!receipt.authorize(player, cd, false)) return@onServerTick
                val (mode, number) = Link11.effective(cd)
                PacketHandlerASM.sendPacketEPM(SetLink11SettingMessage(cd, mode, number), player)
            }
            return null
        }
    }
}
