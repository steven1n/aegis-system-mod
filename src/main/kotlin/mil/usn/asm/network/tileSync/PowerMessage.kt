package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.Logger
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.ServerPacketGuard
import mil.usn.asm.network.ServerTileAction
import mil.usn.asm.network.UYQ21PowerSession
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.toolStruct.power.IPower
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.inventory.Container
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World

/** Reject a queued request crossing a UYQ window or world boundary; legacy-to-legacy is unchanged. */
internal class UYQ21PowerReceipt(player: EntityPlayerMP) {
    private val container: Container? = player.openContainer
    private val world: World? = player.worldObj

    fun permitsExecution(player: EntityPlayerMP): Boolean {
        val current = player.openContainer
        if (container !is UYQ21PowerSession && current !is UYQ21PowerSession) return true
        return container is UYQ21PowerSession && current === container && player.worldObj === world
    }
}

/** Packet 69: client request / authoritative server response for a Tile's power state. */
class PowerMessage : TileEntityMessage {
    var power: Boolean = false
        private set

    constructor() : super()

    constructor(tile: TileEntity, power: Boolean) : super(tile) {
        require(tile is IPower || tile is TileUYQ21) { "PowerMessage target must implement IPower" }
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
                    val receipt = UYQ21PowerReceipt(player)
                    TickEventManager.onServerTick {
                        if (!receipt.permitsExecution(player)) return@onServerTick
                        val session = player.openContainer as? UYQ21PowerSession
                        if (session != null) {
                            if (message.actsPos != null ||
                                !player.worldObj.blockExists(message.pos.x, message.pos.y, message.pos.z)) return@onServerTick
                        } else if (!ServerPacketGuard.canMutateTile(player, message, ServerTileAction.POWER_CHANGE)) {
                            return@onServerTick
                        }
                        val tile = message.getTileEntity(ctx)
                        if (tile == null) return@onServerTick
                        if (tile is TileUYQ21) {
                            if (session == null || !session.allowOwnPowerOn(player, tile, message.power)) return@onServerTick
                            if (!tile.power) {
                                tile.power = true
                                tile.markDirty()
                                tile.worldObj?.markBlockForUpdate(tile.xCoord, tile.yCoord, tile.zCoord)
                                sendAuthoritativeState(tile, true)
                            }
                            PacketHandlerASM.sendPacketEPM(PowerMessage(tile, tile.power), player)
                            return@onServerTick
                        }
                        val controlled = tile as? IPowerControlledByUser ?: return@onServerTick
                        val authorized = if (session != null) {
                            session.allowRemote(player, tile, true)
                        } else {
                            true
                        }
                        if (!authorized) return@onServerTick
                        if (runCatching(controlled::canChangePower).getOrDefault(false) && controlled.power != message.power) {
                            runCatching { controlled.power = message.power }
                            tile.markDirty()
                            tile.worldObj?.markBlockForUpdate(tile.xCoord, tile.yCoord, tile.zCoord)
                            sendAuthoritativeState(tile, controlled.power)
                        }
                        PacketHandlerASM.sendPacketEPM(PowerMessage(tile, controlled.power), player)
                    }
                }
                Side.CLIENT -> {
                    val receiptWorld = ctx.currentWorld
                    TickEventManager.onClientTick {
                    val tile = message.getTileEntity(ctx)
                    when (tile) {
                        is TileUYQ21 -> {
                            if (ctx.currentWorld !== receiptWorld || tile.worldObj !== receiptWorld) return@onClientTick
                            tile.power = message.power
                        }
                        is IPower -> tile.power = message.power
                        else -> return@onClientTick
                    }
                    tile.markDirty()
                    tile.worldObj?.markBlockForUpdate(tile.xCoord, tile.yCoord, tile.zCoord)
                    }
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
        require(tile is IPower || tile is TileUYQ21) { "RPowerMessage target must implement IPower" }
    }
    override fun read(buf: ByteBuf) = Unit
    override fun write(buf: ByteBuf) = Unit

    companion object : IMessageHandler<RPowerMessage, IMessage> {
        override fun onMessage(message: RPowerMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.SERVER) return null
            val player = ctx.serverHandler.playerEntity
            val receipt = UYQ21PowerReceipt(player)
            TickEventManager.onServerTick {
                if (!receipt.permitsExecution(player)) return@onServerTick
                val session = player.openContainer as? UYQ21PowerSession
                if (session != null) {
                    if (message.actsPos != null ||
                        !player.worldObj.blockExists(message.pos.x, message.pos.y, message.pos.z)) return@onServerTick
                } else if (!ServerPacketGuard.canReadTile(player, message)) {
                    return@onServerTick
                }
                val tile = message.getTileEntity(ctx)
                if (tile == null) return@onServerTick
                val authorized = if (tile is TileUYQ21) {
                    message.actsPos == null && if (session != null) {
                        session.allowOwnPowerRead(player, tile)
                    } else ServerPacketGuard.canReadTile(player, message)
                } else if (session != null) {
                    session.allowRemote(player, tile, false)
                } else {
                    true
                }
                if (!authorized) return@onServerTick
                val state = when (tile) {
                    is TileUYQ21 -> tile.power
                    is IPower -> tile.power
                    else -> return@onServerTick
                }
                PacketHandlerASM.sendPacketEPM(PowerMessage(tile, state), player)
            }
            return null
        }
    }
}
