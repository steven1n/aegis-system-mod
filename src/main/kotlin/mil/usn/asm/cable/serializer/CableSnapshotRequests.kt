package mil.usn.asm.cable.serializer

/** A single outstanding Packet 99 refresh per player and captured World. */
internal class CableSnapshotRequests<P : Any, W : Any> {
    private val pending = java.util.IdentityHashMap<P, W>()

    val size: Int get() = pending.size

    fun request(player: P, world: W, live: (P, W) -> Boolean): Boolean {
        if (!live(player, world)) return false
        pending[player] = world
        return true
    }

    fun flush(live: (P, W) -> Boolean, allow: (P) -> Boolean, send: (P) -> Unit) {
        val iterator = pending.iterator()
        while (iterator.hasNext()) {
            val (player, world) = iterator.next()
            if (!live(player, world)) {
                iterator.remove()
                continue
            }
            if (allow(player)) {
                send(player)
                iterator.remove()
            }
        }
    }

    fun removeWorld(world: W) { pending.entries.removeAll { it.value === world } }

    fun clear() { pending.clear() }
}
