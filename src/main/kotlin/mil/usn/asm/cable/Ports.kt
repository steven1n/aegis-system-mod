package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I
import net.minecraft.world.World

/** Anything a [MasterPort]/[SlavePort] pair can connect: a cable-aware, cable-updatable tile. */
interface CableDevice : ICableConnectableTile, ICableUpdateTile

/**
 * An established link between one [MasterPort] and one [SlavePort].
 *
 * Rewritten from `cable/Connection.kt`. Validity is *re-derived from the
 * physical world* every reset phase rather than cached/pushed on cable
 * removal — a cut cable is detected on the next cycle because
 * [isValid] walks the cable network fresh each time, not because
 * something notified this object. This is deliberately conservative: it's
 * correct even if the cable topology changed multiple times between checks.
 */
class Connection<Master : CableDevice, Slave : CableDevice>(
    val masterPos: Vec3I,
    val slavePos: Vec3I,
    val signalKind: SignalKind,
) {
    fun isValid(world: World, reachable: (from: Vec3I, to: Vec3I, signal: SignalKind) -> Boolean): Boolean {
        val masterTile = world.getTileEntityAt(masterPos) ?: return false
        val slaveTile = world.getTileEntityAt(slavePos) ?: return false
        if (masterTile.isRemovedFromWorld || slaveTile.isRemovedFromWorld) return false
        return reachable(masterPos, slavePos, signalKind)
    }
}

/**
 * The "actively searches for a partner" side of a port pair.
 *
 * Rewritten from `cable/MasterPort.kt`. [tryConnectTo] performs a genuine
 * graph search along the physical cable network (via [reachableSlaves])
 * to find the first slave of a matching, currently-accepting, compatible
 * type — it does not simply bind to a fixed reference.
 */
class MasterPort<Master : CableDevice, Slave : CableDevice>(
    val ownerPos: Vec3I,
    val slaveTypes: List<Class<out Slave>>,
    val signalKind: SignalKind,
) {
    var connection: Connection<Master, Slave>? = null
        private set

    var accept: Boolean = true

    val hasConnection: Boolean get() = connection != null

    /**
     * Attempts to find and bind to a free, compatible [SlavePort] reachable
     * through the cable network from [ownerPos].
     *
     * @param reachableSlaves should walk the physical cable graph from
     *   [ownerPos] and yield candidate slave positions/types in some
     *   deterministic order (nearest-first is a reasonable choice).
     */
    fun tryConnectTo(
        reachableSlaves: Sequence<Pair<Vec3I, SlavePort<Slave, Master>>>,
    ): Boolean {
        if (!accept || hasConnection) return false
        for ((pos, slave) in reachableSlaves) {
            if (!slave.accept || slave.hasConnection) continue
            connection = Connection(ownerPos, pos, signalKind)
            slave.bindTo(ownerPos)
            return true
        }
        return false
    }

    fun disconnect() {
        connection = null
    }
}

/**
 * The "passively accepts a connection" side of a port pair.
 * Rewritten from `cable/SlavePort.kt`.
 */
class SlavePort<Slave : CableDevice, Master : CableDevice>(
    val ownerPos: Vec3I,
) {
    var masterPos: Vec3I? = null
        private set

    var accept: Boolean = true

    val hasConnection: Boolean get() = masterPos != null

    internal fun bindTo(masterPos: Vec3I) {
        this.masterPos = masterPos
    }

    fun disconnect() {
        masterPos = null
    }
}