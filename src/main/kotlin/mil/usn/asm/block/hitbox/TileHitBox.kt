package mil.usn.asm.block.hitbox

import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableTile
import mil.usn.asm.cable.CableDeviceAlias
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.BlockCable
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.vector.Vec3I
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.NetworkManager
import net.minecraft.network.Packet
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.EnumFacing

class TileHitBox : CustomTileEntity(), ICableConnectableTile, CableDeviceAlias {
    var corePos: BigBlockPos? = null
        private set

    fun linkTo(pos: BigBlockPos) { corePos = pos; if (worldObj?.isRemote == false) { markDirty(); worldObj?.markBlockForUpdate(xCoord, yCoord, zCoord) } }

    fun linkedCore(): Pair<BigBlockContainer, BigBlockPos>? {
        val core = corePos ?: return null
        val world = worldObj ?: return null
        val block = world.getBlock(core.x, core.y, core.z) as? BigBlockContainer ?: return null
        if (world.getTileEntity(xCoord, yCoord, zCoord) !== this || BigBlockPos(xCoord, yCoord, zCoord) !in block.geometry.proxyCellsAt(core, world.getBlockMetadata(core.x, core.y, core.z))) return null
        return block to core
    }

    private fun coreTile(): TileEntity? = linkedCore()?.second?.let { worldObj?.getTileEntity(it.x, it.y, it.z) }
    override fun resolveCableDevice(): CableDevice? = coreTile() as? CableDevice

    override val info: CableConnectableInfo
        get() = (coreTile() as? ICableConnectableTile)?.info ?: CableConnectableInfo(emptySet())

    /** This is intentionally only an access surface: it never implements CableDevice. */
    override val pos: Vec3I
        get() = (coreTile() as? ICableConnectableTile)?.pos ?: super.pos

    /** Validated aliases expose only their core's local Cable endpoint shape. */
    override fun getCableExtendedLong(side: EnumFacing): Double =
        (coreTile() as? ICableConnectableTile)?.getCableExtendedLong(side) ?: 0.0

    override fun readFromNBT(tag: NBTTagCompound) {
        super.readFromNBT(tag)
        corePos = if (tag.hasKey("cx") && tag.hasKey("cy") && tag.hasKey("cz")) BigBlockPos(tag.getInteger("cx"), tag.getInteger("cy"), tag.getInteger("cz")) else null
    }

    override fun writeToNBT(tag: NBTTagCompound) {
        super.writeToNBT(tag)
        corePos?.let { tag.setInteger("cx", it.x); tag.setInteger("cy", it.y); tag.setInteger("cz", it.z) }
    }

    override fun getDescriptionPacket(): Packet {
        val tag = NBTTagCompound(); writeToNBT(tag)
        return S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, tag)
    }

    override fun onDataPacket(network: NetworkManager?, packet: S35PacketUpdateTileEntity) {
        readFromNBT(packet.func_148857_g())
        val world = worldObj ?: return
        if (!world.isRemote) return
        world.markBlockForUpdate(xCoord, yCoord, zCoord)
        EnumFacing.values().forEach { facing ->
            val x = xCoord + facing.frontOffsetX
            val y = yCoord + facing.frontOffsetY
            val z = zCoord + facing.frontOffsetZ
            if (world.getBlock(x, y, z) === BlockCable) world.markBlockForUpdate(x, y, z)
        }
    }
}
