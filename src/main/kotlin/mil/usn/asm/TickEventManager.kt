package mil.usn.asm

import mil.usn.asm.cable.ICableUpdateTile

object TickEventManager {
    fun registerCableTickUpdate(CUi: ICableUpdateTile) {}
    fun unRegisterCableTickUpdate(CUi: ICableUpdateTile) {}
    fun setUpdateAuto(isClient: Boolean) {}
    fun setUpdate() {}
}
