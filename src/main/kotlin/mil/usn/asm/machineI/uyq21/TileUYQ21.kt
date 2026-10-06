package mil.usn.asm.machineI.uyq21

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.TickEventManager
import mil.usn.asm.block.seat.EntitySeat
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_WCS
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.MSetSeat
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.tileentity.sendToLoadingPlayers
import mil.usn.asm.toolStruct.IPower
import mil.usn.asm.toolStruct.ISeat
import mil.usn.asm.toolStruct.RadarViewer
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.NetworkManager
import net.minecraft.network.Packet
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import net.minecraft.util.AxisAlignedBB

/** Original Control Tile; the installed server Tile is the sole owner of its transient Seat. */
class TileUYQ21 : CustomTileEntity(), CableDevice, IPower, RadarViewer, ISeat {
    override var power: Boolean = false
    val viewRadarScale = 6000
    private var currentMode: UYQ21Mode? = null
    private var deferredModeReconnect = false
    var mode: UYQ21Mode?
        get() = currentMode
        set(value) {
            applyMode(value)
            TickEventManager.setUpdateAuto(worldObj?.isRemote ?: false)
            val world = worldObj
            if (world != null && !world.isRemote) world.markBlockForUpdate(xCoord, yCoord, zCoord)
        }

    val adsPort = MasterPort(this, listOf(TileUYK43_ADS::class.java), SignalKind.Gray) {
        it.uyq21Ports.availablePort()
    }
    val wcsPort = MasterPort(this, listOf(TileUYK43_WCS::class.java), SignalKind.Gray) {
        it.uyq21Ports.availablePort()
    }
    override val portContainer = PortsContainer(this, adsPort, wcsPort)
    override val info: CableConnectableInfo get() = BlockUYQ21.getConnectableInfo(pos)

    override var seat: EntitySeat? = null
        private set
    internal var seatSync: (TileUYQ21, EntitySeat) -> Unit = { tile, entity ->
        tile.sendToLoadingPlayers(MSetSeat(tile, entity.entityId))
    }

    val tileCD: TileUYK43_CD?
        get() = when (mode) {
            null -> adsCD() ?: wcsCD()
            UYQ21Mode.Missile -> adsCD()
            UYQ21Mode.Gun -> wcsCD()
        }

    val radarEnabled: Boolean get() = tileCD?.getThisRadarEnabled() == true

    override fun getViewCenterX(): Double = 0.0
    override fun getViewCenterZ(): Double = 0.0

    private fun adsCD(): TileUYK43_CD? = adsPort.connection?.slaveTile?.cdPort?.masterTile
    private fun wcsCD(): TileUYK43_CD? = wcsPort.connection?.slaveTile?.cdPort?.connection?.slaveTile

    private fun applyMode(value: UYQ21Mode?) {
        currentMode = value
        adsPort.accept = value != UYQ21Mode.Gun
        wcsPort.accept = value != UYQ21Mode.Missile
    }

    fun setModeWithConnecting(): Boolean = when {
        adsPort.hasConnection && !wcsPort.hasConnection -> { mode = UYQ21Mode.Missile; true }
        wcsPort.hasConnection && !adsPort.hasConnection -> { mode = UYQ21Mode.Gun; true }
        else -> false
    }

    override fun doSomethingPhase() {
        when (mode) {
            UYQ21Mode.Missile -> if (!adsPort.hasConnection) loseSelectedMode()
            UYQ21Mode.Gun -> if (!wcsPort.hasConnection) loseSelectedMode()
            null -> Unit
        }
    }

    private fun loseSelectedMode() {
        mode = null
        // The tick manager clears dirty after this business phase. Reissue it once next Tile tick.
        if (worldObj?.isRemote == false) deferredModeReconnect = true
    }

    override fun onUpdate() {
        val world = worldObj ?: return
        if (!world.isRemote) {
            if (deferredModeReconnect) {
                deferredModeReconnect = false
                if (!isInvalid && world.blockExists(xCoord, yCoord, zCoord) &&
                    world.getTileEntity(xCoord, yCoord, zCoord) === this) {
                    TickEventManager.setUpdateAuto(false)
                }
            }
            ensureInstalledSeat()
        }
        if (world.isRemote && !requestedPower) {
            PacketHandlerASM.sendPacketServer(RPowerMessage(this))
            requestedPower = true
        }
    }

    private var requestedPower = false

    /** Position and spawn before exposing the Seat to interaction or Packet68. */
    fun ensureInstalledSeat(): EntitySeat? {
        val world = worldObj ?: return null
        if (world.isRemote || isInvalid || !world.blockExists(xCoord, yCoord, zCoord) ||
            world.getTileEntity(xCoord, yCoord, zCoord) !== this ||
            world.getBlock(xCoord, yCoord, zCoord) !== BlockUYQ21) return null
        val existing = seat
        if (existing != null && !existing.isDead && existing.owner === this && existing.worldObj === world) return existing
        retireSeat()
        val created = EntitySeat(world, this)
        val (px, py, pz) = seatPosition(xCoord, yCoord, zCoord, world.getBlockMetadata(xCoord, yCoord, zCoord))
        created.setPosition(px, py, pz)
        if (!world.spawnEntityInWorld(created)) return null
        seat = created
        seatSync(this, created)
        return created
    }

    fun ownsSeat(candidate: EntitySeat): Boolean = seat === candidate && candidate.owner === this &&
        !candidate.isDead && candidate.worldObj === worldObj && !isInvalid &&
        worldObj?.getTileEntity(xCoord, yCoord, zCoord) === this

    fun retireSeat() {
        deferredModeReconnect = false
        val old = seat
        seat = null
        if (old != null && !old.isDead) {
            old.riddenByEntity?.mountEntity(null)
            old.releaseOwner(this)
            old.setDead()
        } else if (old != null) {
            old.releaseOwner(this)
        }
    }

    override fun setSeat(id: Int, seat: EntitySeat) {
        if (id != -1 || seat.worldObj !== worldObj || seat.isDead ||
            !seat.associateWith(this)) return
        if (this.seat !== seat) retireSeat()
        this.seat = seat
    }

    fun seatAtExpectedPosition(candidate: EntitySeat): Boolean {
        val metadata = worldObj?.getBlockMetadata(xCoord, yCoord, zCoord) ?: blockMetadata
        val (x, y, z) = seatPosition(xCoord, yCoord, zCoord, metadata)
        fun matches(actual: Double, expected: Double): Boolean {
            if (kotlin.math.abs(actual - expected) < 0.001) return true
            if (!candidate.worldObj.isRemote) return false
            val quantized = kotlin.math.floor(expected * 32.0) / 32.0
            return kotlin.math.abs(actual - quantized) < 0.001
        }
        return matches(candidate.posX, x) && matches(candidate.posY, y) && matches(candidate.posZ, z)
    }

    override fun invalidate() {
        retireSeat()
        portContainer.disconnectAll()
        super.invalidate()
        TickEventManager.setUpdateAuto(worldObj?.isRemote ?: false)
    }

    override fun onChunkUnload() {
        retireSeat()
        portContainer.disconnectAll()
        if (isInited) TickEventManager.unRegisterCableTickUpdate(this)
        TickEventManager.setUpdateAuto(worldObj?.isRemote ?: false)
        super.onChunkUnload()
    }

    @SideOnly(Side.CLIENT)
    override fun getRenderBoundingBox(): AxisAlignedBB = AxisAlignedBB.getBoundingBox(
        xCoord - 1.0, yCoord - 0.5, zCoord - 1.0,
        xCoord + 2.0, yCoord + 1.05, zCoord + 2.0,
    )

    override fun readFromNBT(compound: NBTTagCompound) {
        super.readFromNBT(compound)
        power = compound.getBoolean("power")
        applyMode(runCatching { UYQ21Mode.fromId(compound.getInteger("mode")) }.getOrNull())
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        compound.setBoolean("power", power)
        compound.setInteger("mode", mode?.id ?: 0)
    }

    override fun getDescriptionPacket(): Packet {
        val tag = NBTTagCompound()
        tag.setInteger("mode", mode?.id ?: 0)
        return S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag)
    }

    override fun onDataPacket(network: NetworkManager?, packet: S35PacketUpdateTileEntity?) {
        val id = packet?.func_148857_g()?.getInteger("mode") ?: return
        mode = runCatching { UYQ21Mode.fromId(id) }.getOrNull()
    }

    companion object {
        fun seatPosition(x: Int, y: Int, z: Int, metadata: Int): Triple<Double, Double, Double> =
            when (metadata and 3) {
                0 -> Triple(x + 0.5, y - 0.25, z + 1.3)
                1 -> Triple(x - 0.3, y - 0.25, z + 0.5)
                2 -> Triple(x + 0.5, y - 0.25, z - 0.3)
                else -> Triple(x + 1.3, y - 0.25, z + 0.5)
            }
    }
}
