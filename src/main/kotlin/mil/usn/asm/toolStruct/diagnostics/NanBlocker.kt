package mil.usn.asm.toolStruct.diagnostics

import java.io.Closeable

/**
 * Collects NaN occurrences over the lifetime of one calculation scope
 * without interrupting it, then decides what to do about them when the
 * scope closes.
 *
 * Rewritten from `toolStruct/NanBlocker.kt`. The "record now, decide later"
 * split matters: `nanBlocking` extension functions below never change the
 * value they're wrapping (even if it's NaN) — they just log where it came
 * from — so a single stray NaN doesn't abort an otherwise-recoverable
 * calculation mid-flight. Only when [close] runs (typically via
 * `use { ... }`) does the accumulated report get surfaced, and only *then*
 * does it optionally escalate to a thrown exception (gated by
 * [crashOnNan], analogous to the original's `ASMDebug.nanCrashEnabled`
 * switch: noisy-but-safe in production, loud in debug builds).
 */
class NanBlocker(
    private val prefix: String,
    private val crashOnNan: Boolean = false,
    private val logger: (String) -> Unit = { println(it) },
) : Closeable {

    private val occurrences = mutableListOf<Pair<String, List<StackTraceElement>>>()

    fun nan(name: String) {
        // Drop this frame itself and the immediate `nanBlocking` caller frame
        // so the recorded trace starts at the actual call site of interest.
        val trace = Thread.currentThread().stackTrace.drop(3)
        occurrences.add(name to trace)
    }

    override fun close() {
        if (occurrences.isEmpty()) return

        logger("[$prefix] ${occurrences.size} NaN occurrence(s) detected:")
        for ((name, trace) in occurrences) {
            logger("  - $name")
            trace.take(5).forEach { logger("      at $it") }
        }

        if (crashOnNan) {
            throw IllegalStateException(
                "[$prefix] NaN detected in ${occurrences.size} location(s): " +
                        occurrences.joinToString(", ") { it.first }
            )
        }
    }
}

fun Double.nanBlocking(name: String, blocker: NanBlocker): Double {
    if (this.isNaN()) blocker.nan(name)
    return this
}

fun Float.nanBlocking(name: String, blocker: NanBlocker): Float {
    if (this.isNaN()) blocker.nan(name)
    return this
}