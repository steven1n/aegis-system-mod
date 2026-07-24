package mil.usn.asm.toolStruct.container

/**
 * Abstracts "which direction to continue iterating" so the same traversal
 * code can walk a [MutableListIterator] forwards or backwards.
 *
 * Rewritten from `toolStruct/NextOp.kt`. This is the small piece that makes
 * a connected-components-style graph walk (e.g. detecting when a formation
 * of radar contacts has split apart) able to grow its frontier in either
 * direction without two near-duplicate loops.
 */
sealed class NextOp {
    abstract fun <T> has(iterator: ListIterator<T>): Boolean
    abstract fun <T> get(iterator: ListIterator<T>): T

    object Next : NextOp() {
        override fun <T> has(iterator: ListIterator<T>) = iterator.hasNext()
        override fun <T> get(iterator: ListIterator<T>) = iterator.next()
    }

    object Previous : NextOp() {
        override fun <T> has(iterator: ListIterator<T>) = iterator.hasPrevious()
        override fun <T> get(iterator: ListIterator<T>) = iterator.previous()
    }
}

/**
 * Iterates [this], letting [block] remove the current element via the
 * supplied [MutableIterator].
 *
 * Rewritten from `toolStruct/MutableIterableKt.kt`.
 */
inline fun <T> MutableIterable<T>.forEachWithRemove(block: (MutableIterator<T>, T) -> Unit) {
    val iterator = iterator()
    while (iterator.hasNext()) {
        block(iterator, iterator.next())
    }
}

/**
 * Iterates [this] starting at [startIndex], letting [block] decide whether
 * to keep advancing forwards or reverse direction by returning a [NextOp].
 *
 * Rewritten from `toolStruct/MutableIterableKt.kt`. This is the traversal
 * primitive a formation-splitting connected-components search builds on:
 * the caller doesn't need to write separate forward/backward loops, it just
 * returns [NextOp.Next] or [NextOp.Previous] from [block] each step.
 */
inline fun <T> MutableList<T>.forEachWithOperator(startIndex: Int = 0, block: (MutableListIterator<T>, T) -> NextOp) {
    val iterator = listIterator(startIndex)
    var direction: NextOp = NextOp.Next
    while (direction.has(iterator)) {
        val element = direction.get(iterator)
        direction = block(iterator, element)
    }
}