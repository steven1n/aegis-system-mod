package mil.usn.asm.toolStruct.tick

import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.createCoroutine
import kotlin.coroutines.intrinsics.COROUTINE_SUSPENDED
import kotlin.coroutines.intrinsics.suspendCoroutineUninterceptedOrReturn
import kotlin.coroutines.resume

/** Anything that can be advanced one game tick at a time. */
interface ITickRunner {
    /** Advances by one tick. Returns `true` if there's more work left, `false` once finished. */
    fun doTick(): Boolean
}

/**
 * Lets business logic that spans multiple game ticks be written as
 * near-synchronous code (`launch(); waitTicks(80); confirm()`) instead of a
 * hand-rolled state machine.
 *
 * Rewritten from `toolStruct/TickRunnerImpl.kt`. Built directly on Kotlin's
 * stdlib `kotlin.coroutines` primitives (no `kotlinx-coroutines` dependency
 * needed) — [doTick] drives the coroutine forward exactly one suspension
 * point (one call to [yield] or one step of [waitTicks]) per invocation,
 * which is what a Minecraft `updateEntity`/`doSomethingPhase` tick hook is
 * expected to call once per tick.
 */
class TickRunnerImpl(private val block: suspend TickRunnerImpl.() -> Unit) : ITickRunner {

    private enum class State { READY, SUSPENDED, DONE }

    private var state = State.READY
    private var continuation: Continuation<Unit>? = null
    private var pendingFailure: Throwable? = null

    private val completion = object : Continuation<Unit> {
        override val context: CoroutineContext = EmptyCoroutineContext
        override fun resumeWith(result: Result<Unit>) {
            state = State.DONE
            result.exceptionOrNull()?.let { pendingFailure = it }
        }
    }

    suspend fun yield() {
        state = State.SUSPENDED
        suspendCoroutineUninterceptedOrReturn<Unit> { cont ->
            continuation = cont
            COROUTINE_SUSPENDED
        }
    }

    suspend fun waitTicks(count: Int) {
        repeat(count) { yield() }
    }

    override fun doTick(): Boolean {
        when (state) {
            State.DONE -> return false
            State.READY -> block.createCoroutine(this, completion).resume(Unit)
            State.SUSPENDED -> {
                val cont = continuation ?: error("TickRunnerImpl is SUSPENDED but has no continuation")
                continuation = null
                cont.resume(Unit)
            }
        }
        pendingFailure?.let { throw it }
        return state != State.DONE
    }
}

/** Convenience for the common "wait N ticks then do something" pattern without hand-writing the enclosing boilerplate. */
fun tickRunner(block: suspend TickRunnerImpl.() -> Unit): TickRunnerImpl = TickRunnerImpl(block)