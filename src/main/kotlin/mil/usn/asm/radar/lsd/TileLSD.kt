package mil.usn.asm.radar.lsd

import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.ICableUpdateTile
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.block.seat.EntitySeat
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.toolStruct.IPower
import mil.usn.asm.toolStruct.ISeat
import mil.usn.asm.toolStruct.RadarViewer
import mil.usn.asm.vector.Vec2D
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.EnumFacing

class TileLSD : CustomTileEntity(), RadarViewer, IPower, ISeat, CableDevice {

    override val info = CableConnectableInfo(setOf(SignalKind.Gray))
    var viewRadarScale: Int = 6000
    var viewCenter: Vec2D = Vec2D.ORIGIN
    
    override var power: Boolean = false
    private var init: Boolean = true
    
    var mode: LSDMode = LSDMode.ShowRadarOnly
        private set
        
    private val seatsBacked: Array<EntitySeat?> = arrayOfNulls(1)
    val portContainer: PortsContainer<TileLSD> = PortsContainer(this)
    val adsPort: MasterPort<TileLSD, TileUYK43_ADS> by lazy {
        val p = MasterPort<TileLSD, TileUYK43_ADS>(this.pos, listOf(TileUYK43_ADS::class.java), SignalKind.Gray)
        portContainer.registerMaster(p)
        p
    }

    val tileCD: TileUYK43_CD?
        get() = adsPort.connection?.slavePos?.let { pos ->
            val ads = worldObj.getTileEntity(pos.x, pos.y, pos.z) as? TileUYK43_ADS
            ads?.cdPort?.masterPos?.let { cdPos ->
                worldObj.getTileEntity(cdPos.x, cdPos.y, cdPos.z) as? TileUYK43_CD
            }
        }

    val erAccess: ServerEntityRadarAccess
        get() {
            if (!this.worldObj.isRemote) {
                return tileCD?.erAccess ?: ServerEntityRadarAccess()
            }
            return ServerEntityRadarAccess() // Need to map to client properly later
        }

    override fun initEntity() {}

    fun showRadarOnly() {
        onChangeMode(mode)
        mode = LSDMode.ShowRadarOnly
    }

    fun recordingRadar() {
        onChangeMode(mode)
        // mode = LSDMode.RecordingRadar(...)
    }

    fun recordedRadar(name: String) {
        onChangeMode(mode)
        // mode = LSDMode.RecordedRadar(...)
    }

    fun pause() {
        val m = mode
        if (m is LSDMode.RecordedRadar) {
            m.paused = true
        }
    }

    fun restart() {
        val m = mode
        if (m is LSDMode.RecordedRadar) {
            m.paused = false
        }
    }

    fun playingSpeed(speed: Int) {
        // Implementation later
    }

    fun showRecordedDataNames() {
        // Implementation later
    }

    private fun onChangeMode(before: LSDMode) {
        // Handle transitions
        if (before is LSDMode.RecordingRadar) {
            val data = before.recorder.saveRecordingData()
            erAccess.removeRecorder(before.recorder)
            // TODO: controller.saveRecorded(before.startAt, data)
        }
    }

    override fun getRenderBoundingBox(): AxisAlignedBB {
        return AxisAlignedBB.getBoundingBox(
            xCoord.toDouble(), yCoord.toDouble(), zCoord.toDouble(),
            xCoord + 1.0, yCoord + 1.0, zCoord + 1.0
        )
    }

    override fun setSeat(id: Int, seat: EntitySeat) {
        if (id in seatsBacked.indices) {
            seatsBacked[id] = seat
        }
    }

    override fun readFromNBT(nbt: NBTTagCompound) {
        super.readFromNBT(nbt)
        this.power = nbt.getBoolean("power")
    }

    override fun writeToNBT(nbt: NBTTagCompound) {
        super.writeToNBT(nbt)
        nbt.setBoolean("power", this.power)
    }

    override fun getViewCenterX(): Double = viewCenter.x
    override fun getViewCenterZ(): Double = viewCenter.y

    override fun doSomethingPhase() {}

    }
