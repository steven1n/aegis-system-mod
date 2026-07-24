package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I

/**
 * A minimal, manual smoke test for the core `cable` port machinery, run as
 * a plain `main()` rather than a formal test framework (this project has no
 * test source set wired up yet — this is meant to be run ad-hoc during
 * development, e.g. via IntelliJ's "run main" gutter icon, and deleted or
 * moved into a real test source set once one exists).
 *
 * It does NOT touch the real Minecraft `World` (no `WorldAccess` calls) —
 * it exercises [MasterPort]/[SlavePort]/[InfinitySlavePorts]/[PortsContainer]
 * purely as in-memory graph structures, which is exactly the part of the
 * design most worth validating before investing more time in the network
 * sync layer built on top of it.
 */

/** A minimal fake device: just enough to satisfy [CableDevice]. */
private class FakeDevice(override val pos: Vec3I) : CableDevice {
    override val info: CableConnectableInfo = CableConnectableInfo(setOf(SignalKind.White))
}

fun main() {
    var failures = 0
    fun check(label: String, condition: Boolean) {
        val status = if (condition) "PASS" else "FAIL"
        if (!condition) failures++
        println("[$status] $label")
    }

    // --- 1. MasterPort/SlavePort: does tryConnectTo actually bind? ---
    val a = FakeDevice(Vec3I(0, 0, 0))
    val b = FakeDevice(Vec3I(1, 0, 0))

    val masterOnA = MasterPort<FakeDevice, FakeDevice>(a.pos, listOf(FakeDevice::class.java), SignalKind.White)
    val slaveOnB = SlavePort<FakeDevice, FakeDevice>(b.pos)

    check("slave starts unconnected", !slaveOnB.hasConnection)
    check("master starts unconnected", !masterOnA.hasConnection)

    val connected = masterOnA.tryConnectTo(sequenceOf(b.pos to slaveOnB))
    check("tryConnectTo succeeds against a free, accepting slave", connected)
    check("master now has a connection", masterOnA.hasConnection)
    check("slave now has a connection", slaveOnB.hasConnection)

    val secondAttempt = masterOnA.tryConnectTo(sequenceOf(b.pos to slaveOnB))
    check("tryConnectTo is a no-op once already connected", !secondAttempt)

    masterOnA.disconnect()
    slaveOnB.disconnect()
    check("disconnect actually clears the connection (master)", !masterOnA.hasConnection)
    check("disconnect actually clears the connection (slave)", !slaveOnB.hasConnection)

    // --- 2. InfinitySlavePorts: does it keep exactly one trailing free slot? ---
    val infinityOwner = Vec3I(0, 0, 0)
    val infinity = InfinitySlavePorts<FakeDevice, FakeDevice>(infinityOwner)

    check("brand new InfinitySlavePorts has exactly one (free) slot", infinity.snapshot().size == 1)

    val firstSlot = infinity.snapshot().first()
    firstSlot.bindTo(Vec3I(9, 9, 9))
    check("InfinitySlavePorts grows to 2 slots once the only slot is used", infinity.snapshot().size == 2)
    check("the newly grown slot is free", !infinity.snapshot()[1].hasConnection)
    check("connected() reports exactly the used slot", infinity.connected().size == 1)

    // --- 3. PortsContainer.walk: does BFS visit every reachable device exactly once? ---
    // Build a small graph: d1 -- d2 -- d3
    //                             \
    //                              d4
    val d1 = FakeDevice(Vec3I(0, 0, 0))
    val d2 = FakeDevice(Vec3I(1, 0, 0))
    val d3 = FakeDevice(Vec3I(2, 0, 0))
    val d4 = FakeDevice(Vec3I(1, 1, 0))
    val adjacency = mapOf(
        d1 to listOf(d2),
        d2 to listOf(d1, d3, d4),
        d3 to listOf(d2),
        d4 to listOf(d2),
    )

    val container = PortsContainer(d1)
    val visited = container.walk { device -> adjacency[device] ?: emptyList() }.toList()

    check("walk visits all 4 reachable devices", visited.size == 4)
    check("walk visits each device exactly once", visited.toSet().size == 4)
    check("walk starts from the owner", visited.first() === d1)
    check("walk reaches the 2-hop-away device d3", d3 in visited)
    check("walk reaches the branch device d4", d4 in visited)

    println()
    if (failures == 0) {
        println("All checks passed.")
    } else {
        println("$failures check(s) FAILED.")
    }
}