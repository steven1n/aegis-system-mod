package mil.usn.asm.machineO.usc42

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.enums.PowerCategory
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.AngPitchYawMessage
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.roateModelBase.RotateModelTileBase
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.AxisAlignedBB

class TileUSC42 : RotateModelTileBase(), CableDevice, IPowerControlledByUser {
    internal data class PowerObservation(val value: Boolean, val appliedClientTick: Long)
    private var powerObservation: PowerObservation? = null
    internal val lastPowerObservation: PowerObservation? get() = powerObservation

    override var power: Boolean = false
        set(value) {
            powerObservation = null
            field = value
        }
    override val powerCategory: PowerCategory = PowerCategory.Network
    override val powerName: String get() = getBlockType().unlocalizedName.substring(5)

    internal val rotation = USC42RotationState()
    val uykPort = MasterPort(this, listOf(TileUYK44DataLINK11::class.java), SignalKind.White) { it.usc42Port }
    override val portContainer = PortsContainer(this, uykPort)
    override val info: CableConnectableInfo get() = BlockUSC42.getConnectableInfo(pos)

    override fun initEntity() {
        TickEventManager.setUpdate()
        if (worldObj?.isRemote == true) PacketHandlerASM.sendPacketServer(RPowerMessage(this))
        validate()
    }

    override fun onUpdate() {
        if (rotation.tick(getBlockMetadata(), angleSPD, rotateONOFF)) sendAngles()
    }

    internal fun setTYP(yaw: Double, pitch: Double): Boolean {
        val complete = rotation.setTYP(yaw, pitch)
        sendAngles()
        return complete
    }

    internal fun applyAngles(pitch: Double, yaw: Double) = rotation.setAngPitchYaw(pitch, yaw)

    private fun sendAngles() {
        val world = worldObj ?: return
        if (!world.isRemote) PacketHandlerASM.sendPacketPlayersLoadingTheBlock(
            AngPitchYawMessage(this, rotation.tangPitch, rotation.tangYaw), world, xCoord, zCoord,
        )
    }

    internal fun recordPowerObservation(value: Boolean, appliedClientTick: Long) {
        if (worldObj?.isRemote == true && !isInvalid) powerObservation = PowerObservation(value, appliedClientTick)
    }

    internal fun clearPowerObservationForUnavailableClock() { powerObservation = null }

    override fun readFromNBT(compound: NBTTagCompound) {
        super.readFromNBT(compound)
        rotation.readFromNBT(compound)
        angleSPD = compound.getFloat("angleSPD")
        rotateONOFF = compound.getBoolean("rotateONOFF")
        power = compound.getBoolean("power")
        markDirty()
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        rotation.writeToNBT(compound)
        compound.setFloat("angleSPD", angleSPD)
        compound.setBoolean("rotateONOFF", rotateONOFF)
        compound.setBoolean("power", power)
    }

    override fun invalidate() {
        powerObservation = null
        portContainer.disconnectAll()
        val remote = worldObj?.isRemote
        super.invalidate()
        if (remote != null) TickEventManager.setUpdateAuto(remote)
    }

    override fun onChunkUnload() {
        powerObservation = null
        portContainer.disconnectAll()
        if (isInited) TickEventManager.unRegisterCableTickUpdate(this)
        worldObj?.let { TickEventManager.setUpdateAuto(it.isRemote) }
        super.onChunkUnload()
    }

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB = AxisAlignedBB.getBoundingBox(
        xCoord - 0.5, yCoord.toDouble(), zCoord - 0.5,
        xCoord + 1.5, yCoord + 2.0, zCoord + 1.5,
    )
}
