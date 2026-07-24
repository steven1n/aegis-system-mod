package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I
import mil.usn.asm.vector.down
import mil.usn.asm.vector.east
import mil.usn.asm.vector.north
import mil.usn.asm.vector.south
import mil.usn.asm.vector.up
import mil.usn.asm.vector.west
import net.minecraft.world.World

/**
 * A shared identity for one contiguous run of physically-connected cable
 * blocks of a single [SignalKind]. Every [TileCable] in the same run holds a
 * reference to the same [CableNetwork] instance for a given signal.
 *
 * Rewritten from the original mod's `TileCable`-side network grouping
 * (discovered during reverse engineering as `CableConnectionMaker` — a
 * mechanism *separate from* the Master/Slave port graph search in
 * [MasterPort]/[SlavePort]: this groups the physical cable blocks
 * themselves, so "is this cable part of network X" can be answered by
 * reference comparison instead of re-walking the cable graph every time).
 */
class CableNetwork(val signalKind: SignalKind) {
    val members: MutableSet<TileCable> = linkedSetOf()
}

/**
 * A physical cable block/tile. Rewritten from `block.cable/TileCable.kt`.
 *
 * Holds one [CableNetwork] reference per [SignalKind] it can carry (a
 * [CableKind.Black] cable carries both). These are (re)computed by
 * [CableConnectionMaker] whenever the physical cable topology might have
 * changed (block placed/broken nearby).
 */
class TileCable(
    val pos: Vec3I,
    val kind: CableKind,
) {
    private val networks: MutableMap<SignalKind, CableNetwork> = mutableMapOf()

    fun networkFor(signal: SignalKind): CableNetwork? = networks[signal]

    internal fun setNetwork(signal: SignalKind, network: CableNetwork) {
        networks[signal] = network
    }

    internal fun clearNetworks() {
        networks.clear()
    }

    /** Which [SignalKind]s this specific cable block can carry, from its [kind]. */
    val carriedSignals: Set<SignalKind>
        get() = SignalKind.values().filter { kind in it.cables }.toSet()
}

/**
 * Rebuilds the [CableNetwork] groupings for one connected component of
 * physical cable blocks, starting from a single [TileCable].
 *
 * Rewritten from `block.cable/CableConnectionMaker.kt`. This is a flood-fill
 * (BFS) over the six neighboring positions of each discovered cable block —
 * a classic "connected component" grouping technique, functionally similar
 * to how pipe/wire networks are grouped in mods like BuildCraft/IndustrialCraft.
 *
 * Call this whenever a cable block is placed or removed, seeded from the
 * block that changed (or from any of its former neighbors, for the removal
 * case, since the previously-single component may now be split in two).
 */
object CableConnectionMaker {

    fun rebuildFrom(start: TileCable, lookupCableAt: (Vec3I) -> TileCable?) {
        val allCables = floodFill(start, lookupCableAt)
        allCables.forEach { it.clearNetworks() }
        assignNetworks(allCables)
    }

    private fun floodFill(start: TileCable, lookupCableAt: (Vec3I) -> TileCable?): Set<TileCable> {
        val visited = linkedSetOf(start)
        val queue = ArrayDeque<TileCable>()
        queue.add(start)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (neighborPos in current.pos.sixNeighbors()) {
                val neighbor = lookupCableAt(neighborPos) ?: continue
                if (visited.add(neighbor)) {
                    queue.add(neighbor)
                }
            }
        }
        return visited
    }

    /**
     * Within one physically-connected component, group cables by which
     * [SignalKind]s they carry and assign a shared [CableNetwork] per group.
     * A [CableKind.Black] cable participates in both its groups (it's the
     * "universal" cable, matching [SignalKind.cables]).
     */
    private fun assignNetworks(cables: Set<TileCable>) {
        for (signal in SignalKind.values()) {
            val membersForSignal = cables.filter { signal in it.carriedSignals }
            if (membersForSignal.isEmpty()) continue
            val network = CableNetwork(signal)
            network.members.addAll(membersForSignal)
            membersForSignal.forEach { it.setNetwork(signal, network) }
        }
    }
}

private fun Vec3I.sixNeighbors(): List<Vec3I> = listOf(up(), down(), north(), south(), east(), west())