package mil.usn.asm.network.tileSync

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import mil.usn.asm.enums.ActsMode
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.network.TileEntityMessage
import mil.usn.asm.vector.Vec3I
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World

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
            // Only retain the world identity off-thread. World/Tile lookup is deferred because
            // World.getTileEntity may lazily initialize a Tile and is client-thread work.
            val receiptWorld = safeClientWorld { ctx.currentWorld } ?: return null
            TickEventManager.onClientTick {
                applyClientReceipt(
                    receiptWorld = receiptWorld,
                    currentWorld = { safeClientWorld { ctx.currentWorld } },
                    radarEnabled = message.radarEnabled,
                    normalAddress = message.actsPos == null,
                    resolve = { resolveLoadedClientTile(message.getWorld(ctx), message.pos) },
                    clientTick = { receiptWorld.totalWorldTime },
                    markChanged = TileUYK43_CD::markDirty,
                )
            }
            return null
        }

        internal fun safeClientWorld(resolve: () -> World?): World? = runCatching(resolve).getOrNull()

        internal fun resolveLoadedClientTile(targetWorld: World?, pos: Vec3I): TileEntity? {
            targetWorld ?: return null
            if (!targetWorld.isRemote || !targetWorld.blockExists(pos.x, pos.y, pos.z)) return null
            return targetWorld.getTileEntity(pos.x, pos.y, pos.z)
        }

        /** Production apply seam; called only from the queued client-thread action. */
        internal fun applyClientReceipt(
            receiptWorld: World,
            currentWorld: () -> World?,
            radarEnabled: Boolean,
            normalAddress: Boolean,
            resolve: () -> TileEntity?,
            clientTick: () -> Long,
            markChanged: (TileUYK43_CD) -> Unit,
        ): Boolean {
            if (!receiptWorld.isRemote || safeClientWorld(currentWorld) !== receiptWorld) return false
            val first = runCatching(resolve).getOrNull() as? TileUYK43_CD ?: return false
            val targetWorld = first.worldObj ?: return false
            if (first.isInvalid || !targetWorld.isRemote ||
                !runCatching { targetWorld.blockExists(first.xCoord, first.yCoord, first.zCoord) }.getOrDefault(false)
            ) return false
            if (normalAddress && targetWorld !== receiptWorld) return false
            if (runCatching { targetWorld.getTileEntity(first.xCoord, first.yCoord, first.zCoord) }.getOrNull() !== first) return false
            if (safeClientWorld(currentWorld) !== receiptWorld || runCatching(resolve).getOrNull() !== first ||
                first.isInvalid || first.worldObj !== targetWorld
            ) return false

            val appliedClientTick = runCatching(clientTick).getOrNull()
            first._radarEnabledCli = radarEnabled
            if (normalAddress && targetWorld === receiptWorld && first.actsMode == ActsMode.Normal) {
                if (appliedClientTick != null) first.recordRadarObservation(radarEnabled, appliedClientTick)
                else first.clearRadarObservationForUnavailableClock()
            }
            first.updateLI = true
            markChanged(first)
            return true
        }
    }
}
