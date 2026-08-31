package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CableTest {

    private open class FakeDevice(override val pos: Vec3I) : CableDevice {
        override val info: CableConnectableInfo = CableConnectableInfo(setOf(SignalKind.White))
        val slave = SlavePort<FakeDevice, FakeDevice>(this)
    }

    private class OtherDevice(pos: Vec3I) : FakeDevice(pos)

    @Test
    fun `端口初始状态为未连接`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a, listOf(FakeDevice::class.java), SignalKind.White, { it.slave }
        )
        val slave = SlavePort<FakeDevice, FakeDevice>(b)

        assertFalse(master.hasConnection, "master 初始应未连接")
        assertFalse(slave.hasConnection, "slave 初始应未连接")
    }

    @Test
    fun `tryConnectTo 能与空闲且接受的 slave 建立双向连接`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a, listOf(FakeDevice::class.java), SignalKind.White, { it.slave }
        )
        val slave = b.slave

        assertTrue(master.tryConnectTo(sequenceOf(b to slave)), "首次连接应成功")
        assertTrue(master.hasConnection, "master 侧应已连上")
        assertTrue(slave.hasConnection, "slave 侧应已连上")
    }

    @Test
    fun `已连接后再次 tryConnectTo 是空操作`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a, listOf(FakeDevice::class.java), SignalKind.White, { it.slave }
        )
        val slave = b.slave
        master.tryConnectTo(sequenceOf(b to slave))

        assertTrue(master.tryConnectTo(sequenceOf(b to slave)), "已有连接意味着无需继续搜索")
    }

    @Test
    fun `disconnect 真正清除两侧连接`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a, listOf(FakeDevice::class.java), SignalKind.White, { it.slave }
        )
        val slave = b.slave
        master.tryConnectTo(sequenceOf(b to slave))

        master.disconnect()

        assertFalse(master.hasConnection, "master 应已断开")
        assertFalse(slave.hasConnection, "slave 应已断开")
    }

    @Test
    fun `从 slave 侧 disconnect 同样清除两侧连接`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a, listOf(FakeDevice::class.java), SignalKind.White, { it.slave }
        )
        val slave = b.slave
        master.tryConnectTo(sequenceOf(b to slave))

        slave.disconnect()

        assertFalse(master.hasConnection, "master 应已断开")
        assertFalse(slave.hasConnection, "slave 应已断开")
    }

    @Test
    fun `任一端口停止接受连接都会释放两侧`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a, listOf(FakeDevice::class.java), SignalKind.White, { it.slave }
        )
        val slave = b.slave

        master.tryConnectTo(sequenceOf(b to slave))
        master.accept = false
        assertFalse(master.hasConnection, "master 停止接受后应释放连接")
        assertFalse(slave.hasConnection, "master 停止接受后也应释放 slave")

        master.accept = true
        master.tryConnectTo(sequenceOf(b to slave))
        slave.accept = false
        assertFalse(master.hasConnection, "slave 停止接受后也应释放 master")
        assertFalse(slave.hasConnection, "slave 停止接受后应释放连接")
    }

    @Test
    fun `禁用端口返回完成但不会建立连接`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a, listOf(FakeDevice::class.java), SignalKind.White, { it.slave }
        )
        master.accept = false

        assertTrue(master.tryConnectTo(sequenceOf(b to b.slave)), "禁用端口无需继续搜索")
        assertFalse(master.hasConnection)
        assertFalse(b.slave.hasConnection)
    }

    @Test
    fun `没有可用 slave 时返回失败`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a, listOf(FakeDevice::class.java), SignalKind.White, { it.slave }
        )
        b.slave.accept = false

        assertFalse(master.tryConnectTo(sequenceOf(b to b.slave)))
        assertFalse(master.hasConnection)
    }

    @Test
    fun `连接事件在两端各发送一次建立与断开通知`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a, listOf(FakeDevice::class.java), SignalKind.White, { it.slave }
        )
        val masterEvents = mutableListOf<Boolean>()
        val slaveEvents = mutableListOf<Boolean>()
        master.onChangeConnection.add { connected -> masterEvents.add(connected) }
        b.slave.onChangeConnection.add { connected -> slaveEvents.add(connected) }

        master.tryConnectTo(sequenceOf(b to b.slave))
        master.disconnect()

        assertEquals(listOf(true, false), masterEvents)
        assertEquals(listOf(true, false), slaveEvents)
    }

    @Test
    fun `InfinitySlavePorts 始终保留恰好一个空闲尾槽`() {
        val slaveOwner = FakeDevice(Vec3I(0, 0, 0))
        val masterOwner = FakeDevice(Vec3I(9, 9, 9))
        val infinity = InfinitySlavePorts<FakeDevice, FakeDevice>(slaveOwner)
        val master = MasterPort<FakeDevice, FakeDevice>(masterOwner)

        assertEquals(1, infinity.snapshot().size, "全新实例应只有一个空闲槽")

        master.tryConnectTo(sequenceOf(slaveOwner to infinity.snapshot().first()))

        assertEquals(2, infinity.snapshot().size, "唯一的槽被占用后应自动长出新槽")
        assertFalse(infinity.snapshot()[1].hasConnection, "新长出的槽应是空闲的")
        assertEquals(1, infinity.connected().size, "connected() 应只报告被占用的那个槽")
    }

    @Test
    fun `walk 对每个可达设备恰好访问一次`() {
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

        val visited = PortsContainer(d1)
            .walk { device -> adjacency[device as FakeDevice] ?: emptyList() }
            .toList()

        assertEquals(4, visited.size, "应访问全部 4 个可达设备")
        assertEquals(4, visited.toSet().size, "每个设备只应被访问一次（环不能导致重复）")
        assertSame(d1, visited.first(), "遍历应从 owner 出发")
        assertTrue(d3 in visited, "应到达 2 跳外的 d3")
        assertTrue(d4 in visited, "应到达分支上的 d4")
    }

    @Test
    fun `PortsContainer reset phase disconnects a link no longer reachable`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(3, 0, 0))
        val master = MasterPort(a, listOf(FakeDevice::class.java), SignalKind.White) { it.slave }
        val container = PortsContainer(a, master)
        master.tryConnectTo(sequenceOf(b to b.slave))
        container.resolver = object : CableConnectionResolver {
            override fun <Master : CableDevice, Slave : CableDevice> reachableSlaves(
                port: MasterPort<Master, Slave>,
            ): Sequence<Pair<Slave, SlavePort<Slave, Master>>> = emptySequence()

            override fun isReachable(from: Vec3I, to: Vec3I, signal: SignalKind) = false
        }

        container.doResetPhase()

        assertFalse(master.hasConnection)
        assertFalse(b.slave.hasConnection)
    }

    @Test
    fun `world resolver connects devices touching one physical cable network`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(3, 0, 0))
        val firstCable = TileCable(Vec3I(1, 0, 0), CableKind.White)
        val secondCable = TileCable(Vec3I(2, 0, 0), CableKind.White)
        val cables = mapOf(firstCable.pos to firstCable, secondCable.pos to secondCable)
        val devices = mapOf(a.pos to a, b.pos to b)
        CableConnectionMaker.rebuildFrom(firstCable, cables::get)

        val master = MasterPort(a, listOf(FakeDevice::class.java), SignalKind.White) { it.slave }
        val container = PortsContainer(a, master)
        container.resolver = WorldCableConnectionResolver(cables::get, devices::get)

        container.doConnectPhase()

        assertTrue(master.hasConnection)
        assertSame(b, master.connection?.slaveTile)
        assertTrue(master.connection?.isValid(container.resolver) == true)
    }

    @Test
    fun `world resolver refuses devices on different cable components`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(4, 0, 0))
        val leftCable = TileCable(Vec3I(1, 0, 0), CableKind.White)
        val rightCable = TileCable(Vec3I(3, 0, 0), CableKind.White)
        val cables = mapOf(leftCable.pos to leftCable, rightCable.pos to rightCable)
        val devices = mapOf(a.pos to a, b.pos to b)
        CableConnectionMaker.rebuildFrom(leftCable, cables::get)
        CableConnectionMaker.rebuildFrom(rightCable, cables::get)

        val master = MasterPort(a, listOf(FakeDevice::class.java), SignalKind.White) { it.slave }
        val container = PortsContainer(a, master)
        container.resolver = WorldCableConnectionResolver(cables::get, devices::get)

        container.doConnectPhase()

        assertFalse(master.hasConnection)
    }

    @Test
    fun `resolver canonicalizes repeated proxy aliases to one core device and fails closed when dangling`() {
        // Neither canonical core touches a cable.  These are the two proxy
        // coordinates which expose the cores to the physical component.
        val owner = FakeDevice(Vec3I(0, 0, 2))
        val candidate = FakeDevice(Vec3I(3, 0, 2))
        val firstCable = TileCable(Vec3I(1, 0, 0), CableKind.White)
        val secondCable = TileCable(Vec3I(2, 0, 0), CableKind.White)
        val cables = mapOf(firstCable.pos to firstCable, secondCable.pos to secondCable)
        CableConnectionMaker.rebuildFrom(firstCable, cables::get)
        val aliases = mapOf(
            owner.pos to owner,
            Vec3I(1, 1, 0) to owner,
            candidate.pos to candidate,
            Vec3I(2, 1, 0) to candidate,
            Vec3I(2, -1, 0) to candidate,
        )
        val resolver = WorldCableConnectionResolver(cables::get, aliases::get, { sequenceOf(firstCable.networkFor(SignalKind.White)!!) })
        val master = MasterPort(owner, listOf(FakeDevice::class.java), SignalKind.White) { it.slave }

        val found = resolver.reachableSlaves(master).toList()
        assertEquals(1, found.size)
        assertSame(candidate, found.single().first)
        assertTrue(resolver.isReachable(owner.pos, candidate.pos, SignalKind.White))

        val wrongType = MasterPort<FakeDevice, FakeDevice>(owner, listOf(OtherDevice::class.java), SignalKind.White) { it.slave }
        assertTrue(resolver.reachableSlaves(wrongType).none())

        val dangling = WorldCableConnectionResolver(cables::get, { null }, { emptySequence() })
        assertFalse(dangling.isReachable(owner.pos, candidate.pos, SignalKind.White))
        assertTrue(dangling.reachableSlaves(master).none())
    }

    @Test
    fun `a cable that cannot carry the signal splits that signal network`() {
        val left = TileCable(Vec3I(0, 0, 0), CableKind.White)
        val barrier = TileCable(Vec3I(1, 0, 0), CableKind.Gray)
        val right = TileCable(Vec3I(2, 0, 0), CableKind.White)
        val cables = listOf(left, barrier, right).associateBy(TileCable::pos)

        CableConnectionMaker.rebuildFrom(left, cables::get)

        assertTrue(left.networkFor(SignalKind.White) != null)
        assertTrue(right.networkFor(SignalKind.White) != null)
        assertFalse(left.networkFor(SignalKind.White) === right.networkFor(SignalKind.White))
        assertEquals(null, barrier.networkFor(SignalKind.White))
    }
}
