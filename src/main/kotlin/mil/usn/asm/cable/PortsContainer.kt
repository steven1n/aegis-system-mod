package mil.usn.asm.cable

/**
 * Holds all the [MasterPort]/[SlavePort]/[InfinitySlavePorts] a single device
 * declares, and provides breadth-first traversal of the network reachable
 * through them.
 *
 * Rewritten from `cable/PortsContainer.kt`. The BFS traversal
 * ([Walker]/[walk]) uses Kotlin's `sequence { yield(...) }` coroutine
 * builder, consistent with how the original project implements lazy
 * traversal elsewhere (e.g. range iteration, formation-split detection).
 */
class PortsContainer<Self : CableDevice>(private val owner: Self, vararg ports: Any) {
    var resolver: CableConnectionResolver = CableConnectionResolver.PreserveExisting

    private val masterPorts = mutableListOf<MasterPort<Self, *>>()
    private val slavePorts = mutableListOf<SlavePort<Self, *>>()
    private val infinitySlavePorts = mutableListOf<InfinitySlavePorts<Self, *>>()

    init {
        for (port in ports) {
            when (port) {
                is MasterPort<*, *> -> registerMaster(port as MasterPort<Self, *>)
                is SlavePort<*, *> -> registerSlave(port as SlavePort<Self, *>)
                is InfinitySlavePorts<*, *> -> registerInfinitySlaves(port as InfinitySlavePorts<Self, *>)
            }
        }
    }

    fun registerMaster(port: MasterPort<Self, *>) {
        masterPorts.add(port)
    }

    fun registerSlave(port: SlavePort<Self, *>) {
        slavePorts.add(port)
    }

    fun registerInfinitySlaves(ports: InfinitySlavePorts<Self, *>) {
        infinitySlavePorts.add(ports)
    }

    /** All ports registered on this device, for diagnostics/debug tooling (cf. `ItemDebugConnections`). */
    fun allPorts(): Triple<List<MasterPort<Self, *>>, List<SlavePort<Self, *>>, List<InfinitySlavePorts<Self, *>>> =
        Triple(masterPorts.toList(), slavePorts.toList(), infinitySlavePorts.toList())

    /** Drop every finite and dynamically-grown connection before a full client restore. */
    fun disconnectAll() {
        masterPorts.forEach { it.disconnect() }
        slavePorts.forEach { it.disconnect() }
        infinitySlavePorts.forEach { ports -> ports.snapshot().forEach { it.disconnect() } }
    }

    /** Validate and atomically release every stale connection before reconnecting. */
    fun doResetPhase() {
        masterPorts.forEach { it.checkValid(resolver) }
        slavePorts.forEach { it.checkValid(resolver) }
        infinitySlavePorts.forEach { ports -> ports.snapshot().forEach { it.checkValid(resolver) } }
    }

    /** Let every currently-free master search the physical cable topology once. */
    fun doConnectPhase() {
        masterPorts.forEach { it.tryConnectTo(resolver) }
    }

    /**
     * Breadth-first walk of every device transitively reachable from [owner]
     * through the cable/port network, each visited exactly once.
     *
     * @param neighborsOf given a device, returns its directly-connected peers
     *   (i.e. resolves each of that device's ports to the actual tile on the
     *   other end — this requires a world lookup, so it's supplied by the
     *   caller rather than baked into [PortsContainer] itself).
     */
    fun walk(neighborsOf: (CableDevice) -> Iterable<CableDevice>): Sequence<CableDevice> = sequence {
        val visited = linkedSetOf<CableDevice>(owner)
        val queue = ArrayDeque<CableDevice>()
        queue.add(owner)
        yield(owner)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (neighbor in neighborsOf(current)) {
                if (visited.add(neighbor)) {
                    queue.add(neighbor)
                    yield(neighbor)
                }
            }
        }
    }
}
