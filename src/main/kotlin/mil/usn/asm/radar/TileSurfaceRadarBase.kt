package mil.usn.asm.radar

import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.enums.PowerCategory
import mil.usn.asm.enums.RadarType
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.roateModelBase.RotateModelTile
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import net.minecraft.nbt.NBTTagCompound

abstract class TileSurfaceRadarBase : RotateModelTile(), CableDevice, IPowerControlledByUser, IRadarAntenna {
    override val info = mil.usn.asm.cable.CableConnectableInfo(setOf(SignalKind.White))


    override val portContainer: PortsContainer<TileSurfaceRadarBase> = PortsContainer(this)
    
    /** Fixed wire-format ports must exist before the first Packet 96 snapshot is decoded. */
    val uykPort: MasterPort<TileSurfaceRadarBase, TileUYK44SurfaceRadar> =
        MasterPort(
            this,
            listOf(TileUYK44SurfaceRadar::class.java),
            SignalKind.White,
            { it.surfaceRadarPort },
        ).also(portContainer::registerMaster)

    abstract val radarType: RadarType

    override fun doSomethingPhase() {
        var cd: TileUYK43_CD? = null
        val uykConnection = uykPort.connection
        if (uykConnection != null && this.worldObj != null) {
            val uyk = this.worldObj.getTileEntity(uykConnection.slaveTile.pos.x, uykConnection.slaveTile.pos.y, uykConnection.slaveTile.pos.z) as? TileUYK44SurfaceRadar
            if (uyk != null) {
                val cdConnection = uyk.cdPort.connection
                if (cdConnection != null) {
                    cd = this.worldObj.getTileEntity(cdConnection.slaveTile.pos.x, cdConnection.slaveTile.pos.y, cdConnection.slaveTile.pos.z) as? TileUYK43_CD
                }
            }
        }

        if (cd == null) {
            this.setRotateONOFFSer(false)
        }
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
            PacketHandlerASM.sendPacketServer(RPowerMessage(this))
        }
        super.validate()
    }

    override var power: Boolean
        get() = this.rotateONOFF
        set(value) {
            this.rotateONOFF = value
        }

    override val powerCategory: PowerCategory
        get() = PowerCategory.Radar

    override fun readFromNBT(compound: NBTTagCompound) {
        super.readFromNBT(compound)
        
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        
    }
}
