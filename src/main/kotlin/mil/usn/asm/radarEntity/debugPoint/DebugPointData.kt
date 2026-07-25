@file:JvmName("DebugPointDataKt")

package mil.usn.asm.radarEntity.debugPoint

import java.io.DataInput
import java.io.DataOutput
import mil.usn.asm.vector.Vec3D
import mil.usn.asm.vector.readVec3D
import mil.usn.asm.vector.writeVec3D

/**
 * 调试点的**线格式快照**——不可变，专门用来过网络。
 *
 * 与 [DebugPointInfo]（服务端持有的可变、会自动标脏的实时对象）成对：
 * `Info` 是"活的"，`Data` 是它某一刻的传输副本。
 */
data class DebugPointData(
    val id: String,
    val name: String,
    val pos: Vec3D,
) {
    constructor(info: DebugPointInfo) : this(info.id, info.name, info.pos)

    fun writeData(dos: DataOutput) {
        dos.writeUTF(id)
        dos.writeUTF(name)
        dos.writeVec3D(pos)
    }

    companion object {
        fun readData(dis: DataInput): DebugPointData {
            val id = dis.readUTF()
            val name = dis.readUTF()
            return DebugPointData(id, name, dis.readVec3D())
        }

        /**
         * 读一条增量更新。返回值的 second 为 null 表示"这个调试点被删除了"。
         *
         * 删除是靠把 name 字段写成 [RESERVED_NAME] 这个哨兵串来表达的——
         * 与 `network.radar` 里用哨兵值编码特殊语义是同一手法。
         */
        fun readUpdateData(dis: DataInput): Pair<String, DebugPointData?> {
            val id = dis.readUTF()
            val name = dis.readUTF()
            if (name == RESERVED_NAME) return id to null
            return id to DebugPointData(id, name, dis.readVec3D())
        }
    }
}

/**
 * "该调试点已删除"的哨兵名。
 *
 * 选了 4 个 `` 是因为正常的调试点名字不可能长这样——
 * `setDebugPoint` 明确拒绝空名，而控制字符名不会被任何调用方用到。
 */
private const val RESERVED_NAME: String = ""

/**
 * 写一条增量更新。value 为 null 时只写 id + 删除哨兵，**不写坐标**——
 * 所以读端必须先判哨兵再决定要不要读坐标，两边格式是耦合的。
 */
fun Map.Entry<String, DebugPointData?>.writeUpdateData(dos: DataOutput) {
    dos.writeUTF(key)
    val v = value
    if (v == null) {
        dos.writeUTF(RESERVED_NAME)
    } else {
        dos.writeUTF(v.name)
        dos.writeVec3D(v.pos)
    }
}
