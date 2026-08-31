package mil.usn.asm.machineI.uyk44

import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.RUYKMode
import mil.usn.asm.network.tileSync.UYK44ModeSetMessage
import mil.usn.asm.tileentity.CustomTileEntity
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.EnumFacing

abstract class TileUYK44(initialMode: UYK44Type) : CustomTileEntity(), CableDevice {
    private var _mode: UYK44Type = initialMode
    private var pendingModeNbt: NBTTagCompound? = null

    var mode: UYK44Type
        get() = _mode
        set(value) {
            if (_mode != value) {
                _mode = value
                val world = worldObj ?: return
                world.setTileEntity(xCoord, yCoord, zCoord, value.createTE())
                world.markBlockForUpdate(xCoord, yCoord, zCoord)
                TickEventManager.setUpdate()
            }
        }

    override fun initEntity() {
        if (installPendingModeReplacement()) return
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
            _mode = newMode
            pendingModeNbt = if (runtimeMatchesMode(newMode)) null else compound.copy() as NBTTagCompound
        }
    }

    private fun installPendingModeReplacement(): Boolean {
        val replacement = createPendingModeReplacement() ?: return false
        val world = worldObj ?: return false
        replacement.setWorldObj(world)
        world.setTileEntity(xCoord, yCoord, zCoord, replacement)
        world.markBlockForUpdate(xCoord, yCoord, zCoord)
        TickEventManager.setUpdateAuto(world.isRemote)
        return true
    }

    internal fun createPendingModeReplacement(): TileUYK44? {
        val nbt = pendingModeNbt ?: return null
        pendingModeNbt = null
        return _mode.createTE().also { replacement -> replacement.readFromNBT(nbt) }
    }

    private fun runtimeMatchesMode(mode: UYK44Type): Boolean = mode.createTE().javaClass == javaClass

    override fun getCableExtendedLong(side: EnumFacing): Double = 0.2
}

class TileSimpleUYK44(mode: UYK44Type = UYK44Type.None) : TileUYK44(mode) {
    override val info: CableConnectableInfo
        get() = CableConnectableInfo(setOf()) // Just an empty info for dummy tiles
}
