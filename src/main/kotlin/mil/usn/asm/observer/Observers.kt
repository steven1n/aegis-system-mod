package mil.usn.asm.observer

/**
 * Runs [block] with a set of temporary subscriptions, guaranteeing every
 * [observers] entry is unsubscribed afterwards — whether [block] returns
 * normally or throws. The batch equivalent of `Closeable.use { }`.
 *
 * Rewritten from `observer/ObserverKt.kt`. Fits the "subscribe to a few
 * events, do some work, tear the subscriptions back down" pattern.
 */
inline fun subscribes(vararg observers: Observer, block: () -> Unit) {
    try {
        block()
    } finally {
        observers.forEach { it.unsubscribe() }
    }
}
