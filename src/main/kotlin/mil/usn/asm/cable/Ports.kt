package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I
import net.minecraft.world.World

/** Anything a [MasterPort]/[SlavePort] pair can connect: a cable-aware, cable-updatable tile. */
interface CableDevice : ICableConnectableTile, ICableUpdateTile {
    /** Devices still being migrated may have no declared ports yet. */
    val portContainer: PortsContainer<out CableDevice>?
        get() = null

    override fun doResetPhase() {
        portContainer?.doResetPhase()
    }

    override fun doConnectPhase() {
        portContainer?.doConnectPhase()
    }
}

/**
 * An established link between one [MasterPort] and one [SlavePort].
 */
class Connection<Master : CableDevice, Slave : CableDevice>(
    val from: MasterPort<Master, Slave>,
    val to: SlavePort<Slave, Master>,
    val signalKind: SignalKind,
) {
    val masterTile: Master get() = from.owner
    val slaveTile: Slave get() = to.owner

    init {
        require(from.accept) { "master port is not accepting connections" }
        require(to.accept) { "slave port is not accepting connections" }
        check(!from.hasConnection) { "master port already has a connection" }
        check(!to.hasConnection) { "slave port already has a connection" }

        from.attach(this)
        try {
            to.attach(this)
        } catch (failure: Throwable) {
            from.detach(this)
            throw failure
        }
        from.notifyConnectionChanged(true)
        to.notifyConnectionChanged(true)
    }

    /** Disconnect this link atomically from both endpoint ports. */
    fun disconnect() {
        val detachedFrom = from.detach(this)
        val detachedTo = to.detach(this)
        if (detachedFrom) from.notifyConnectionChanged(false)
        if (detachedTo) to.notifyConnectionChanged(false)
    }

    fun isValid(world: World, reachable: (from: Vec3I, to: Vec3I, signal: SignalKind) -> Boolean): Boolean {
        if (!from.accept || !to.accept) return false
        val masterTE = masterTile as? net.minecraft.tileentity.TileEntity ?: return false
        val slaveTE = slaveTile as? net.minecraft.tileentity.TileEntity ?: return false
        if (masterTE.isInvalid() || slaveTE.isInvalid()) return false
        val masterTileFromWorld = world.getTileEntity(masterTile.pos.x, masterTile.pos.y, masterTile.pos.z)
        if (masterTileFromWorld !== masterTile) return false
        val slaveTileFromWorld = world.getTileEntity(slaveTile.pos.x, slaveTile.pos.y, slaveTile.pos.z)
        if (slaveTileFromWorld !== slaveTile) return false
        return reachable(masterTile.pos, slaveTile.pos, signalKind)
    }

    fun isValid(resolver: CableConnectionResolver): Boolean {
        if (!from.accept || !to.accept) return false
        val masterTE = masterTile as? net.minecraft.tileentity.TileEntity
        val slaveTE = slaveTile as? net.minecraft.tileentity.TileEntity
        if ((masterTE == null) != (slaveTE == null)) return false
        if (masterTE != null && slaveTE != null) {
            if (masterTE.isInvalid || slaveTE.isInvalid) return false
            val world = masterTE.worldObj ?: return false
            if (slaveTE.worldObj !== world) return false
            if (world.getTileEntity(masterTile.pos.x, masterTile.pos.y, masterTile.pos.z) !== masterTile) return false
            if (world.getTileEntity(slaveTile.pos.x, slaveTile.pos.y, slaveTile.pos.z) !== slaveTile) return false
        }
        return resolver.isReachable(masterTile.pos, slaveTile.pos, signalKind)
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
        set(value) {
            field = value
            if (!value) connection?.disconnect()
        }

    val hasConnection: Boolean get() = connection != null

    fun tryConnectTo(
        reachableSlaves: Sequence<Pair<Slave, SlavePort<Slave, Master>>>,
    ): Boolean {
        // The original return value means "no connection work remains": an
        // already-connected or disabled port therefore returns true too.
        if (!accept || hasConnection) return true
        for ((_, slave) in reachableSlaves) {
            if (!slave.accept || slave.hasConnection) continue
            Connection(this, slave, signalKind)
            return true
        }
        return false
    }

    internal fun tryConnectTo(resolver: CableConnectionResolver): Boolean =
        tryConnectTo(resolver.reachableSlaves(this))

    internal fun checkValid(resolver: CableConnectionResolver): Boolean {
        val current = connection ?: return false
        val valid = current.isValid(resolver)
        if (!valid) current.disconnect()
        return valid
    }

    fun disconnect() {
        connection?.disconnect()
    }

    /** Restore the authoritative server state without running topology search. */
    @Suppress("UNCHECKED_CAST")
    internal fun restoreConnection(accept: Boolean, target: CableDevice?) {
        disconnect()
        this.accept = accept
        if (!accept || target == null) return
        if (slaveTypes != null && slaveTypes.none { it.isInstance(target) }) return
        val getter = getSlavePort ?: return
        val slave = getter(target as Slave)
        if (!slave.accept || slave.hasConnection) return
        Connection(this, slave, signalKind)
    }

    internal fun attach(connection: Connection<Master, Slave>) {
        require(accept) { "master port is not accepting connections" }
        check(this.connection == null) { "master port already has a connection" }
        this.connection = connection
    }

    internal fun detach(connection: Connection<Master, Slave>): Boolean {
        if (this.connection !== connection) return false
        this.connection = null
        return true
    }

    internal fun notifyConnectionChanged(connected: Boolean) {
        onChangeConnection.toList().forEach { it(connected) }
    }
}

/**
 * The "passively accepts a connection" side of a port pair.
 */
class SlavePort<Slave : CableDevice, Master : CableDevice>(
    val owner: Slave,
) {
    var connection: Connection<Master, Slave>? = null
        private set

    val masterTile: Master? get() = connection?.masterTile
        
    val onChangeConnection = ArrayList<(Boolean) -> Unit>()

    var accept: Boolean = true
        set(value) {
            field = value
            if (!value) connection?.disconnect()
        }

    val hasConnection: Boolean get() = connection != null

    internal fun attach(connection: Connection<Master, Slave>) {
        require(accept) { "slave port is not accepting connections" }
        check(this.connection == null) { "slave port already has a connection" }
        this.connection = connection
    }

    fun disconnect() {
        connection?.disconnect()
    }

    internal fun restoreAccept(accept: Boolean) {
        this.accept = accept
    }

    internal fun checkValid(resolver: CableConnectionResolver): Boolean {
        val current = connection ?: return false
        val valid = current.isValid(resolver)
        if (!valid) current.disconnect()
        return valid
    }

    internal fun detach(connection: Connection<Master, Slave>): Boolean {
        if (this.connection !== connection) return false
        this.connection = null
        return true
    }

    internal fun notifyConnectionChanged(connected: Boolean) {
        onChangeConnection.toList().forEach { it(connected) }
    }
}
