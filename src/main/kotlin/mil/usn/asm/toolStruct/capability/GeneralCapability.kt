package mil.usn.asm.toolStruct.capability

/** Something that force-loads a chunk it depends on (long-range missiles, ACTS training worlds). */
interface IChunkLoadHandler {
    fun chunkLoaderInit()
    fun releaseTicket()
}

/** Something that can judge whether an entity is a friend, for missile-vs-missile friendly-fire avoidance etc. */
interface IFriendIdentification {
    fun isFriend(entityId: Int): Boolean
}

/** Something whose 3D model should be loaded on a background thread at startup. */
interface IParallelModelLoad {
    fun loadModel()
}

/** A block that provides a seat entities can be mounted onto (console-style two-step "sit then operate" interaction). */
interface ISeat {
    fun setSeat(seatId: Int, seat: Any)
}

/**
 * A CD's "current network of connected devices" — implemented once for the
 * normal game mode (walks the real cable/port graph) and once for ACTS
 * training mode (walks a cloned, isolated device set). CD's core solving
 * logic depends only on this interface, not on which implementation is
 * behind it — see the original mod's `NormalNetworkData`/`ActsNetworkData`.
 */
interface IASMNetworkData