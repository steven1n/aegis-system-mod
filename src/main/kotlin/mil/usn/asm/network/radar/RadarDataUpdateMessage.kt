package mil.usn.asm.network.radar

import mil.usn.asm.AegisSystemMod

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.ModAegisSystem
import mil.usn.asm.radarEntity.client.ClientRadarEntityData
import mil.usn.asm.radarEntity.debugPoint.DebugPointData
import mil.usn.asm.radarEntity.debugPoint.writeUpdateData
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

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
        val bytes = buf.readBytes(buf.readableBytes()).array()
        DataInputStream(GZIPInputStream(ByteArrayInputStream(bytes))).use { dis ->
            val addSize = dis.readInt()
            val addList = mutableListOf<ClientRadarEntityData>()
            for (i in 0 until addSize) addList.add(ClientRadarEntityData.readData(dis))
            addEntityList = addList

            val upSize = dis.readInt()
            val upList = mutableListOf<ClientRadarEntityData>()
            for (i in 0 until upSize) upList.add(ClientRadarEntityData.readData(dis))
            upEntityList = upList

            val delSize = dis.readInt()
            val delList = mutableListOf<Int>()
            for (i in 0 until delSize) delList.add(dis.readInt())
            delEntityList = delList

            val upMapSize = dis.readInt()
            val upMap = mutableMapOf<String, DebugPointData?>()
            for (i in 0 until upMapSize) {
                val pair = DebugPointData.readUpdateData(dis)
                upMap[pair.first] = pair.second
            }
            updateMap = upMap
        }
    }

    override fun toBytes(buf: ByteBuf) {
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
        buf.writeBytes(baos.toByteArray())
    }

    companion object : IMessageHandler<RadarDataUpdateMessage, IMessage> {
        override fun onMessage(message: RadarDataUpdateMessage, ctx: MessageContext): IMessage? {
            val proxy = AegisSystemMod.proxy as? mil.usn.asm.proxy.ASMClientProxy ?: return null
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
            return null
        }
    }
}
