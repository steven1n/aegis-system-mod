package mil.usn.asm.observer

/**
 * Minimal manual smoke test for the `observer` module, run as a plain
 * `main()` (this project has no test source set yet — same convention as
 * [mil.usn.asm.cable.main]). Exercises the parts with actual behavior:
 * broadcast delivery, unsubscribe, the `by Subject()` property delegate,
 * concurrent-modification safety, and `subscribes { }` cleanup.
 */

/** A host that exposes a read-only Observable backed by a private Subject. */
private class EventSource {
    private val onValue = Subject<Int>()
    val observable: Observable<Int> by onValue
    fun emit(v: Int) = onValue(v)
}

fun main() {
    var failures = 0
    fun check(label: String, condition: Boolean) {
        val status = if (condition) "PASS" else "FAIL"
        if (!condition) failures++
        println("[$status] $label")
    }

    // --- 1. basic broadcast delivery ---
    val subject = Subject<Int>()
    val received = mutableListOf<Int>()
    val sub = subject.getObservable().subscribe { received.add(it) }
    subject(1); subject(2); subject(3)
    check("all broadcasts delivered in order", received == listOf(1, 2, 3))

    // --- 2. unsubscribe stops delivery ---
    sub.unsubscribe()
    subject(99)
    check("no delivery after unsubscribe", received == listOf(1, 2, 3))

    // --- 3. invoke() operator form of subscribe ---
    val observable: Observable<Int> = subject.getObservable()
    var last = -1
    val sub3 = observable { last = it }
    subject(42)
    check("invoke-form subscribe receives", last == 42)
    sub3.close() // Closeable form of unsubscribe
    subject(7)
    check("Closeable.close() unsubscribes", last == 42)

    // --- 4. by Subject() property delegate exposes read-only Observable ---
    val source = EventSource()
    val seen = mutableListOf<Int>()
    source.observable.subscribe { seen.add(it) }
    source.emit(10); source.emit(20)
    check("property-delegate Observable works", seen == listOf(10, 20))

    // --- 5. concurrent-modification safety: unsubscribe from inside callback ---
    val cmSubject = Subject<Int>()
    var cmCount = 0
    var cmError = false
    lateinit var selfKiller: Observer
    try {
        selfKiller = cmSubject.getObservable().subscribe {
            cmCount++
            selfKiller.unsubscribe() // mutate the set while it's being iterated
        }
        cmSubject.getObservable().subscribe { cmCount++ } // second listener must still fire
        cmSubject(1)
    } catch (e: ConcurrentModificationException) {
        cmError = true
    }
    check("no ConcurrentModificationException on self-unsubscribe", !cmError)
    check("both listeners fired on the broadcast", cmCount == 2)

    // --- 6. subscribes { } tears down all subscriptions afterward ---
    val batchSubject = Subject<Int>()
    var batchHits = 0
    val o1 = batchSubject.getObservable().subscribe { batchHits++ }
    val o2 = batchSubject.getObservable().subscribe { batchHits++ }
    subscribes(o1, o2) {
        batchSubject(1) // both active -> +2
    }
    batchSubject(2) // both should be gone -> +0
    check("subscribes{} keeps subs alive inside block", batchHits == 2)

    println(if (failures == 0) "\nALL PASSED" else "\n$failures FAILED")
}
