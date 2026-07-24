package mil.usn.asm.toolStruct.container

/**
 * A fixed-size array that throws on read until each slot has been
 * explicitly initialized, instead of silently returning garbage/null.
 *
 * Rewritten from `toolStruct/LateInitArray.kt`. This is the backing store
 * for things like a target-tracking history buffer: it's much better to
 * fail loudly the moment code reads a slot that hasn't been filled yet
 * (a real bug) than to quietly feed uninitialized data into a polynomial
 * curve fit and get a wrong-but-not-obviously-wrong trajectory prediction.
 */
class LateInitArray<T : Any>(size: Int) {
    private val array = arrayOfNulls<Any?>(size)
    private val initialized = BooleanArray(size)

    val size: Int get() = array.size

    fun isInitialized(index: Int): Boolean = initialized[index]

    @Suppress("UNCHECKED_CAST")
    operator fun get(index: Int): T {
        check(initialized[index]) { "LateInitArray slot $index has not been initialized yet" }
        return array[index] as T
    }

    operator fun set(index: Int, value: T) {
        array[index] = value
        initialized[index] = true
    }

    /** Iterates only if every slot has been initialized; throws otherwise. */
    fun iterator(): Iterator<T> {
        check(initialized.all { it }) { "LateInitArray has uninitialized slots" }
        @Suppress("UNCHECKED_CAST")
        return (array as Array<T>).iterator()
    }
}

/**
 * A lazily-initialized, resettable value slot: distinguishes "never set"
 * from "explicitly set to null" using a sentinel, so it can be reset back
 * to the "never set" state and re-initialized later.
 *
 * Rewritten from `toolStruct/ResettableLateinitVariable.kt`. This is the
 * mechanism behind "only run this coroutine/task while some condition
 * holds, and throw it away (not just pause it) once the condition stops
 * holding" — e.g. a "recommend fire" check that should restart fresh next
 * time it becomes relevant, rather than resume from where it left off.
 */
class ResettableLateinitVariable<T : Any> {
    private object Uninitialized

    private var value: Any? = Uninitialized

    fun get(): T? {
        @Suppress("UNCHECKED_CAST")
        return if (value === Uninitialized) null else value as T
    }

    fun getOrInit(initializer: () -> T): T {
        if (value === Uninitialized) {
            value = initializer()
        }
        @Suppress("UNCHECKED_CAST")
        return value as T
    }

    fun reset() {
        value = Uninitialized
    }
}