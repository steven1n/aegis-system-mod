package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I
import net.minecraft.util.EnumFacing

/**
 * Marker for a Block that can accept cable connections at all (regardless of
 * which specific TileEntity variant is currently placed there).
 * Rewritten from `cable/ICableConnectableBlock.kt`.
 */
interface ICableConnectableBlock {
    fun getConnectableInfo(pos: Vec3I): CableConnectableInfo
}

/**
 * A TileEntity that participates in the cable network: it can report which
 * signals it accepts, and (via the [MasterPort]/[SlavePort] fields it
 * declares) search for or accept connections to neighboring devices.
 *
 * Rewritten from `cable/ICableConnectableTile.kt`.
 */
interface ICableConnectableTile {
    val info: CableConnectableInfo
    val pos: Vec3I

    /** Read-only local shape detail; it never participates in topology or ports. */
    fun getCableExtendedLong(side: EnumFacing): Double = 0.0
}

/** Coordinate alias for one installed canonical device; aliases never become devices themselves. */
interface CableDeviceAlias { fun resolveCableDevice(): CableDevice? }

/**
 * Standard three-phase per-update-cycle lifecycle for any device that's part
 * of the cable network. Rewritten from `cable/ICableUpdateTile.kt`.
 *
 * This is *not* run every tick — [mil.usn.asm.cable.serializer.ConnectionHandlerServer]
 * only triggers a network update cycle when something has actually changed
 * (see the original mod's `needUpdate` flag), running these three phases in
 * order:
 *
 * 1. [doResetPhase] — validate existing connections, drop any that are no
 *    longer valid (device removed, no longer accepting, physically
 *    unreachable through the current cable network, etc).
 * 2. [doConnectPhase] — try to establish new connections for any free
 *    [MasterPort]s.
 * 3. [doSomethingPhase] — the device's own per-cycle business logic hook
 *    (e.g. actually distributing power, propagating a signal). This is
 *    deliberately the *only* phase most concrete devices need to override;
 *    the other two are handled generically by the port machinery.
 *
 * All three have no-op default implementations so a device that only cares
 * about, say, `doSomethingPhase` doesn't need to override the others.
 */
interface ICableUpdateTile {
    fun doResetPhase() {}
    fun doConnectPhase() {}
    fun doSomethingPhase() {}
}
