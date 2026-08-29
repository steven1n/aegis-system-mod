package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.Logger
import mil.usn.asm.TickEventManager
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.ServerTileAction
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.toolStruct.power.IPower
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import net.minecraft.tileentity.TileEntity

/** Packet 69: client request / authoritative server response for a Tile's power state. */
class PowerMessage : TileEntityMessage {
    var power: Boolean = false
        private set

    constructor() : super()

    constructor(tile: TileEntity, power: Boolean) : super(tile) {
        require(tile is IPower) { "PowerMessage target must implement IPower" }
        this.power = power
    }

    override fun read(buf: ByteBuf) {
        power = buf.readBoolean()
    }

    override fun write(buf: ByteBuf) {
        buf.writeBoolean(power)
    }

    companion object : IMessageHandler<PowerMessage, IMessage> {
        override fun onMessage(message: PowerMessage, ctx: MessageContext): IMessage? {
            when (ctx.side) {
                Side.SERVER -> {
                    val player = ctx.serverHandler.playerEntity
                    TickEventManager.onServerTick {
                        if (!ServerPacketGuard.canMutateTile(player, message, ServerTileAction.POWER_CHANGE)) {
                            return@onServerTick
                        }
                        val tile = message.getTileEntity(ctx)
                        val controlled = tile as? IPowerControlledByUser
                        if (tile == null || controlled == null) {
                            Logger.error("PowerMessage: ${message.pos} is not player-controllable IPower")
                            return@onServerTick
                        }

                        if (runCatching(controlled::canChangePower).getOrDefault(false)) {
                            runCatching { controlled.power = message.power }
                        }
                        tile.markDirty()
                        tile.worldObj?.markBlockForUpdate(tile.xCoord, tile.yCoord, tile.zCoord)
                        sendAuthoritativeState(tile, controlled.power)
                    }
                }
                Side.CLIENT -> TickEventManager.onClientTick {
                    val tile = message.getTileEntity(ctx)
                    val target = tile as? IPower ?: return@onClientTick
                    target.power = message.power
                    tile.markDirty()
                    tile.worldObj?.markBlockForUpdate(tile.xCoord, tile.yCoord, tile.zCoord)
                }
                else -> Unit
            }
            return null
        }

        private fun sendAuthoritativeState(tile: TileEntity, power: Boolean) {
            val world = tile.worldObj ?: return
            PacketHandlerASM.sendPacketPlayersLoadingTheBlock(
                PowerMessage(tile, power),
                world,
                tile.xCoord,
                tile.zCoord,
            )
        }
    }
}

/** Packet 71: nearby client asks the server for the current power state. */
class RPowerMessage : TileEntityMessage {
    constructor() : super()
    constructor(tile: TileEntity) : super(tile) {
        require(tile is IPower) { "RPowerMessage target must implement IPower" }
    }
    override fun read(buf: ByteBuf) = Unit
    override fun write(buf: ByteBuf) = Unit

    companion object : IMessageHandler<RPowerMessage, IMessage> {
        override fun onMessage(message: RPowerMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.SERVER) return null
            val player = ctx.serverHandler.playerEntity
            TickEventManager.onServerTick {
                if (!ServerPacketGuard.canReadTile(player, message)) return@onServerTick
                val tile = message.getTileEntity(ctx)
                val target = tile as? IPower
                if (tile == null || target == null) {
                    Logger.error("RPowerMessage: ${message.pos} is not IPower")
                    return@onServerTick
                }
                PacketHandlerASM.sendPacketEPM(PowerMessage(tile, target.power), player)
            }
            return null
        }
    }
}
