package mil.usn.asm.radarEntity

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import mil.usn.asm.radarEntity.debugPoint.DebugPointData
import mil.usn.asm.radarEntity.debugPoint.writeUpdateData
import mil.usn.asm.vector.Vec3D
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 调试点增量同步子系统的验证。
 *
 * 重点是两件容易写错的事：**只有真的变了才标脏**（否则每 tick 无谓重发），
 * 以及**删除靠哨兵名编码**（读端必须先判哨兵再决定要不要读坐标，两边格式耦合）。
 */
class DebugPointTest {

    /** 把 protected 的 [CommonEntityRadarAccess.getUpdateMap] 暴露出来供断言。 */
    private class TestAccess : CommonEntityRadarAccess() {
        public override fun getUpdateMap(): Map<String, DebugPointData?> = super.getUpdateMap()
    }

    @Test
    fun `新建调试点会进入增量集合`() {
        val era = TestAccess()
        era.setDebugPoint("p1", Vec3D(1.0, 2.0, 3.0), "预测点")

        val updates = era.getUpdateMap()
        assertEquals(setOf("p1"), updates.keys)
        assertEquals(Vec3D(1.0, 2.0, 3.0), updates["p1"]?.pos)
        assertEquals("预测点", updates["p1"]?.name)
    }

    @Test
    fun `位置真变了才算一次更新`() {
        val era = TestAccess()
        era.setDebugPoint("p1", Vec3D(1.0, 2.0, 3.0), "a")
        // 重复写入同一个位置：不该产生新的脏标记（集合去重后仍只有 p1）
        era.setDebugPoint("p1", Vec3D(1.0, 2.0, 3.0), "a")

        assertEquals(setOf("p1"), era.getUpdateMap().keys)
    }

    @Test
    fun `同一 id 重复 setDebugPoint 不会产生第二个实例`() {
        val era = TestAccess()
        era.setDebugPoint("p1", Vec3D(1.0, 2.0, 3.0), "a")
        era.setDebugPoint("p1", Vec3D(9.0, 9.0, 9.0), "b")

        val all = era.getAllDebugPoint()
        assertEquals(1, all.size, "putIfAbsent 应保证只有一个实例胜出")
        assertEquals("b", all.first().name, "名字应被后一次调用更新")
        assertEquals(Vec3D(9.0, 9.0, 9.0), all.first().pos)
    }

    @Test
    fun `删除后该 id 在增量里映射为 null`() {
        val era = TestAccess()
        era.setDebugPoint("p1", Vec3D(1.0, 2.0, 3.0), "a")
        era.removeDebugPoint("p1")

        val updates = era.getUpdateMap()
        assertTrue("p1" in updates, "删除也要通知客户端，所以 id 必须还在增量里")
        assertNull(updates["p1"], "已删除的点映射为 null，线格式里编码成删除哨兵")
        assertTrue(era.getAllDebugPoint().isEmpty())
    }

    @Test
    fun `删除不存在的 id 不产生更新`() {
        val era = TestAccess()
        era.removeDebugPoint("nope")
        assertTrue(era.getUpdateMap().isEmpty())
    }

    @Test
    fun `空 id 或空名字被拒绝`() {
        val era = TestAccess()
        assertFailsWith<IllegalArgumentException> { era.setDebugPoint("", Vec3D(0.0, 0.0, 0.0), "n") }
        assertFailsWith<IllegalArgumentException> { era.setDebugPoint("i", Vec3D(0.0, 0.0, 0.0), "") }
    }

    // ── 线格式 ────────────────────────────────────────────────────────────

    @Test
    fun `DebugPointData 全量往返`() {
        val original = DebugPointData("id-1", "名字", Vec3D(1.5, -2.5, 3.5))

        val out = ByteArrayOutputStream()
        DataOutputStream(out).use { original.writeData(it) }
        val back = DataInputStream(ByteArrayInputStream(out.toByteArray())).use {
            DebugPointData.readData(it)
        }

        assertEquals(original, back)
    }

    @Test
    fun `增量往返——存在的点`() {
        val entry = mapOf<String, DebugPointData?>(
            "id-1" to DebugPointData("id-1", "名字", Vec3D(1.0, 2.0, 3.0)),
        ).entries.first()

        val out = ByteArrayOutputStream()
        DataOutputStream(out).use { entry.writeUpdateData(it) }
        val (id, data) = DataInputStream(ByteArrayInputStream(out.toByteArray())).use {
            DebugPointData.readUpdateData(it)
        }

        assertEquals("id-1", id)
        assertEquals(Vec3D(1.0, 2.0, 3.0), data?.pos)
        assertEquals("名字", data?.name)
    }

    @Test
    fun `增量往返——删除哨兵，且不写坐标`() {
        val entry = mapOf<String, DebugPointData?>("id-1" to null).entries.first()

        val out = ByteArrayOutputStream()
        DataOutputStream(out).use { entry.writeUpdateData(it) }
        val bytes = out.toByteArray()

        val (id, data) = DataInputStream(ByteArrayInputStream(bytes)).use {
            DebugPointData.readUpdateData(it)
        }
        assertEquals("id-1", id)
        assertNull(data, "哨兵名应被识别为删除")

        // 删除记录只有 id + 哨兵名，绝不能带上 24 字节的坐标
        val withPos = ByteArrayOutputStream()
        DataOutputStream(withPos).use {
            mapOf<String, DebugPointData?>("id-1" to DebugPointData("id-1", "n", Vec3D(0.0, 0.0, 0.0)))
                .entries.first().writeUpdateData(it)
        }
        assertTrue(
            bytes.size < withPos.toByteArray().size,
            "删除记录必须短于带坐标的记录，否则说明多写了坐标",
        )
    }

    @Test
    fun `整批往返后 id 与内容都对得上`() {
        val updates = linkedMapOf<String, DebugPointData?>(
            "a" to DebugPointData("a", "甲", Vec3D(1.0, 1.0, 1.0)),
            "b" to null,
            "c" to DebugPointData("c", "丙", Vec3D(3.0, 3.0, 3.0)),
        )

        val out = ByteArrayOutputStream()
        DataOutputStream(out).use { dos -> updates.entries.forEach { it.writeUpdateData(dos) } }

        val back = linkedMapOf<String, DebugPointData?>()
        DataInputStream(ByteArrayInputStream(out.toByteArray())).use { dis ->
            repeat(updates.size) {
                val (id, data) = DebugPointData.readUpdateData(dis)
                back[id] = data
            }
        }

        assertEquals(updates.keys.toList(), back.keys.toList())
        assertEquals(updates["a"], back["a"])
        assertNull(back["b"])
        assertEquals(updates["c"], back["c"])
    }
}
