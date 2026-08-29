package mil.usn.asm.network.li

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.Logger
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.toolStruct.launchingitem.MissileLaunchingItem

/** Packet 18: authoritative full LaunchingItem snapshot sent to a new viewer. */
class LaunchingItemDataNewMessage : TileEntityMessage {
    var items: List<MissileLaunchingItem> = emptyList()
        private set

    constructor() : super()

    constructor(tile: TileUYK43_CD, items: Collection<MissileLaunchingItem>) : super(tile) {
        this.items = items.map(MissileLaunchingItem::clone)
    }

    override fun write(buf: ByteBuf) {
        LaunchingItemMessageCodec.write(buf, items)
    }

    override fun read(buf: ByteBuf) {
        items = LaunchingItemMessageCodec.read(buf)
    }

    fun applyTo(tile: TileUYK43_CD) {
        tile.replaceLaunchingItemsFromNetwork(items)
    }

    companion object : IMessageHandler<LaunchingItemDataNewMessage, IMessage> {
        override fun onMessage(message: LaunchingItemDataNewMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            TickEventManager.onClientTick {
                val tile = message.getTileEntity(ctx) as? TileUYK43_CD
                if (tile == null) {
                    Logger.error("LaunchingItemDataNewMessage: ${message.pos} is not TileUYK43_CD")
                    return@onClientTick
                }
                message.applyTo(tile)
            }
            return null
        }
    }
}
