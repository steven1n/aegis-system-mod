package mil.usn.asm.network.link11

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import mil.usn.asm.datalink.Link11
import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.enums.ActsMode
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.network.Link11ServerReceipt
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.network.requireReadableBytes
import mil.usn.asm.vector.Vec3I
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World

/** Original 80 body is two ints; current NBT enum order is intentionally different. */
class SetLink11SettingMessage : TileEntityMessage {
    var mode: Link11Mode = Link11Mode.Single
        private set
    var number: Int = 0
        private set

    constructor() : super()
    constructor(cd: TileUYK43_CD, mode: Link11Mode, number: Int) : super(cd) {
        require(validPair(mode, number))
        this.mode = mode
        this.number = number
    }

    override fun write(buf: ByteBuf) {
        buf.writeInt(wireMode(mode))
        buf.writeInt(number)
    }

    override fun read(buf: ByteBuf) {
        buf.requireReadableBytes(8, "Link11 setting")
        val decoded = fromWireMode(buf.readInt()) ?: throw IllegalArgumentException("invalid Link11 wire mode")
        val channel = buf.readInt()
        require(validPair(decoded, channel)) { "invalid Link11 channel pair" }
        mode = decoded
        number = channel
    }

    companion object : IMessageHandler<SetLink11SettingMessage, IMessage> {
        fun wireMode(mode: Link11Mode): Int = when (mode) {
            Link11Mode.Open -> 0
            Link11Mode.Join -> 1
            Link11Mode.Single -> 2
        }

        fun fromWireMode(value: Int): Link11Mode? = when (value) {
            0 -> Link11Mode.Open
            1 -> Link11Mode.Join
            2 -> Link11Mode.Single
            else -> null
        }

        fun validPair(mode: Link11Mode, number: Int): Boolean = when (mode) {
            Link11Mode.Single -> number == 0
            Link11Mode.Open -> number in 1..999999
            Link11Mode.Join -> number in 0..999999
        }

        override fun onMessage(message: SetLink11SettingMessage, ctx: MessageContext): IMessage? {
            if (ctx.side == Side.SERVER) {
                if (message.actsPos != null) return null
                val player = ctx.serverHandler.playerEntity
                val receipt = Link11ServerReceipt(player)
                TickEventManager.onServerTick {
                    if (!receipt.permitsExecution(player)) return@onServerTick
                    val world = player.worldObj ?: return@onServerTick
                    if (!world.blockExists(message.pos.x, message.pos.y, message.pos.z)) return@onServerTick
                    val cd = world.getTileEntity(message.pos.x, message.pos.y, message.pos.z) as? TileUYK43_CD
                        ?: return@onServerTick
                    if (!receipt.authorize(player, cd, true, message.mode)) return@onServerTick
                    when (Link11.process(cd, message.mode, message.number)) {
                        Link11.Result.APPLIED -> {
                            val (mode, number) = Link11.effective(cd)
                            val reply = SetLink11SettingMessage(cd, mode, number)
                            PacketHandlerASM.sendLink11State(reply, world, cd.xCoord, cd.zCoord, player)
                        }
                        Link11.Result.NOTHING -> PacketHandlerASM.sendPacketEPM(ShowToastLink11ChannelNothing(), player)
                        Link11.Result.TOO_FAR -> PacketHandlerASM.sendPacketEPM(ShowToastLink11ChannelTooFar(), player)
                        Link11.Result.DENIED -> Unit
                    }
                }
            } else if (ctx.side == Side.CLIENT) {
                val receiptWorld = runCatching { ctx.currentWorld }.getOrNull() ?: return null
                TickEventManager.onClientTick {
                    applyClientReceipt(receiptWorld, { runCatching { ctx.currentWorld }.getOrNull() },
                        message.actsPos == null, { resolveLoaded(receiptWorld, message.pos) },
                        message.mode, message.number, { receiptWorld.totalWorldTime })
                }
            }
            return null
        }

        internal fun resolveLoaded(world: World, pos: Vec3I): TileEntity? =
            if (world.isRemote && world.blockExists(pos.x, pos.y, pos.z))
                world.getTileEntity(pos.x, pos.y, pos.z) else null

        internal fun applyClientReceipt(receiptWorld: World, currentWorld: () -> World?, normal: Boolean,
                                        resolve: () -> TileEntity?, mode: Link11Mode, number: Int,
                                        tick: () -> Long): Boolean {
            if (!normal || !receiptWorld.isRemote || runCatching(currentWorld).getOrNull() !== receiptWorld ||
                !validPair(mode, number)) return false
            val cd = runCatching(resolve).getOrNull() as? TileUYK43_CD ?: return false
            if (cd.isInvalid || cd.worldObj !== receiptWorld || cd.mode != UYK43Type.CD ||
                cd.actsMode != ActsMode.Normal || !receiptWorld.blockExists(cd.xCoord, cd.yCoord, cd.zCoord) ||
                receiptWorld.getTileEntity(cd.xCoord, cd.yCoord, cd.zCoord) !== cd ||
                runCatching(currentWorld).getOrNull() !== receiptWorld || runCatching(resolve).getOrNull() !== cd) return false
            val appliedTick = runCatching(tick).getOrNull() ?: return false
            cd.setLink11SettingForcibly(mode, number)
            cd.recordLink11Observation(mode, number, appliedTick)
            return true
        }
    }
}
