package mil.usn.asm.roateModelBase

import mil.usn.asm.tileentity.CustomTileEntity

open class RotateModelTileBase : CustomTileEntity() {
    var angleSPD: Float = 9.0F
        internal set

    var rotateONOFF: Boolean = true
        internal set

    fun setRotateONOFFCli(onOff: Boolean) {
        if (this.rotateONOFF != onOff) {
            this.rotateONOFF = onOff
            // PacketHandlerASM.sendPacketServer(RotateONOFFMessage(this, this.rotateONOFF))
        }
    }

    fun setRotateONOFFSer(onOff: Boolean) {
        if (this.rotateONOFF != onOff) {
            this.rotateONOFF = onOff
            // this.sendToLoadingPlayers(PacketHandlerASM.INSTANCE, RotateONOFFMessage(this, this.rotateONOFF))
        }
    }
}
