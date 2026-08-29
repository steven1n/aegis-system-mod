package mil.usn.asm.machineI.uyk44

import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.RUYKMode
import mil.usn.asm.network.tileSync.UYK44ModeSetMessage
import mil.usn.asm.tileentity.CustomTileEntity
import net.minecraft.nbt.NBTTagCompound

abstract class TileUYK44(initialMode: UYK44Type) : CustomTileEntity(), CableDevice {
    private var _mode: UYK44Type = initialMode

    var mode: UYK44Type
        get() = _mode
        set(value) {
            if (_mode != value) {
                _mode = value
                worldObj.setTileEntity(xCoord, yCoord, zCoord, value.createTE())
                worldObj.markBlockForUpdate(xCoord, yCoord, zCoord)
                TickEventManager.setUpdate()
            }
        }

    override fun initEntity() {
        if (worldObj.isRemote) {
            PacketHandlerASM.sendPacketServer(RUYKMode(this))
        } else {
            PacketHandlerASM.sendPacketPlayersLoadingTheBlock(
                UYK44ModeSetMessage(this, mode),
                worldObj,
                xCoord,
                zCoord
            )
            mode = mode
        }
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        compound.setInteger("mode", mode.ordinal)
    }

    override fun readFromNBT(compound: NBTTagCompound) {
        super.readFromNBT(compound)
        if (compound.hasKey("mode")) {
            val idx = compound.getInteger("mode")
            val values = UYK44Type.values()
            val newMode = if (idx in values.indices) values[idx] else UYK44Type.None
            if (_mode != newMode) {
                _mode = newMode
            }
        }
    }
}

class TileSimpleUYK44(mode: UYK44Type = UYK44Type.None) : TileUYK44(mode) {
    override val info: CableConnectableInfo
        get() = CableConnectableInfo(setOf()) // Just an empty info for dummy tiles
}
