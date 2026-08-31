package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I
import mil.usn.asm.vector.down
import mil.usn.asm.vector.east
import mil.usn.asm.vector.north
import mil.usn.asm.vector.south
import mil.usn.asm.vector.up
import mil.usn.asm.vector.west

/** Resolves logical device connections through the physical cable topology. */
interface CableConnectionResolver {
    fun <Master : CableDevice, Slave : CableDevice> reachableSlaves(
        port: MasterPort<Master, Slave>,
    ): Sequence<Pair<Slave, SlavePort<Slave, Master>>>

    fun isReachable(from: Vec3I, to: Vec3I, signal: SignalKind): Boolean

    /**
     * Safe default while a tile has not yet been attached to a world resolver:
     * preserve valid existing links, but never invent a new one.
     */
    object PreserveExisting : CableConnectionResolver {
        override fun <Master : CableDevice, Slave : CableDevice> reachableSlaves(
            port: MasterPort<Master, Slave>,
        ): Sequence<Pair<Slave, SlavePort<Slave, Master>>> = emptySequence()

        override fun isReachable(from: Vec3I, to: Vec3I, signal: SignalKind): Boolean = true
    }
}

/**
 * Production topology algorithm, isolated behind lookups so it can work with
 * the real World/TileCable adapter and with deterministic tests.
 *
 * A device may connect only when both endpoints touch the same physical
 * [CableNetwork] for the requested signal. Candidate order follows the cable
 * component's stable member order and then the six Minecraft directions.
 */
class WorldCableConnectionResolver(
    private val cableAt: (Vec3I) -> TileCable?,
    private val deviceAt: (Vec3I) -> CableDevice?,
    private val networksForSignal: (SignalKind) -> Sequence<CableNetwork> = { emptySequence() },
) : CableConnectionResolver {
    override fun <Master : CableDevice, Slave : CableDevice> reachableSlaves(
        port: MasterPort<Master, Slave>,
    ): Sequence<Pair<Slave, SlavePort<Slave, Master>>> = sequence {
        val getter = port.getSlavePort ?: return@sequence
        val seen = linkedSetOf<CableDevice>()

        for (network in networksTouching(port.owner.pos, port.signalKind)) {
            for (cable in network.members) {
                for (position in cable.pos.neighbors()) {
                    val candidate = deviceAt(position) ?: continue
                    if (candidate === port.owner || !seen.add(candidate)) continue
                    if (port.signalKind !in candidate.info.connectableSignals) continue
                    if (port.slaveTypes != null && port.slaveTypes.none { it.isInstance(candidate) }) continue

                    @Suppress("UNCHECKED_CAST")
                    val slave = candidate as Slave
                    yield(slave to getter(slave))
                }
            }
        }
    }

    override fun isReachable(from: Vec3I, to: Vec3I, signal: SignalKind): Boolean {
        val fromNetworks = networksTouching(from, signal).toSet()
        if (fromNetworks.isEmpty()) return false
        return networksTouching(to, signal).any { it in fromNetworks }
    }

    private fun networksTouching(position: Vec3I, signal: SignalKind): Sequence<CableNetwork> {
        // A physical cable adjacent to an unlinked proxy is not a device
        // endpoint.  Do not let such a dangling alias borrow reachability.
        val device = deviceAt(position) ?: return emptySequence()
        return (position.neighbors().asSequence()
            .mapNotNull(cableAt)
            .mapNotNull { it.networkFor(signal) }
            + networksForSignal(signal).filter { network -> network.members.any { cable -> cable.pos.neighbors().any { deviceAt(it) === device } } }
        ).distinct()
    }
}

private fun Vec3I.neighbors(): List<Vec3I> = listOf(up(), down(), north(), south(), east(), west())
