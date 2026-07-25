package mil.usn.asm.toolStruct

import mil.usn.asm.radarEntity.Ally
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * `toolStruct` 里几个基础类型的验证。
 *
 * 这批类是 2026-07-25 补 `toolStruct` 缺口时才补写的——该模块此前被误标为完成。
 * 枚举实参与查表尺寸都已用 javap 从原 jar 的 `<clinit>` 取回（Vineflower 会丢弃
 * 枚举构造实参），这里的断言就是守住那些线格式值。
 */
class ToolStructTypesTest {

    // ── EntityBasicInfo ───────────────────────────────────────────────────

    @Test
    fun `相等性只看 trackNo，不看会变的状态`() {
        val a = EntityBasicInfo(7, Ally.Friend, 100)
        val b = EntityBasicInfo(7, Ally.Enemy, null)

        assertEquals(a, b, "航迹号相同即同一条，敌我/编队号是状态不是身份")
        assertEquals(a.hashCode(), b.hashCode())
    }

    @Test
    fun `不同 trackNo 不相等`() {
        assertNotEquals(EntityBasicInfo(7, Ally.Friend, null), EntityBasicInfo(8, Ally.Friend, null))
    }

    @Test
    fun `次构造函数默认敌我为 Unknown`() {
        assertEquals(Ally.Unknown, EntityBasicInfo(1, null).ally)
    }

    @Test
    fun `ally 与 complexTrackNo 可变`() {
        val info = EntityBasicInfo(1, null)
        info.ally = Ally.Enemy
        info.complexTrackNo = 42

        assertEquals(Ally.Enemy, info.ally)
        assertEquals(42, info.complexTrackNo)
    }

    // ── Link11Mode ────────────────────────────────────────────────────────

    @Test
    fun `debugTypeId 是 1 起始的线格式值而非 ordinal`() {
        assertEquals(1, Link11Mode.Open.debugTypeId)
        assertEquals(2, Link11Mode.Join.debugTypeId)
        assertEquals(3, Link11Mode.Single.debugTypeId)
        assertEquals(4, Link11Mode.NotConnect.debugTypeId)
        // ordinal 从 0 起，与 debugTypeId 刻意错开
        assertEquals(0, Link11Mode.Open.ordinal)
    }

    @Test
    fun `每个模式都能由自己的 debugTypeId 反查回来`() {
        for (mode in Link11Mode.values()) {
            assertEquals(mode, Link11Mode.getDebugTypeFromInt(mode.debugTypeId))
        }
    }

    @Test
    fun `0 是保留值，反查直接抛异常而不是兜底`() {
        assertFailsWith<IllegalStateException> { Link11Mode.getDebugTypeFromInt(0) }
    }

    @Test
    fun `非法 debugTypeId 抛 IllegalArgumentException`() {
        assertFailsWith<IllegalArgumentException> { Link11Mode.getDebugTypeFromInt(99) }
    }

    // ── ASMRandom ─────────────────────────────────────────────────────────

    @Test
    fun `单参版本落在 0 到 max 之间`() {
        val rng = ASMRandom()
        repeat(500) {
            val v = rng.getRandomDouble(10.0)
            assertTrue(v >= 0.0 && v < 10.0, "越界: $v")
        }
    }

    @Test
    fun `双参版本落在 min 到 max 之间`() {
        val rng = ASMRandom()
        repeat(500) {
            val v = rng.getRandomDouble(5.0, -5.0)
            assertTrue(v >= -5.0 && v < 5.0, "越界: $v")
        }
    }

    @Test
    fun `两参数顺序颠倒也能得到同一区间`() {
        val rng = ASMRandom()
        repeat(500) {
            val v = rng.getRandomDouble(-5.0, 5.0)
            assertTrue(v >= -5.0 && v < 5.0, "顺序反了就越界: $v")
        }
    }

    @Test
    fun `查表确实覆盖到多个不同取值`() {
        val rng = ASMRandom()
        val seen = (1..2000).map { rng.getRandomDouble(1.0) }.toSet()
        // 表只有 256 项，取值必然有限但不该退化成常数
        assertTrue(seen.size > 50, "取值过于集中，查表可能没填满: ${seen.size} 种")
        assertTrue(seen.size <= 256, "取值多于表长，说明没走查表: ${seen.size} 种")
    }

    // ── WeaponEntityData ──────────────────────────────────────────────────
    // `WeaponEntityData` 是 sealed，测试模块无法构造匿名子类；`WeaponEntity` 又需要
    // 一个活的 MC `Entity`。它的 `pos` 组装逻辑等 `WeaponRadarEntityData` 落地后
    // （依赖 radarEntity.server）再一并覆盖。
}
