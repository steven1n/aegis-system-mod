package mil.usn.asm.machineO.nolQ2

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.tileentity.CustomTileEntity
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.NetworkManager
import net.minecraft.network.Packet
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import net.minecraft.util.AxisAlignedBB

class TileNOLQ2 : CustomTileEntity() {
    val enabled: Boolean = true

    override fun canUpdate(): Boolean = false

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB = AxisAlignedBB.getBoundingBox(
        xCoord - 0.5, yCoord.toDouble(), zCoord - 0.5,
        xCoord + 1.5, yCoord + 2.3, zCoord + 1.5,
    )

    override fun getDescriptionPacket(): Packet {
        val compound = NBTTagCompound()
        writeToNBT(compound)
        return S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, compound)
    }

    override fun onDataPacket(network: NetworkManager, packet: S35PacketUpdateTileEntity) {
        readFromNBT(packet.func_148857_g())
    }
}
