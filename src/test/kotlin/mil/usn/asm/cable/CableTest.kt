package mil.usn.asm.cable

import mil.usn.asm.vector.Vec3I
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * `cable` 端口机制的行为验证。
 *
 * 不触碰真实的 Minecraft `World`（不调用 `WorldAccess`）——纯粹把
 * [MasterPort]/[SlavePort]/[InfinitySlavePorts]/[PortsContainer] 当作内存里的图
 * 结构来验证，这正是整套设计里最值得先验证的部分。
 *
 * 由 `src/main` 里的 `CableSmokeTest.kt` 迁移而来，断言逐条保留。
 */
class CableTest {

    /** 满足 [CableDevice] 的最小假设备。 */
    private class FakeDevice(override val pos: Vec3I) : CableDevice {
        override val info: CableConnectableInfo = CableConnectableInfo(setOf(SignalKind.White))
    }

    // ── MasterPort / SlavePort ────────────────────────────────────────────

    @Test
    fun `端口初始状态为未连接`() {
        val master = MasterPort<FakeDevice, FakeDevice>(
            Vec3I(0, 0, 0), listOf(FakeDevice::class.java), SignalKind.White,
        )
        val slave = SlavePort<FakeDevice, FakeDevice>(Vec3I(1, 0, 0))

        assertFalse(master.hasConnection, "master 初始应未连接")
        assertFalse(slave.hasConnection, "slave 初始应未连接")
    }

    @Test
    fun `tryConnectTo 能与空闲且接受的 slave 建立双向连接`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a.pos, listOf(FakeDevice::class.java), SignalKind.White,
        )
        val slave = SlavePort<FakeDevice, FakeDevice>(b.pos)

        assertTrue(master.tryConnectTo(sequenceOf(b.pos to slave)), "首次连接应成功")
        assertTrue(master.hasConnection, "master 侧应已连上")
        assertTrue(slave.hasConnection, "slave 侧应已连上")
    }

    @Test
    fun `已连接后再次 tryConnectTo 是空操作`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a.pos, listOf(FakeDevice::class.java), SignalKind.White,
        )
        val slave = SlavePort<FakeDevice, FakeDevice>(b.pos)
        master.tryConnectTo(sequenceOf(b.pos to slave))

        assertFalse(master.tryConnectTo(sequenceOf(b.pos to slave)), "重复连接应返回 false")
    }

    @Test
    fun `disconnect 真正清除两侧连接`() {
        val a = FakeDevice(Vec3I(0, 0, 0))
        val b = FakeDevice(Vec3I(1, 0, 0))
        val master = MasterPort<FakeDevice, FakeDevice>(
            a.pos, listOf(FakeDevice::class.java), SignalKind.White,
        )
        val slave = SlavePort<FakeDevice, FakeDevice>(b.pos)
        master.tryConnectTo(sequenceOf(b.pos to slave))

        master.disconnect()
        slave.disconnect()

        assertFalse(master.hasConnection, "master 应已断开")
        assertFalse(slave.hasConnection, "slave 应已断开")
    }

    // ── InfinitySlavePorts ────────────────────────────────────────────────

    @Test
    fun `InfinitySlavePorts 始终保留恰好一个空闲尾槽`() {
        val infinity = InfinitySlavePorts<FakeDevice, FakeDevice>(Vec3I(0, 0, 0))

        assertEquals(1, infinity.snapshot().size, "全新实例应只有一个空闲槽")

        infinity.snapshot().first().bindTo(Vec3I(9, 9, 9))

        assertEquals(2, infinity.snapshot().size, "唯一的槽被占用后应自动长出新槽")
        assertFalse(infinity.snapshot()[1].hasConnection, "新长出的槽应是空闲的")
        assertEquals(1, infinity.connected().size, "connected() 应只报告被占用的那个槽")
    }

    // ── PortsContainer.walk（BFS 图遍历）─────────────────────────────────

    @Test
    fun `walk 对每个可达设备恰好访问一次`() {
        // 图形状：d1 -- d2 -- d3
        //                \
        //                 d4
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
            .walk { device -> adjacency[device] ?: emptyList() }
            .toList()

        assertEquals(4, visited.size, "应访问全部 4 个可达设备")
        assertEquals(4, visited.toSet().size, "每个设备只应被访问一次（环不能导致重复）")
        assertSame(d1, visited.first(), "遍历应从 owner 出发")
        assertTrue(d3 in visited, "应到达 2 跳外的 d3")
        assertTrue(d4 in visited, "应到达分支上的 d4")
    }
}
