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
import net.minecraft.client.Minecraft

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
                val receiptWorld = Minecraft.getMinecraft().theWorld ?: return null
                val position = message.pos
                val mode = message.mode
                TickEventManager.onClientTick {
                    if (Minecraft.getMinecraft().theWorld !== receiptWorld) return@onClientTick
                    val tile = message.getTileEntity(ctx) as? TileUYK43 ?: return@onClientTick
                    val targetWorld = tile.worldObj ?: return@onClientTick
                    if (tile.isInvalid || !targetWorld.blockExists(tile.xCoord, tile.yCoord, tile.zCoord) ||
                        targetWorld.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) !== tile) return@onClientTick
                    tile.installPendingModeReplacement()
                    val current = targetWorld.getTileEntity(position.x, position.y, position.z) as? TileUYK43
                        ?: return@onClientTick
                    if (current.isInvalid || current.worldObj !== targetWorld) return@onClientTick
                    current.mode = mode
                    val live = targetWorld.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) as? TileUYK43
                    if (live != null && live.mode == mode && !live.isInvalid) {
                        live.tryInitEntity()
                        if (live.worldObj === targetWorld && !live.isInvalid &&
                            targetWorld.getTileEntity(live.xCoord, live.yCoord, live.zCoord) === live)
                            live.requestInstalledSnapshot()
                    }
                }
            }
            return null
        }
    }
}
