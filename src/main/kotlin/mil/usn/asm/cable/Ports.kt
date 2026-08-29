package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I
import net.minecraft.world.World

/** Anything a [MasterPort]/[SlavePort] pair can connect: a cable-aware, cable-updatable tile. */
interface CableDevice : ICableConnectableTile, ICableUpdateTile {
}

/**
 * An established link between one [MasterPort] and one [SlavePort].
 */
class Connection<Master : CableDevice, Slave : CableDevice>(
    val masterTile: Master,
    val slaveTile: Slave,
    val signalKind: SignalKind,
) {
    fun isValid(world: World, reachable: (from: Vec3I, to: Vec3I, signal: SignalKind) -> Boolean): Boolean {
        val masterTE = masterTile as? net.minecraft.tileentity.TileEntity ?: return false
        val slaveTE = slaveTile as? net.minecraft.tileentity.TileEntity ?: return false
        if (masterTE.isInvalid() || slaveTE.isInvalid()) return false
        val masterTileFromWorld = world.getTileEntity(masterTile.pos.x, masterTile.pos.y, masterTile.pos.z)
        if (masterTileFromWorld !== masterTile) return false
        return reachable(masterTile.pos, slaveTile.pos, signalKind)
    }
}

/**
 * The "actively searches for a partner" side of a port pair.
 */
class MasterPort<Master : CableDevice, Slave : CableDevice>(
    val owner: Master,
    val slaveTypes: List<Class<out Slave>>? = null,
    val signalKind: SignalKind = SignalKind.Gray,
    val getSlavePort: ((Slave) -> SlavePort<Slave, Master>)? = null
) {
    var connection: Connection<Master, Slave>? = null
        private set
        
    val onChangeConnection = ArrayList<(Boolean) -> Unit>()

    var accept: Boolean = true

    val hasConnection: Boolean get() = connection != null

    fun tryConnectTo(
        reachableSlaves: Sequence<Pair<Slave, SlavePort<Slave, Master>>>,
    ): Boolean {
        if (!accept || hasConnection) return false
        for ((slaveTile, slave) in reachableSlaves) {
            if (!slave.accept || slave.hasConnection) continue
            connection = Connection(owner, slaveTile, signalKind)
            onChangeConnection.forEach { it(true) }
            slave.bindTo(owner)
            return true
        }
        return false
    }

    fun disconnect() {
        if (connection != null) {
            connection = null
            onChangeConnection.forEach { it(false) }
        }
    }
}

/**
 * The "passively accepts a connection" side of a port pair.
 */
class SlavePort<Slave : CableDevice, Master : CableDevice>(
    val owner: Slave,
) {
    var masterTile: Master? = null
        private set
        
    val onChangeConnection = ArrayList<(Boolean) -> Unit>()

    var accept: Boolean = true

    val hasConnection: Boolean get() = masterTile != null

    internal fun bindTo(masterTile: Master) {
        this.masterTile = masterTile
        onChangeConnection.forEach { it(true) }
    }

    fun disconnect() {
        if (masterTile != null) {
            masterTile = null
            onChangeConnection.forEach { it(false) }
        }
    }
}