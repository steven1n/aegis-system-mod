package mil.usn.asm.tileentity

import cpw.mods.fml.common.network.simpleimpl.IMessage
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.ICableUpdateTile
import mil.usn.asm.network.PacketHandlerASM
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
 *    network optimization — it goes through the `getLoadingPlayersAt` method
 *    injected into vanilla `PlayerManager` by this project's ASM coreMod
 *    (see the `coreMod`/`hooks` modules). Fully wired up as of 2026-07-25,
 *    now that both `network` (A-layer) and `coreMod` exist.
 */
abstract class CustomTileEntity : TileEntity() {

    var isInited: Boolean = false
        private set

    open val pos: Vec3I get() = Vec3I(this.xCoord, this.yCoord, this.zCoord)

    open fun initEntity() {}

    fun tryInitEntity() {
        if (!isInited) {
            if (this is ICableUpdateTile) TickEventManager.registerCableTickUpdate(this)
            initEntity()
            isInited = true
        }
    }

    override fun invalidate() {
        if (this is ICableUpdateTile) TickEventManager.unRegisterCableTickUpdate(this)
        super.invalidate()
    }

    /** Per-tick hook for subclasses to override — kept distinct from the real, inherited `TileEntity.updateEntity()` below to avoid a signature clash. */
    open fun onUpdate() {}

    final override fun updateEntity() {
        tryInitEntity()
        onUpdate()
    }
}

/**
 * 把 [message] 只发给正在观察本 TileEntity 所在区块的玩家。
 *
 * 欠账已回补（2026-07-25）：`network` A 层提供发送通道，`coreMod` 注入的
 * `PlayerManager.getLoadingPlayersAt` 提供"谁在看这个区块"的查询能力，两者都到位后
 * 接通。客户端调用是无操作（世界不是 [net.minecraft.world.WorldServer] 时直接返回）。
 */
fun CustomTileEntity.sendToLoadingPlayers(message: IMessage) {
    val world = this.worldObj ?: return
    PacketHandlerASM.sendPacketPlayersLoadingTheBlock(message, world, this.xCoord, this.zCoord)
}
