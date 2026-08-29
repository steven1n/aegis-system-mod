package mil.usn.asm.radar

import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.enums.PowerCategory
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.matrix.Mat3x3D
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.toolStruct.power.IPower
import mil.usn.asm.vector.Vec3D
import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.AxisAlignedBB

abstract class TileSPY1D : CustomTileEntity(), CableDevice, IPower {
    override val info = mil.usn.asm.cable.CableConnectableInfo(setOf(SignalKind.Gray))

    val enabled: Boolean = true
    private var posVec3D: Vec3D? = null

    override var power: Boolean = false
        set(value) { field = value }

    override val portContainer: PortsContainer<TileSPY1D> = PortsContainer(this)

    val uykPort: MasterPort<TileSPY1D, TileUYK43_SPY1D> by lazy {
        val p = MasterPort(
            this,
            listOf(TileUYK43_SPY1D::class.java),
            SignalKind.Gray,
            { it.availableRadarPort() },
        )
        portContainer.registerMaster(p)
        p
    }

    override fun invalidate() {
        TickEventManager.unRegisterCableTickUpdate(this)
        TickEventManager.setUpdateAuto(this.worldObj?.isRemote ?: false)
        super.invalidate()
    }

    override fun validate() {
        TickEventManager.registerCableTickUpdate(this)
        TickEventManager.setUpdate()
        if (this.worldObj?.isRemote == true) {
            // PacketHandlerASM.sendPacketServer(RPowerMessage(this))
        }
        super.validate()
    }

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB {
        return AxisAlignedBB.getBoundingBox(
            xCoord - 3.0, yCoord - 2.0, zCoord - 3.0,
            xCoord + 4.0, yCoord + 6.0, zCoord + 4.0
        )
    }

    override fun readFromNBT(compound: NBTTagCompound) {
        super.readFromNBT(compound)
        this.power = compound.getBoolean("power")
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        compound.setBoolean("power", this.power)
    }

    fun getPos(): Vec3D {
        if (posVec3D == null) {
            val vec = getPosDiff(this.getBlockMetadata())
            posVec3D = Vec3D(vec.x + xCoord + 0.5, vec.y + yCoord + 1.5, vec.z + zCoord + 0.5)
        }
        return posVec3D!!
    }

    override val powerCategory: PowerCategory
        get() = PowerCategory.Radar

    companion object {
        fun getPosDiff(meta: Int): Vec3D {
            // Assuming Tool.getAngFromMeta_Math exists, otherwise stub it for now
            // Tool is in mil.usn.asm.toolStruct.Tool
            // Math.toRadians(-Tool.INSTANCE.getAngFromMeta_Math(meta) + 90.0 + 45.0)
            // We can calculate using meta (0..3 usually for directions)
            val ang = meta * -90.0
            val rad = Math.toRadians(ang + 90.0 + 45.0)
            return Mat3x3D.rotateMatrix(rad, 0.0, 1.0, 0.0) * Vec3D(0.0, 0.5, 2.5)
        }
    }
}
