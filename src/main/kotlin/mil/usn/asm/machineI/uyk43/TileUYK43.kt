package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.TickEventManager
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.RUYKMode
import mil.usn.asm.network.tileSync.UYKModeSetMessage
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.tileentity.sendToLoadingPlayers
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.EnumFacing
import net.minecraft.world.World
import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly

open class TileUYK43(initialMode: UYK43Type = UYK43Type.None) : CustomTileEntity(), mil.usn.asm.cable.CableDevice {
    private var currentMode: UYK43Type = initialMode

    var mode: UYK43Type
        get() = currentMode
        set(value) {
            if (currentMode == value) return

            currentMode = value
            val world = worldObj ?: return
            world.setTileEntity(xCoord, yCoord, zCoord, createNewTileEntityWithMode(value, world))
            world.markBlockForUpdate(xCoord, yCoord, zCoord)
            world.scheduleBlockUpdate(xCoord, yCoord, zCoord, blockType, 20)
            TickEventManager.setUpdate()
        }
    private var init: Boolean = true
    override val info: CableConnectableInfo = CableConnectableInfo(setOf())

    override fun onUpdate() {
        super.onUpdate()
        if (this.init) {
            if (this.worldObj.isRemote) {
                PacketHandlerASM.sendPacketServer(RUYKMode(this))
            } else {
                this.sendToLoadingPlayers(UYKModeSetMessage(this, this.mode))
            }
            this.init = false
        }
    }

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB {
        val meta = this.getBlockMetadata() and 3
        return when (meta) {
            0 -> AxisAlignedBB.getBoundingBox(xCoord + 0.25, yCoord.toDouble(), zCoord + 0.3, xCoord + 0.75, yCoord + 1.8, zCoord + 0.9)
            1 -> AxisAlignedBB.getBoundingBox(xCoord + 0.1, yCoord.toDouble(), zCoord + 0.25, xCoord + 0.7, yCoord + 1.8, zCoord + 0.75)
            2 -> AxisAlignedBB.getBoundingBox(xCoord + 0.25, yCoord.toDouble(), zCoord + 0.1, xCoord + 0.75, yCoord + 1.8, zCoord + 0.7)
            3 -> AxisAlignedBB.getBoundingBox(xCoord + 0.3, yCoord.toDouble(), zCoord + 0.25, xCoord + 0.9, yCoord + 1.8, zCoord + 0.75)
            else -> AxisAlignedBB.getBoundingBox(xCoord.toDouble(), yCoord.toDouble(), zCoord.toDouble(), xCoord + 1.0, yCoord + 1.0, zCoord + 1.0)
        }
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        compound.setInteger("mode", this.mode.ordinal)
    }

    override fun readFromNBT(compound: NBTTagCompound) {
        super.readFromNBT(compound)
        if (compound.hasKey("mode")) {
            val ordinal = compound.getInteger("mode")
            val values = UYK43Type.values()
            val newMode = if (ordinal in values.indices) values[ordinal] else UYK43Type.None
            if (this.mode != newMode) {
                this.mode = newMode
                this.sendToLoadingPlayers(UYKModeSetMessage(this, newMode))
            }
        }
    }

    /** Create the concrete terminal represented by [mode] before installing it into the world. */
    fun createNewTileEntityWithMode(mode: UYK43Type, world: World): TileUYK43 {
        return mode.createTE().also { it.setWorldObj(world) }
    }

    fun getCableExtendedLong(side: EnumFacing): Double {
        return when (side) {
            EnumFacing.UP, EnumFacing.DOWN -> 0.0
            else -> 0.25
        }
    }
}
