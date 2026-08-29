package mil.usn.asm

import mil.usn.asm.cable.ICableUpdateTile

object TickEventManager {
    @Suppress("UNUSED_PARAMETER")
    fun registerCableTickUpdate(CUi: ICableUpdateTile) {}
    @Suppress("UNUSED_PARAMETER")
    fun unRegisterCableTickUpdate(CUi: ICableUpdateTile) {}
    @Suppress("UNUSED_PARAMETER")
    fun setUpdateAuto(isClient: Boolean) {}
    fun setUpdate() {}
}
