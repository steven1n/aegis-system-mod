package mil.usn.asm.observer

/**
 * Read-only, subscribe-only view of an event stream. Callers can attach a
 * listener but cannot broadcast — broadcasting is reserved for whoever holds
 * the backing [Subject]. This split is what gives the project its
 * "internal broadcast, external read-only" permission separation.
 *
 * Rewritten from `observer/Observable.kt`. The [invoke] operator lets callers
 * write `observable { ... }` instead of `observable.subscribe { ... }`.
 */
interface Observable<T> {
    fun subscribe(block: (T) -> Unit): Observer

    operator fun invoke(block: (T) -> Unit): Observer = subscribe(block)
}
