package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CableTest {

    private class FakeDevice(override val pos: Vec3I) : CableDevice {
        override val info: CableConnectableInfo = CableConnectableInfo(setOf(SignalKind.White))
        val slave = SlavePort<FakeDevice, FakeDevice>(this)
    }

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

        assertFalse(master.tryConnectTo(sequenceOf(b to slave)), "重复连接应返回 false")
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
        slave.disconnect()

        assertFalse(master.hasConnection, "master 应已断开")
        assertFalse(slave.hasConnection, "slave 应已断开")
    }

    @Test
    fun `InfinitySlavePorts 始终保留恰好一个空闲尾槽`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val infinity = InfinitySlavePorts<FakeDevice, FakeDevice>(a)

        assertEquals(1, infinity.snapshot().size, "全新实例应只有一个空闲槽")

        val dummyDevice = FakeDevice(Vec3I(9, 9, 9))
        infinity.snapshot().first().bindTo(dummyDevice)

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
}
