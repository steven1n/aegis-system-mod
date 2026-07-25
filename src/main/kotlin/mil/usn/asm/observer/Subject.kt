package mil.usn.asm.observer

import kotlin.reflect.KProperty

/**
 * The broadcast side of the observer pair. Whoever holds the [Subject] can
 * fire events via [invoke]; everyone else only gets the [Observable] view.
 *
 * Rewritten from `observer/Subject.kt`. Two details are load-bearing:
 *
 *  - [invoke] snapshots the subscriber set (`toList()`) before iterating, so
 *    a listener that unsubscribes from inside its own callback can't trigger
 *    a ConcurrentModificationException.
 *  - [getValue] gives it the Kotlin property-delegate signature, so a class
 *    can expose `val onFoo: Observable<T> by Subject()` — the private Subject
 *    broadcasts, the public property is a read-only Observable — with no
 *    hand-written backing-field boilerplate.
 */
class Subject<T> {
    private val observerImpls: MutableSet<ObserverImpl> = LinkedHashSet()
    private val observable: Observable<T> = ObservableImpl()

    operator fun invoke(arg: T) {
        observerImpls.toList().forEach { it.invoke(arg) }
    }

    fun getObservable(): Observable<T> = observable

    operator fun getValue(thisRef: Any?, property: KProperty<*>): Observable<T> = observable

    private inner class ObservableImpl : Observable<T> {
        override fun subscribe(block: (T) -> Unit): Observer {
            val impl = ObserverImpl(block)
            observerImpls.add(impl)
            return impl
        }
    }

    private inner class ObserverImpl(val block: (T) -> Unit) : Observer {
        operator fun invoke(arg: T) = block(arg)

        override fun unsubscribe() {
            observerImpls.remove(this)
        }
    }
}
