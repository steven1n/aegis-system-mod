package mil.usn.asm.toolStruct

/**
 * Manual smoke test for [TickRunnerImpl], run as a plain `main()` (see
 * `cable/CableSmokeTest.kt` for the same approach and rationale).
 *
 * The thing most worth verifying here isn't "does it compile" but "does
 * `doTick()` really advance exactly one suspension point per call, in the
 * right order" — a coroutine built on the low-level stdlib primitives is
 * easy to get subtly wrong (e.g. advancing zero or two steps per tick).
 * Each check below runs a single `doTick()` and immediately inspects state,
 * rather than running several ticks up front and checking at the end — the
 * whole point is to pin down the exact timeline, not just the final result.
 */
fun main() {
    var failures = 0
    fun check(label: String, condition: Boolean) {
        val status = if (condition) "PASS" else "FAIL"
        if (!condition) failures++
        println("[$status] $label")
    }

    // --- 1. Timeline check: waitTicks(3) + a standalone yield() ---
    val log = mutableListOf<String>()
    val runner = TickRunnerImpl {
        log.add("start")
        waitTicks(3)
        log.add("after-wait")
        yield()
        log.add("after-single-yield")
    }

    check("nothing has run before the first doTick()", log.isEmpty())

    val tick1 = runner.doTick()
    check("tick 1: 'start' has run and the coroutine suspended inside waitTicks", log == listOf("start") && tick1)

    val tick2 = runner.doTick()
    check("tick 2: still inside waitTicks, no new log entries yet", log == listOf("start") && tick2)

    val tick3 = runner.doTick()
    check("tick 3: still inside waitTicks (that's 3 ticks consumed by waitTicks(3))", log == listOf("start") && tick3)

    val tick4 = runner.doTick()
    check(
        "tick 4: waitTicks(3) has now returned, 'after-wait' logged, suspended on the standalone yield()",
        log == listOf("start", "after-wait") && tick4
    )

    val tick5 = runner.doTick()
    check(
        "tick 5: the standalone yield() returned, 'after-single-yield' logged, coroutine completed",
        log == listOf("start", "after-wait", "after-single-yield") && !tick5
    )

    val tick6 = runner.doTick()
    check("tick 6: already completed, doTick() keeps returning false with no further side effects",
        !tick6 && log.size == 3)

    // --- 2. A runner with no suspension points at all completes on the first doTick(). ---
    var ran = false
    val immediate = TickRunnerImpl { ran = true }
    val firstCallResult = immediate.doTick()
    check("a runner with no yields runs to completion on the very first doTick()", ran)
    check("doTick() reports 'finished' immediately for a runner with no yields", !firstCallResult)

    // --- 3. Exceptions thrown inside the coroutine surface from doTick(), not silently. ---
    val throwing = TickRunnerImpl { throw IllegalStateException("boom") }
    var threw = false
    try {
        throwing.doTick()
    } catch (e: IllegalStateException) {
        threw = e.message == "boom"
    }
    check("an exception inside the coroutine body propagates out of doTick()", threw)

    println()
    if (failures == 0) println("All checks passed.") else println("$failures check(s) FAILED.")
}