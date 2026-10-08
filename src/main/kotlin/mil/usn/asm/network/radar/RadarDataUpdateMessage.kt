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
import mil.usn.asm.radarEntity.debugPoint.writeUpdateData
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.zip.GZIPOutputStream
import net.minecraft.world.World

class RadarDataUpdateMessage : IMessage {
    var addEntityList: List<ClientRadarEntityData> = emptyList()
    var upEntityList: List<ClientRadarEntityData> = emptyList()
    var delEntityList: List<Int> = emptyList()
    var updateMap: Map<String, DebugPointData?> = emptyMap()

    constructor() : super()
    constructor(addMEL: Collection<ServerRadarEntityData>, UpMEL: Collection<ServerRadarEntityData>, delMEL: Collection<ServerRadarEntityData>, updateMap: Map<String, DebugPointData?>) : super() {
        this.addEntityList = addMEL.map { ClientRadarEntityData.fromServer(it) }
        this.upEntityList = UpMEL.map { ClientRadarEntityData.fromServer(it) }
        this.delEntityList = delMEL.map { it.trNo }
        this.updateMap = updateMap
    }

    override fun fromBytes(buf: ByteBuf) {
        buf.readBoundedGzip().use { dis ->
            val addSize = checkedNetworkCount(
                dis.readInt(),
                NetworkPayloadLimits.MAX_RADAR_ENTITIES,
                "added radar entity",
            )
            val addList = mutableListOf<ClientRadarEntityData>()
            for (i in 0 until addSize) addList.add(ClientRadarEntityData.readData(dis))
            addEntityList = addList

            val upSize = checkedNetworkCount(
                dis.readInt(),
                NetworkPayloadLimits.MAX_RADAR_ENTITIES,
                "updated radar entity",
            )
            val upList = mutableListOf<ClientRadarEntityData>()
            for (i in 0 until upSize) upList.add(ClientRadarEntityData.readData(dis))
            upEntityList = upList

            val delSize = checkedNetworkCount(
                dis.readInt(),
                NetworkPayloadLimits.MAX_RADAR_ENTITIES,
                "deleted radar entity",
            )
            val delList = mutableListOf<Int>()
            for (i in 0 until delSize) delList.add(dis.readInt())
            delEntityList = delList

            val upMapSize = checkedNetworkCount(
                dis.readInt(),
                NetworkPayloadLimits.MAX_DEBUG_POINTS,
                "updated debug point",
            )
            val upMap = mutableMapOf<String, DebugPointData?>()
            for (i in 0 until upMapSize) {
                val pair = DebugPointData.readUpdateData(dis)
                upMap[pair.first] = pair.second
            }
            updateMap = upMap
            dis.requireFullyConsumed()
        }
    }

    override fun toBytes(buf: ByteBuf) {
        require(addEntityList.size <= NetworkPayloadLimits.MAX_RADAR_ENTITIES)
        require(upEntityList.size <= NetworkPayloadLimits.MAX_RADAR_ENTITIES)
        require(delEntityList.size <= NetworkPayloadLimits.MAX_RADAR_ENTITIES)
        require(updateMap.size <= NetworkPayloadLimits.MAX_DEBUG_POINTS)
        val baos = ByteArrayOutputStream()
        DataOutputStream(GZIPOutputStream(baos)).use { dos ->
            dos.writeInt(addEntityList.size)
            addEntityList.forEach { it.writeData(dos) }

            dos.writeInt(upEntityList.size)
            upEntityList.forEach { it.writeData(dos) }

            dos.writeInt(delEntityList.size)
            delEntityList.forEach { dos.writeInt(it) }

            dos.writeInt(updateMap.size)
            for (entry in updateMap.entries) {
                entry.writeUpdateData(dos)
            }
        }
        val compressed = baos.toByteArray()
        require(compressed.size <= NetworkPayloadLimits.MAX_COMPRESSED_RADAR_BYTES)
        buf.writeBytes(compressed)
    }

    companion object : IMessageHandler<RadarDataUpdateMessage, IMessage> {
        override fun onMessage(message: RadarDataUpdateMessage, ctx: MessageContext): IMessage? {
            if (ctx.side != Side.CLIENT) return null
            val receiptWorld = runCatching { ctx.currentWorld }.getOrNull() ?: return null
            TickEventManager.onClientTick {
                applyQueuedForWorld(receiptWorld, { runCatching { ctx.currentWorld }.getOrNull() }) {
                    val proxy = AegisSystemMod.proxy as? mil.usn.asm.proxy.ASMClientProxy ?: return@applyQueuedForWorld
                    val radarData = proxy.radarData

                    message.addEntityList.forEach {
                        it.erAccess = radarData
                        radarData.addRadarEntity(it)
                    }

                    message.upEntityList.forEach {
                        radarData.getEntityDataFromTrack(it.trNo)?.update(it)
                    }

                    message.delEntityList.forEach { radarData.lostRadarEntityByTrack(it) }

                    for ((k, v) in message.updateMap) {
                        if (v == null) radarData.removeDebugPoint(k)
                        else radarData.setDebugPoint(k, v.pos, v.name)
                    }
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
