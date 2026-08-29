package mil.usn.asm.toolStruct.launchingitem

import mil.usn.asm.vector.Vec3D
import java.io.Serializable

import mil.usn.asm.radarEntity.IRadarEntityData
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.radarEntity.client.ClientRadarEntityData
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.io.DataInput
import java.io.DataOutput

sealed @Suppress("UNUSED_PARAMETER")
class MissileTarget : Serializable {
    abstract val position: Vec3D
    
    fun writeData(out: DataOutput) {
        when (this) {
            is MissileTargetPosition -> {
                out.writeByte(0)
                out.writeDouble(this.target.x)
                out.writeDouble(this.target.y)
                out.writeDouble(this.target.z)
            }
            is MissileTargetEntityServer -> {
                out.writeByte(1)
                ClientRadarEntityData.fromServer(this.target).writeData(out)
            }
            is MissileTargetEntityClient -> {
                out.writeByte(1)
                this.target.writeData(out)
            }
        }
    }
    
    companion object {
        fun readData(input: DataInput): MissileTarget {
            val tag = input.readByte().toInt()
            return if (tag == 0) {
                MissileTargetPosition(Vec3D(input.readDouble(), input.readDouble(), input.readDouble()))
            } else if (tag == 1) {
                MissileTargetEntityClient(ClientRadarEntityData.readData(input))
            } else {
                error("invalid tag: $tag")
            }
        }
    }
}

data @Suppress("UNUSED_PARAMETER")
class MissileTargetPosition(val target: Vec3D) : MissileTarget() {
    override val position: Vec3D get() = target
}

sealed @Suppress("UNUSED_PARAMETER")
class MissileTargetEntity : MissileTarget() {
    abstract val target: IRadarEntityData
    override val position: Vec3D get() = target.entityPos
}

data @Suppress("UNUSED_PARAMETER")
class MissileTargetEntityServer(override val target: ServerRadarEntityData) : MissileTargetEntity() {
    private fun writeObject(stream: ObjectOutputStream) {
        throw IllegalStateException("serialize unsupported")
    }

    private fun readObject(stream: ObjectInputStream) {
        throw IllegalStateException("serialize unsupported")
    }
}

data @Suppress("UNUSED_PARAMETER")
class MissileTargetEntityClient(override val target: ClientRadarEntityData) : MissileTargetEntity()
