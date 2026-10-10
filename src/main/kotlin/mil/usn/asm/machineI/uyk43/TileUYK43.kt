package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.TickEventManager
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.RUYKMode
import mil.usn.asm.network.tileSync.UYKModeSetMessage
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.tileentity.sendToLoadingPlayers
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.NetworkManager
import net.minecraft.network.Packet
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.EnumFacing
import net.minecraft.world.World
import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.network.tileSync.RequestCableConnectionDataMessage

open class TileUYK43(initialMode: UYK43Type = UYK43Type.None) : CustomTileEntity(), mil.usn.asm.cable.CableDevice {
    private var currentMode: UYK43Type = initialMode
    private var pendingModeNbt: NBTTagCompound? = null
    private var requestedInstalledSnapshot = false

    var mode: UYK43Type
        get() = currentMode
        set(value) {
            if (currentMode == value && runtimeMatchesMode(value)) return

            currentMode = value
            val world = worldObj ?: return
            val x = xCoord
            val y = yCoord
            val z = zCoord
            val block = world.getBlock(x, y, z)
            val replacement = createNewTileEntityWithMode(value, world)
            world.setTileEntity(x, y, z, replacement)
            world.markBlockForUpdate(x, y, z)
            world.scheduleBlockUpdate(x, y, z, block, 20)
            TickEventManager.setUpdate()
        }
    private var init: Boolean = true
    override val info: CableConnectableInfo = CableConnectableInfo(setOf())

    override fun onUpdate() {
        if (installPendingModeReplacement()) return
        super.onUpdate()
        if (this.init) {
            if (this.worldObj.isRemote) {
                PacketHandlerASM.sendPacketServer(RUYKMode(this))
                requestInstalledSnapshot()
            } else {
                this.sendToLoadingPlayers(UYKModeSetMessage(this, this.mode))
            }
            this.init = false
        }
    }

    override fun getDescriptionPacket(): Packet {
        val tag = NBTTagCompound()
        tag.setInteger("mode", mode.ordinal)
        return S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag)
    }

    @SideOnly(Side.CLIENT)
    override fun onDataPacket(network: NetworkManager?, packet: S35PacketUpdateTileEntity) {
        if (worldObj?.isRemote == true) UYK43ClientSync.receive(this, packet)
    }

    internal fun requestInstalledSnapshot(send: () -> Unit = {
        PacketHandlerASM.sendPacketServer(RequestCableConnectionDataMessage())
    }): Boolean {
        val world = worldObj ?: return false
        if (!world.isRemote || !isInited || isInvalid || requestedInstalledSnapshot ||
            !runtimeMatchesMode(mode) ||
            !world.blockExists(xCoord, yCoord, zCoord) ||
            world.getBlock(xCoord, yCoord, zCoord) !== BlockUYK43 ||
            world.getTileEntity(xCoord, yCoord, zCoord) !== this) return false
        requestedInstalledSnapshot = true
        send()
        return true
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
            currentMode = newMode
            pendingModeNbt = if (runtimeMatchesMode(newMode)) null else compound.copy() as NBTTagCompound
        }
    }

    /**
     * Rehydrates legacy/base-tile saves as the concrete subtype selected by
     * their NBT. Normal saves already carry the concrete TileEntity id, but
     * early rewrite worlds only persisted `mode` on `TileUYK43`.
     */
    internal fun installPendingModeReplacement(): Boolean {
        val world = worldObj ?: return false
        val pending = pendingModeNbt ?: return false
        val x = xCoord
        val y = yCoord
        val z = zCoord
        val block = world.getBlock(x, y, z)
        val replacement = currentMode.createTE().also { it.readFromNBT(pending) }
        pendingModeNbt = null
        world.setTileEntity(x, y, z, replacement)
        world.markBlockForUpdate(x, y, z)
        world.scheduleBlockUpdate(x, y, z, block, 20)
        TickEventManager.setUpdateAuto(world.isRemote)
        return true
    }

    internal fun createPendingModeReplacement(): TileUYK43? {
        val nbt = pendingModeNbt ?: return null
        pendingModeNbt = null
        return currentMode.createTE().also { replacement -> replacement.readFromNBT(nbt) }
    }

    private fun runtimeMatchesMode(mode: UYK43Type): Boolean = mode.createTE().javaClass == javaClass

    /** Create the concrete terminal represented by [mode] before installing it into the world. */
    @Suppress("UNUSED_PARAMETER")
    fun createNewTileEntityWithMode(mode: UYK43Type, world: World): TileUYK43 = mode.createTE()

    override fun getCableExtendedLong(side: EnumFacing): Double {
        return when (side) {
            EnumFacing.UP, EnumFacing.DOWN -> 0.0
            else -> 0.25
        }
    }
}
