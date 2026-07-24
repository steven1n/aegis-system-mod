package mil.usn.asm.tileentity

import mil.usn.asm.vector.Vec3I
import net.minecraft.tileentity.TileEntity

/**
 * Common base class for every TileEntity in this mod.
 *
 * Rewritten from `toolStruct/CustomTileEntity.kt`. Provides:
 *  - a `tryInitEntity()`/`initEntity()` one-shot initialization hook
 *    (separate from the constructor, since a TileEntity's world/position
 *    aren't reliably available yet at construction time in Forge 1.7.10)
 *  - `updateEntity()` as an overridable per-tick hook
 *  - the `sendToLoadingPlayers` extension function, which is the mechanism
 *    behind CD's "only notify players actually watching this chunk"
 *    network optimization — it depends on the `getLoadingPlayersAt` method
 *    injected into vanilla `PlayerManager` by this project's ASM coreMod
 *    (see `coreMod`/`hooks` modules), which isn't wired up yet since
 *    `network`/`coreMod` haven't been rewritten — left as a clearly-marked
 *    placeholder for now, same pattern as `cable/WorldAccess.kt`.
 */
abstract class CustomTileEntity : TileEntity() {

    var isInited: Boolean = false
        private set

    val pos: Vec3I get() = Vec3I(this.xCoord, this.yCoord, this.zCoord)

    open fun initEntity() {}

    fun tryInitEntity() {
        if (!isInited) {
            initEntity()
            isInited = true
        }
    }

    /** Per-tick hook for subclasses to override — kept distinct from the real, inherited `TileEntity.updateEntity()` below to avoid a signature clash. */
    open fun onUpdate() {}

    final override fun updateEntity() {
        tryInitEntity()
        onUpdate()
    }
}

/**
 * TODO: depends on `coreMod`'s ASM-injected `PlayerManager.getLoadingPlayersAt`
 * and the `network` module's packet-sending infrastructure, neither of which
 * are rewritten yet. Wire this up once both exist; every call site only
 * depends on this function's signature.
 */
fun <T> CustomTileEntity.sendToLoadingPlayers(message: T) {
    // Placeholder: once `network`/`coreMod` are rewritten, this should look
    // up the players currently watching this tile's chunk (via the
    // coreMod-injected PlayerManager method) and send `message` to only
    // those players, instead of broadcasting to everyone.
}