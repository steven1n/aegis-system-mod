package mil.usn.asm.observer

import java.io.Closeable

/**
 * A live subscription handle. Cancelling it detaches the callback from its
 * [Subject]. Implements [Closeable] so a subscription can be scoped with
 * `use { ... }` and torn down automatically on scope exit.
 *
 * Rewritten from `observer/Observer.kt`.
 */
interface Observer : Closeable {
    fun unsubscribe()

    override fun close() = unsubscribe()
}
