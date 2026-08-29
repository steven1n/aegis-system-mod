package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.Logger
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.network.TileEntityMessage

class RadarEnabledMessage : TileEntityMessage {
    private var radarEnabled: Boolean = false

    constructor() : super()
    constructor(tileCD: TileUYK43_CD, radarEnabled: Boolean) : super(tileCD) {
        this.radarEnabled = radarEnabled
    }

    override fun write(buf: ByteBuf) {
        buf.writeBoolean(radarEnabled)
    }

    override fun read(buf: ByteBuf) {
        radarEnabled = buf.readBoolean()
    }

    companion object : IMessageHandler<RadarEnabledMessage, IMessage> {
        override fun onMessage(message: RadarEnabledMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            TickEventManager.onClientTick {
                val tile = message.getTileEntity(ctx) as? TileUYK43_CD
                if (tile != null) {
                    tile._radarEnabledCli = message.radarEnabled
                    tile.updateLI = true
                    tile.markDirty()
                } else {
                    Logger.error("RadarEnabledMessage: ${message.pos} is not TileCD")
                }
            }
            return null
        }
    }
}
