package mil.usn.asm.radarEntity.client

import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.IRadarEntityData
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.radarEntity.TargetKind
import mil.usn.asm.vector.Vec3D
import java.io.DataInput
import java.io.DataOutput
import java.io.Serializable
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.radarEntity.server.SingleServerRadarEntityData
import mil.usn.asm.radarEntity.server.ComplexServerRadarEntityData


abstract class ClientRadarEntityData(
    override var entityName: String,
    override var status: RadarEntityStatus,
    override val trNo: Int,
    var posBuff0: Vec3D,
    var posBuff1: Vec3D,
    var timeBuff1: Int
) : IRadarEntityData, Serializable {

    var erAccess: ClientEntityRadarAccess? = null

    override val entityPos: Vec3D
        get() = posBuff0

    val motionX: Double get() = if (timeBuff1 == 0) 0.0 else (posBuff0.x - posBuff1.x) / timeBuff1
    val motionY: Double get() = if (timeBuff1 == 0) 0.0 else (posBuff0.y - posBuff1.y) / timeBuff1
    val motionZ: Double get() = if (timeBuff1 == 0) 0.0 else (posBuff0.z - posBuff1.z) / timeBuff1

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ClientRadarEntityData) return false
        return trNo == other.trNo
    }

    override fun hashCode(): Int = trNo

    public override var ally: Ally = Ally.Unknown
        set

    fun bindFor(era: ClientEntityRadarAccess) {
        this.erAccess = era
    }

    protected abstract fun updateValuesFromERA()

    fun update(packet: ClientRadarEntityData) {
        if (packet.trNo != this.trNo) {
            throw IllegalArgumentException("invalid packet.trNo")
        }
        this.entityName = packet.entityName
        this.posBuff0 = packet.posBuff0
        this.posBuff1 = packet.posBuff1
        this.timeBuff1 = packet.timeBuff1
        this.status = packet.status
        updateValuesFromERA()
    }

    open fun writeData(output: DataOutput) {
        output.writeUTF(this.entityName)
        output.writeByte(this.status.id)
        output.writeInt(this.trNo)
        output.writeDouble(this.posBuff0.x)
        output.writeDouble(this.posBuff0.y)
        output.writeDouble(this.posBuff0.z)
        output.writeDouble(this.posBuff1.x)
        output.writeDouble(this.posBuff1.y)
        output.writeDouble(this.posBuff1.z)
        output.writeInt(this.timeBuff1)
        if (this is ComplexClientRadarEntityData) {
            output.writeByte(0)
            this.writeThisData(output)
        } else if (this is SingleClientRadarEntityData) {
            output.writeByte(1)
            this.writeThisData(output)
        }
    }

    companion object {
        const val COMPLEX = 0
        const val SINGLE = 1

        fun fromServer(server: ServerRadarEntityData): ClientRadarEntityData {
            return when (server) {
                is SingleServerRadarEntityData -> SingleClientRadarEntityData(
                    server.entityName, server.status, server.trNo,
                    server.entityPos, server.entityPosBuff1, server.entityTimeBuff1,
                    server.entityID, server.trAlly.complexTrackNo
                )
                is ComplexServerRadarEntityData -> ComplexClientRadarEntityData(
                    server.entityName, server.status, server.trNo,
                    server.entityPos, server.entityPosBuff1, server.entityTimeBuff1,
                    server.entityList.size
                )
                else -> error("Unknown ServerRadarEntityData type")
            }
        }


        fun readData(input: DataInput): ClientRadarEntityData {
            val entityName = input.readUTF()
            val statusId = input.readByte().toInt()
            val status = RadarEntityStatus.values().firstOrNull { it.id == statusId } ?: RadarEntityStatus.Found
            val trNo = input.readInt()
            val posBuff0 = mil.usn.asm.vector.Vec3D(input.readDouble(), input.readDouble(), input.readDouble())
            val posBuff1 = mil.usn.asm.vector.Vec3D(input.readDouble(), input.readDouble(), input.readDouble())
            val timeBuff1 = input.readInt()
            
            val tag = input.readByte().toInt()
            return if (tag == 0) {
                ComplexClientRadarEntityData.readThisData(input, entityName, status, trNo, posBuff0, posBuff1, timeBuff1)
            } else if (tag == 1) {
                SingleClientRadarEntityData.readThisData(input, entityName, status, trNo, posBuff0, posBuff1, timeBuff1)
            } else {
                error("invalid tag: $tag")
            }
        }
    }
}
