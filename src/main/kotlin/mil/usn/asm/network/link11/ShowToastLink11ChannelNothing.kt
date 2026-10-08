package mil.usn.asm.network.link11

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import net.minecraft.world.World

/** Original empty 81, adapted to a bounded notice on the active LINK page. */
class ShowToastLink11ChannelNothing : IMessage {
    override fun fromBytes(buf: ByteBuf) {
        require(!buf.isReadable) { "unexpected ${buf.readableBytes()} trailing bytes in Link11 notice 81" }
    }
    override fun toBytes(buf: ByteBuf) = Unit
    companion object : IMessageHandler<ShowToastLink11ChannelNothing, IMessage> {
        override fun onMessage(message: ShowToastLink11ChannelNothing, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            val receiptWorld = runCatching { ctx.currentWorld }.getOrNull() ?: return null
            TickEventManager.onClientTick {
                deliverForReceiptWorld(receiptWorld, { runCatching { ctx.currentWorld }.getOrNull() }) { world ->
                    AegisSystemMod.proxy.showLink11PageNotice(world,
                        "Your select Channel Number is not Open!!\nCheck Input Channel Number!")
                }
            }
            return null
        }

        internal fun deliverForReceiptWorld(receiptWorld: World, currentWorld: () -> World?,
                                            show: (World) -> Unit): Boolean {
            if (!receiptWorld.isRemote || runCatching(currentWorld).getOrNull() !== receiptWorld) return false
            show(receiptWorld)
            return true
        }
    }
}
