package mil.usn.asm.cable.serializer

import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.vector.Vec3I
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream

/** Original -1/tile, -2/end connection-state stream used inside Packet 96. */
object CableStateCodec {
    private const val TILE = -1
    private const val END = -2

    fun encode(devices: Iterable<CableDevice>): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            devices.forEach { device ->
                val container = device.portContainer ?: return@forEach
                output.writeByte(TILE)
                output.writeUTF(device.javaClass.simpleName)
                output.writeInt(device.pos.x)
                output.writeInt(device.pos.y)
                output.writeInt(device.pos.z)

                val (masters, slaves) = container.allPorts()
                masters.forEach { master ->
                    val target = master.connection?.slaveTile
                    when {
                        !master.accept -> output.writeByte(3)
                        target == null -> output.writeByte(2)
                        else -> {
                            output.writeByte(1)
                            output.writeInt(target.pos.x)
                            output.writeInt(target.pos.y)
                            output.writeInt(target.pos.z)
                        }
                    }
                }
                slaves.forEach { slave -> output.writeByte(if (slave.accept) 0 else 3) }
                // InfinitySlavePorts deliberately emits no bytes, matching the original.
            }
            output.writeByte(END)
        }
        return bytes.toByteArray()
    }

    /**
     * Replaces the entire client connection graph with the server snapshot.
     * Device lookup is coordinate-based; topology search must not run here.
     */
    fun apply(
        data: ByteArray,
        existingDevices: Iterable<CableDevice>,
        deviceAt: (Vec3I) -> CableDevice?,
    ) {
        existingDevices.forEach { it.portContainer?.disconnectAll() }
        val pendingConnections = mutableListOf<Pair<MasterPort<*, *>, Vec3I>>()
        val stream = ByteArrayInputStream(data)
        DataInputStream(stream).use { input ->
            while (true) {
                when (val recordTag = input.readByte().toInt()) {
                    END -> {
                        // All slave accept flags must be authoritative before a
                        // master attempts to attach; tile iteration order is not a protocol guarantee.
                        pendingConnections.forEach { (master, target) ->
                            master.restoreConnection(true, deviceAt(target))
                        }
                        return
                    }
                    TILE -> {
                        val className = input.readUTF()
                        val position = Vec3I(input.readInt(), input.readInt(), input.readInt())
                        val device = deviceAt(position)
                        if (device == null || device.javaClass.simpleName != className || device.portContainer == null) {
                            skipUnknownPorts(input)
                        } else {
                            val (masters, slaves) = device.portContainer!!.allPorts()
                            masters.forEach { master ->
                                when (val portTag = input.readByte().toInt()) {
                                    1 -> {
                                        val target = Vec3I(input.readInt(), input.readInt(), input.readInt())
                                        master.restoreConnection(true, null)
                                        pendingConnections.add(master to target)
                                    }
                                    2 -> master.restoreConnection(true, null)
                                    3 -> master.restoreConnection(false, null)
                                    else -> error("Incorrect cable master-port tag $portTag at $position")
                                }
                            }
                            slaves.forEach { slave ->
                                when (val portTag = input.readByte().toInt()) {
                                    0 -> slave.restoreAccept(true)
                                    3 -> slave.restoreAccept(false)
                                    else -> error("Incorrect cable slave-port tag $portTag at $position")
                                }
                            }
                        }
                    }
                    else -> error("Incorrect cable record tag $recordTag")
                }
            }
        }
    }

    private fun skipUnknownPorts(input: DataInputStream) {
        while (true) {
            input.mark(13)
            when (input.readByte().toInt()) {
                0, 2, 3 -> Unit
                1 -> {
                    input.readInt()
                    input.readInt()
                    input.readInt()
                }
                else -> {
                    input.reset()
                    return
                }
            }
        }
    }
}
