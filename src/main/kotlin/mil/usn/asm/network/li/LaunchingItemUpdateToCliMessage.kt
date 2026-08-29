package mil.usn.asm.network.li

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.Logger
import mil.usn.asm.TickEventManager
import mil.usn.asm.enums.MissileLaunchSyncAuto
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.toolStruct.launchingitem.MissileLaunchingItem

/** Packet 19: Add/Update/Delete delta for viewers already holding a snapshot. */
class LaunchingItemUpdateToCliMessage : TileEntityMessage {
    var items: List<MissileLaunchingItem> = emptyList()
        private set
    var mode: MissileLaunchSyncAuto = MissileLaunchSyncAuto.Add
        private set

    constructor() : super()

    constructor(
        tile: TileUYK43_CD,
        items: Collection<MissileLaunchingItem>,
        mode: MissileLaunchSyncAuto,
    ) : super(tile) {
        this.items = items.map(MissileLaunchingItem::clone)
        this.mode = mode
    }

    override fun write(buf: ByteBuf) {
        LaunchingItemMessageCodec.write(buf, items) { it.writeInt(mode.ordinal) }
    }

    override fun read(buf: ByteBuf) {
        var decodedMode = MissileLaunchSyncAuto.Add
        items = LaunchingItemMessageCodec.read(buf) { input ->
            val id = input.readInt()
            decodedMode = MissileLaunchSyncAuto.values().getOrNull(id)
                ?: throw IllegalArgumentException("invalid MissileLaunchSyncAuto id: $id")
        }
        mode = decodedMode
    }

    fun applyTo(tile: TileUYK43_CD) {
        tile.applyLaunchingItemDelta(mode, items)
    }

    companion object : IMessageHandler<LaunchingItemUpdateToCliMessage, IMessage> {
        override fun onMessage(message: LaunchingItemUpdateToCliMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            TickEventManager.onClientTick {
                val tile = message.getTileEntity(ctx) as? TileUYK43_CD
                if (tile == null) {
                    Logger.error("LaunchingItemUpdateToCliMessage: ${message.pos} is not TileUYK43_CD")
                    return@onClientTick
                }
                message.applyTo(tile)
            }
            return null
        }
    }
}
