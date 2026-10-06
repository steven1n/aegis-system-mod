package mil.usn.asm.machineO.bmd

import mil.usn.asm.cable.ICableConnectableTile
import mil.usn.asm.roateModelBase.RotateModelTileBase
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.NetworkManager
import net.minecraft.network.Packet
import net.minecraft.network.play.server.S35PacketUpdateTileEntity

/** Original BMD local state; intentionally separate from normalized surface-radar angles. */
abstract class TileBMD : RotateModelTileBase(), ICableConnectableTile {
    var angle: Float = 0f
        internal set

    override fun onUpdate() {
        super.onUpdate()
        if (rotateONOFF) {
            angle -= angleSPD
            if (angle <= 0f) angle = 360f
        }
    }

    override fun readFromNBT(compound: NBTTagCompound) {
        super.readFromNBT(compound)
        angle = compound.getFloat("angle")
        angleSPD = compound.getFloat("angleSPD")
        rotateONOFF = compound.getBoolean("rotateONOFF")
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        compound.setFloat("angle", angle)
        compound.setFloat("angleSPD", angleSPD)
        compound.setBoolean("rotateONOFF", rotateONOFF)
    }

    override fun getDescriptionPacket(): Packet {
        val compound = NBTTagCompound()
        writeToNBT(compound)
        return S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, compound)
    }

    override fun onDataPacket(network: NetworkManager?, packet: S35PacketUpdateTileEntity) {
        readFromNBT(packet.func_148857_g())
    }
}
