package mil.usn.asm.observer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * `observer` 模块的行为验证：广播投递、退订、`by Subject()` 属性委托、
 * 并发修改安全、`subscribes {}` 清理。
 *
 * 由 `src/main` 里的 `ObserverSmokeTest.kt`（`fun main()` + 手写 [PASS]/[FAIL]）
 * 迁移而来，断言逐条保留。
 */
class ObserverTest {

    /** 通过私有 Subject 对外只暴露只读 Observable 的宿主。 */
    private class EventSource {
        private val onValue = Subject<Int>()
        val observable: Observable<Int> by onValue
        fun emit(v: Int) = onValue(v)
    }

    @Test
    fun `广播按顺序全部投递`() {
        val subject = Subject<Int>()
        val received = mutableListOf<Int>()
        subject.getObservable().subscribe { received.add(it) }

        subject(1); subject(2); subject(3)

        assertEquals(listOf(1, 2, 3), received)
    }

    @Test
    fun `退订后不再投递`() {
        val subject = Subject<Int>()
        val received = mutableListOf<Int>()
        val sub = subject.getObservable().subscribe { received.add(it) }
        subject(1); subject(2); subject(3)

        sub.unsubscribe()
        subject(99)

        assertEquals(listOf(1, 2, 3), received, "退订后到达的值不应被收到")
    }

    @Test
    fun `invoke 形式的订阅可用，close 等价于退订`() {
        val subject = Subject<Int>()
        val observable: Observable<Int> = subject.getObservable()
        var last = -1

        val sub = observable { last = it }
        subject(42)
        assertEquals(42, last, "invoke 形式订阅应能收到广播")

        sub.close() // Closeable 形式的 unsubscribe
        subject(7)
        assertEquals(42, last, "close() 之后不应再收到")
    }

    @Test
    fun `by Subject 属性委托对外只暴露只读 Observable`() {
        val source = EventSource()
        val seen = mutableListOf<Int>()
        source.observable.subscribe { seen.add(it) }

        source.emit(10); source.emit(20)

        assertEquals(listOf(10, 20), seen)
    }

    @Test
    fun `回调内部自我退订不会抛 ConcurrentModificationException`() {
        val subject = Subject<Int>()
        var hits = 0
        var cmError = false
        lateinit var selfKiller: Observer

        try {
            selfKiller = subject.getObservable().subscribe {
                hits++
                selfKiller.unsubscribe() // 在集合被遍历时改动它
            }
            subject.getObservable().subscribe { hits++ } // 第二个监听者仍须触发
            subject(1)
        } catch (e: ConcurrentModificationException) {
            cmError = true
        }

        assertFalse(cmError, "自我退订不应破坏正在进行的广播遍历")
        assertEquals(2, hits, "同一次广播里两个监听者都应触发")
    }

    @Test
    fun `subscribes 块结束后自动清理全部订阅`() {
        val subject = Subject<Int>()
        var hits = 0
        val o1 = subject.getObservable().subscribe { hits++ }
        val o2 = subject.getObservable().subscribe { hits++ }

        subscribes(o1, o2) {
            subject(1) // 两个都活着 -> +2
        }
        subject(2) // 都该被清理掉了 -> +0

        assertEquals(2, hits)
    }

    @Test
    fun `全新 Subject 没有订阅者时广播不抛异常`() {
        val subject = Subject<Int>()
        subject(1) // 不应抛
        assertTrue(true)
    }
}
