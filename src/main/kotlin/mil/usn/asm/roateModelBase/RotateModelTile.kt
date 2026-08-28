package mil.usn.asm.roateModelBase

import net.minecraft.nbt.NBTTagCompound

abstract class RotateModelTile : RotateModelTileBase() {
    var angle: Float = 0f
        internal set

    override fun onUpdate() {
        super.onUpdate()
        if (this.rotateONOFF) {
            this.angle = this.angle - this.angleSPD
            if (this.angle <= 0) {
                this.angle += 360.0F
            }
        }
    }

    override fun readFromNBT(compound: NBTTagCompound) {
        super.readFromNBT(compound)
        this.angle = compound.getFloat("angle")
        this.angleSPD = compound.getFloat("angleSPD")
        this.rotateONOFF = compound.getBoolean("rotateONOFF")
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        compound.setFloat("angle", this.angle)
        compound.setFloat("angleSPD", this.angleSPD)
        compound.setBoolean("rotateONOFF", this.rotateONOFF)
    }
}
