package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I

/**
 * An auto-growing sequence of [SlavePort]s: it always keeps exactly one
 * unconnected ("free") slot available at the end. Anything that connects to
 * it consumes the current free slot, which causes a new one to grow.
 *
 * Rewritten from `cable/InfinitySlavePorts.kt`. This is what lets e.g. a CD's
 * `surfaceRadarPorts` accept an unbounded number of connected surface radars
 * without pre-declaring a fixed count: the list behaves like a socket strip
 * that keeps sprouting a new empty socket as soon as the last one is used.
 */
class InfinitySlavePorts<Slave : CableDevice, Master : CableDevice>(
    private val owner: Slave,
) : Sequence<SlavePort<Slave, Master>> {

    private val ports: MutableList<SlavePort<Slave, Master>> = mutableListOf()

    /** The current set of ports, including the always-present trailing free slot. */
    fun snapshot(): List<SlavePort<Slave, Master>> {
        ensureTrailingFreeSlot()
        return ports.toList()
    }

    private fun ensureTrailingFreeSlot() {
        val last = ports.lastOrNull()
        if (last == null || last.hasConnection) {
            ports.add(SlavePort(owner))
        }
    }

    /** All ports that currently have a connection (i.e. excluding the trailing free slot). */
    fun connected(): List<SlavePort<Slave, Master>> = ports.filter { it.hasConnection }

    /** Port offered to a master that is searching for a free endpoint. */
    fun availablePort(): SlavePort<Slave, Master> {
        ensureTrailingFreeSlot()
        return ports.first { !it.hasConnection }
    }

    override fun iterator(): Iterator<SlavePort<Slave, Master>> = snapshot().iterator()
}
