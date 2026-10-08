package mil.usn.asm.network.radar

import mil.usn.asm.AegisSystemMod

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.ByteBuf
import mil.usn.asm.TickEventManager
import mil.usn.asm.currentWorld
import mil.usn.asm.network.NetworkPayloadLimits
import mil.usn.asm.network.checkedNetworkCount
import mil.usn.asm.network.readBoundedGzip
import mil.usn.asm.network.requireFullyConsumed
import mil.usn.asm.radarEntity.client.ClientRadarEntityData
import mil.usn.asm.radarEntity.debugPoint.DebugPointData
import mil.usn.asm.radarEntity.debugPoint.DebugPointInfo
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.vector.Vec3I
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.zip.GZIPOutputStream
import net.minecraft.world.World

class RadarDataNewMessage : IMessage {
    var entityList: List<ClientRadarEntityData> = emptyList()
    var debugPoints: List<DebugPointData> = emptyList()
    var radarSearchPosition: Vec3I = Vec3I(0, 0, 0)

    constructor() : super()
    constructor(entityList: Collection<ServerRadarEntityData>, debugPoints: Collection<DebugPointInfo>, radarSearchPosition: Vec3I) : super() {
        this.entityList = entityList.map { ClientRadarEntityData.fromServer(it) }
        this.debugPoints = debugPoints.map { DebugPointData(it) }
        this.radarSearchPosition = radarSearchPosition
    }

    override fun fromBytes(buf: ByteBuf) {
        buf.readBoundedGzip().use { dis ->
            val size = checkedNetworkCount(
                dis.readInt(),
                NetworkPayloadLimits.MAX_RADAR_ENTITIES,
                "radar entity",
            )
            val list = mutableListOf<ClientRadarEntityData>()
            for (i in 0 until size) {
                list.add(ClientRadarEntityData.readData(dis))
            }
            entityList = list
            
            val dpSize = checkedNetworkCount(
                dis.readInt(),
                NetworkPayloadLimits.MAX_DEBUG_POINTS,
                "debug point",
            )
            val dpList = mutableListOf<DebugPointData>()
            for (i in 0 until dpSize) {
                dpList.add(DebugPointData.readData(dis))
            }
            debugPoints = dpList
            radarSearchPosition = Vec3I(dis.readInt(), dis.readInt(), dis.readInt())
            dis.requireFullyConsumed()
        }
    }

    override fun toBytes(buf: ByteBuf) {
        require(entityList.size <= NetworkPayloadLimits.MAX_RADAR_ENTITIES)
        require(debugPoints.size <= NetworkPayloadLimits.MAX_DEBUG_POINTS)
        val baos = ByteArrayOutputStream()
        DataOutputStream(GZIPOutputStream(baos)).use { dos ->
            dos.writeInt(entityList.size)
            entityList.forEach { it.writeData(dos) }
            
            dos.writeInt(debugPoints.size)
            debugPoints.forEach { it.writeData(dos) }
            
            dos.writeInt(radarSearchPosition.x)
            dos.writeInt(radarSearchPosition.y)
            dos.writeInt(radarSearchPosition.z)
        }
        val compressed = baos.toByteArray()
        require(compressed.size <= NetworkPayloadLimits.MAX_COMPRESSED_RADAR_BYTES)
        buf.writeBytes(compressed)
    }

    companion object : IMessageHandler<RadarDataNewMessage, IMessage> {
        override fun onMessage(message: RadarDataNewMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            val receiptWorld = runCatching { ctx.currentWorld }.getOrNull() ?: return null
            TickEventManager.onClientTick {
                applyQueuedForWorld(receiptWorld, { runCatching { ctx.currentWorld }.getOrNull() }) {
                    val proxy = AegisSystemMod.proxy as? mil.usn.asm.proxy.ASMClientProxy ?: return@applyQueuedForWorld
                    proxy.radarData.onRadarDataNewMessage(
                        message.entityList, message.debugPoints, message.radarSearchPosition)
                }
            }
            return null
        }

        internal fun applyQueuedForWorld(receiptWorld: World, currentWorld: () -> World?, apply: () -> Unit): Boolean {
            if (!receiptWorld.isRemote || runCatching(currentWorld).getOrNull() !== receiptWorld) return false
            apply()
            return true
        }
    }
}
