package mil.usn.asm.machineO.strAntena

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.tileentity.CustomTileEntity
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.NetworkManager
import net.minecraft.network.Packet
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import net.minecraft.util.AxisAlignedBB

class TileSTR : CustomTileEntity() {
    var netChannelNum: Int = 1
        set(num) {
            var wrapped = num
            while (wrapped < 0) wrapped += 40
            while (wrapped >= 40) wrapped -= 40
            field = wrapped
        }

    val enabled: Boolean = true

    override fun canUpdate(): Boolean = false

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB = AxisAlignedBB.getBoundingBox(
        xCoord - 0.655, yCoord.toDouble(), zCoord - 0.655,
        xCoord + 0.655, yCoord + 3.0, zCoord + 0.655,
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
