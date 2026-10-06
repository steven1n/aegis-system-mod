package mil.usn.asm.machineO.nora1

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.machineI.uyk44.TileUYK44SatelliteTR
import mil.usn.asm.tileentity.CustomTileEntity
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.NetworkManager
import net.minecraft.network.Packet
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import net.minecraft.util.AxisAlignedBB

class TileNORA : CustomTileEntity(), CableDevice {
    // Original constructor state is dormant: normal presence is derived from live ports.
    private var enabled = true

    val uykPort = MasterPort(this, listOf(TileUYK44SatelliteTR::class.java), SignalKind.White) { it.norPort }
    override val portContainer = PortsContainer(this, uykPort)

    override val info: CableConnectableInfo
        get() = BlockNORA.getConnectableInfo(pos)

    override fun initEntity() {
        // CustomTileEntity.tryInitEntity has already performed the sole registration.
        TickEventManager.setUpdate()
    }

    override fun invalidate() {
        val isRemote = worldObj?.isRemote
        super.invalidate()
        if (isRemote != null) TickEventManager.setUpdateAuto(isRemote)
    }

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB = AxisAlignedBB.getBoundingBox(
        xCoord - 0.5, yCoord.toDouble(), zCoord - 0.5,
        xCoord + 1.5, yCoord + 2.1, zCoord + 1.5,
    )

    override fun getDescriptionPacket(): Packet {
        val compound = NBTTagCompound()
        writeToNBT(compound)
        return S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, compound)
    }

    override fun onDataPacket(network: NetworkManager?, packet: S35PacketUpdateTileEntity?) {
        readFromNBT(packet!!.func_148857_g())
    }
}
