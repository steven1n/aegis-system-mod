package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.vector.Vec3I
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World

/** Original packet 64: Tile header followed by pitch and yaw doubles, CLIENT only. */
class AngPitchYawMessage : TileEntityMessage {
    var pitch = 0.0
        private set
    var yaw = 0.0
        private set

    constructor() : super()
    constructor(tile: TileUSC42, pitch: Double, yaw: Double) : super(tile) {
        require(pitch.isFinite() && yaw.isFinite())
        this.pitch = pitch
        this.yaw = yaw
    }
    constructor(tile: TileCIWSBlock1B, pitch: Double, yaw: Double) : super(tile) {
        require(pitch.isFinite() && yaw.isFinite())
        this.pitch = pitch
        this.yaw = yaw
    }

    override fun write(buf: ByteBuf) {
        buf.writeDouble(pitch)
        buf.writeDouble(yaw)
    }

    override fun read(buf: ByteBuf) {
        require(buf.readableBytes() >= 16) { "truncated USC angle message" }
        pitch = buf.readDouble()
        yaw = buf.readDouble()
        require(pitch.isFinite() && yaw.isFinite()) { "nonfinite USC angle" }
    }

    companion object : IMessageHandler<AngPitchYawMessage, IMessage> {
        override fun onMessage(message: AngPitchYawMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            val receiptWorld = runCatching { ctx.currentWorld }.getOrNull() ?: return null
            TickEventManager.onClientTick {
                applyQueuedClientAngles(
                    receiptWorld, { runCatching { ctx.currentWorld }.getOrNull() },
                    message.pos, message.actsPos == null, message.pitch, message.yaw,
                    { if (receiptWorld.blockExists(message.pos.x, message.pos.y, message.pos.z))
                        receiptWorld.getTileEntity(message.pos.x, message.pos.y, message.pos.z) else null },
                )
            }
            return null
        }

        internal fun applyQueuedClientAngles(
            receiptWorld: World,
            currentWorld: () -> World?,
            position: Vec3I,
            normalAddress: Boolean,
            pitch: Double,
            yaw: Double,
            resolve: () -> TileEntity?,
        ): Boolean {
            if (!normalAddress || !pitch.isFinite() || !yaw.isFinite() || !receiptWorld.isRemote ||
                runCatching(currentWorld).getOrNull() !== receiptWorld ||
                !runCatching { receiptWorld.blockExists(position.x, position.y, position.z) }.getOrDefault(false)
            ) return false
            val first = runCatching(resolve).getOrNull() ?: return false
            if (first !is TileUSC42 && first !is TileCIWSBlock1B) return false
            if (first.isInvalid || first.worldObj !== receiptWorld ||
                first.xCoord != position.x || first.yCoord != position.y || first.zCoord != position.z ||
                runCatching { receiptWorld.getTileEntity(position.x, position.y, position.z) }.getOrNull() !== first ||
                runCatching(currentWorld).getOrNull() !== receiptWorld || runCatching(resolve).getOrNull() !== first ||
                first.isInvalid || first.worldObj !== receiptWorld
            ) return false
            when (first) {
                is TileUSC42 -> first.applyAngles(pitch, yaw)
                is TileCIWSBlock1B -> first.applyClientAngles(pitch, yaw)
            }
            return true
        }
    }
}
