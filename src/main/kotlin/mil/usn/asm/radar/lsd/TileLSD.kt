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
import mil.usn.asm.radarEntity.recording.RadarDataRecorder
import mil.usn.asm.radarEntity.recording.RecordingDataPlayer
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.AxisAlignedBB
import java.util.Date

@Suppress("UNUSED_VARIABLE")
class TileLSD : CustomTileEntity(), RadarViewer, IPower, ISeat, CableDevice, ICableUpdateTile {

    override val info = CableConnectableInfo(setOf(SignalKind.Gray))
    var viewRadarScale: Int = 6000
    var viewCenter: Vec2D = Vec2D.ORIGIN
    
    override var power: Boolean = false
    private var init: Boolean = true
    
    val controller = RecordedVideoSaveController()
    
    var mode: LSDMode = LSDMode.ShowRadarOnly
        private set
        
    private val seatsBacked: Array<EntitySeat?> = arrayOfNulls(1)
    val portContainer: PortsContainer<TileLSD> = PortsContainer(this)
    val adsPort: MasterPort<TileLSD, TileUYK43_ADS> = MasterPort<TileLSD, TileUYK43_ADS>(this, listOf(TileUYK43_ADS::class.java), SignalKind.Gray) { it.lsdPorts.last() }.also {
        portContainer.registerMaster(it)
    }

    val tileCD: TileUYK43_CD?
        get() = adsPort.connection?.slaveTile?.pos?.let { pos ->
            val ads = worldObj.getTileEntity(pos.x, pos.y, pos.z) as? TileUYK43_ADS
            ads?.cdPort?.masterTile?.pos?.let { cdPos ->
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
        val old = mode
        mode = LSDMode.ShowRadarOnly
        onChangeMode(old)
    }

    fun recordingRadar() {
        val old = mode
        mode = LSDMode.RecordingRadar(RadarDataRecorder(), Date())
        onChangeMode(old)
    }

    fun recordedRadar(name: String) {
        val data = controller.getRecorded(name) ?: return
        val old = mode
        // For server-side playback we'd need ClientEntityRadarAccess, but for now we'll stub player init
        // mode = LSDMode.RecordedRadar(RecordingDataPlayer(erAccess as ClientEntityRadarAccess, data), false)
        onChangeMode(old)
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
        val m = mode
        if (m is LSDMode.RecordedRadar) {
            m.player.speed = speed
        }
    }

    fun showRecordedDataNames(): List<String> {
        return controller.getAllRecordedDataNames()
    }

    private fun onChangeMode(before: LSDMode) {
        if (before is LSDMode.RecordingRadar) {
            val data = before.recorder.saveRecordingData()
            erAccess.removeRecorder(before.recorder)
            controller.saveRecorded(before.startAt, data)
        }
        
        val current = mode
        if (current is LSDMode.RecordingRadar) {
            erAccess.addRecorder(current.recorder)
        }
    }

    override fun getRenderBoundingBox(): AxisAlignedBB {
        val x = xCoord.toDouble()
        val y = yCoord.toDouble()
        val z = zCoord.toDouble()
        return AxisAlignedBB.getBoundingBox(x - 2, y, z - 2, x + 3, y + 2, z + 3) // Large console bounding box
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
    override fun doResetPhase() {}
    override fun doConnectPhase() {}
}
