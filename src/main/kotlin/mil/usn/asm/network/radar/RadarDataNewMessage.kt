package mil.usn.asm.network.radar

import mil.usn.asm.AegisSystemMod

import cpw.mods.fml.common.network.simpleimpl.IMessage
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import io.netty.buffer.ByteBuf
import mil.usn.asm.ModAegisSystem
import mil.usn.asm.radarEntity.client.ClientRadarEntityData
import mil.usn.asm.radarEntity.debugPoint.DebugPointData
import mil.usn.asm.radarEntity.debugPoint.DebugPointInfo
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.vector.Vec3I
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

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
        val bytes = buf.readBytes(buf.readableBytes()).array()
        DataInputStream(GZIPInputStream(ByteArrayInputStream(bytes))).use { dis ->
            val size = dis.readInt()
            val list = mutableListOf<ClientRadarEntityData>()
            for (i in 0 until size) {
                list.add(ClientRadarEntityData.readData(dis))
            }
            entityList = list
            
            val dpSize = dis.readInt()
            val dpList = mutableListOf<DebugPointData>()
            for (i in 0 until dpSize) {
                dpList.add(DebugPointData.readData(dis))
            }
            debugPoints = dpList
            radarSearchPosition = Vec3I(dis.readInt(), dis.readInt(), dis.readInt())
        }
    }

    override fun toBytes(buf: ByteBuf) {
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
        buf.writeBytes(baos.toByteArray())
    }

    companion object : IMessageHandler<RadarDataNewMessage, IMessage> {
        override fun onMessage(message: RadarDataNewMessage, ctx: MessageContext): IMessage? {
            val proxy = AegisSystemMod.proxy as? mil.usn.asm.proxy.ASMClientProxy ?: return null
            val radarData = proxy.radarData
            
            radarData.onRadarDataNewMessage(message.entityList, message.debugPoints, message.radarSearchPosition)
            return null
        }
    }
}
