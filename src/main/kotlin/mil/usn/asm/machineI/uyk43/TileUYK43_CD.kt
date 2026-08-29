package mil.usn.asm.machineI.uyk43

import mil.usn.asm.machineI.uyk44.TileUYK44SatelliteTR
import mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar

import mil.usn.asm.cable.*
import mil.usn.asm.datalink.ILink11Member
import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.enums.ActsMode
import mil.usn.asm.enums.predictedSpeed
import mil.usn.asm.radarEntity.server.IEntityRadarAccess
import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.toolStruct.IFriendIdentification
import mil.usn.asm.toolStruct.launchingitem.MissileLaunchingItem
import mil.usn.asm.toolStruct.launchingitem.MissileQueItem
import mil.usn.asm.toolStruct.launchingitem.MissileUpdateItem
import mil.usn.asm.weapon.MissileId
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraftforge.common.ForgeChunkManager
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap
import kotlin.collections.LinkedHashSet

@Suppress("UNUSED_VARIABLE", "UNUSED_PARAMETER", "UNUSED_VALUE")
class TileUYK43_CD : TileUYK43(UYK43Type.CD), IEntityRadarAccess, IFriendIdentification, ICableUpdateTile, ILink11Member {

    // --- Core state ---
    val listTargetEntity: MutableMap<Int, ServerRadarEntityData> = HashMap(120)
    var link11ChannelNum: Int = 0
    var link11mode: Link11Mode = Link11Mode.Single
    var actsMode: ActsMode = ActsMode.Normal

    // --- Network & Requests ---
    val upRequestList = ArrayList<MissileUpdateItem>()
    val downRequestList = ArrayList<MissileUpdateItem>()
    val addedList = ArrayList<MissileUpdateItem>()
    val missileLaunchMQI = ArrayList<MissileQueItem>()
    val missileRemoveMQI = ArrayList<MissileQueItem>()
    val listWaitLaunch = ArrayList<MissileId>()
    val listMissiles = HashMap<UUID, MissileUpdateItem>()

    // --- LLI (LaunchingItem) sync ---
    val addLLI = ArrayList<MissileLaunchingItem>()
    val upLLI = ArrayList<MissileLaunchingItem>()
    val delLLI = ArrayList<MissileLaunchingItem>()
    val shareRequestedEPMP = ArrayList<EntityPlayerMP>()

    // --- Identifiers ---
    var _nextMissileId: Int = 1
    var _nextGunLIId: Int = 1
    var autoAddTimer: Int = 0
    val tryAdded = LinkedHashSet<Int>()

    var operatingMode: OperatingMode = OperatingMode.HalfAuto
        set(value) {
            if (value == OperatingMode.BMD && !bmdPort.hasConnection && worldObj?.isRemote == false) {
                throw IllegalStateException("client wants to change mode to BMD but not allowed because BMD is not connected")
            }
            field = value
        }

    // --- Sub-Controllers ---
    val liContainer = LIContainer<MissileLaunchingItem, MissileId>({ MissileId(0) }, "MissileLaunchingItem")
    val gunLI = GunLIController(this)

    // --- Ports ---
    val bmdPort = MasterPort<TileUYK43_CD, TileUYK43_BMD>(this, listOf(TileUYK43_BMD::class.java), SignalKind.Gray) { it.cdPort }
    val wcsPort = SlavePort<TileUYK43_CD, TileUYK43_WCS>(this)
    val adsPort = MasterPort<TileUYK43_CD, TileUYK43_ADS>(this, listOf(TileUYK43_ADS::class.java), SignalKind.Gray) { it.cdPort }
    val spyPort = MasterPort<TileUYK43_CD, TileUYK43_SPY1D>(this, listOf(TileUYK43_SPY1D::class.java), SignalKind.Gray) { it.cdPort }
    val linkPort = MasterPort<TileUYK43_CD, TileUYK43_LINK>(this, listOf(TileUYK43_LINK::class.java), SignalKind.Gray) { it.cdPort }
    val actsPort = MasterPort<TileUYK43_CD, TileUYK43_ACTS>(this, listOf(TileUYK43_ACTS::class.java), SignalKind.Gray) { it.cdPort }
    val satellitePort = SlavePort<TileUYK43_CD, TileUYK44SatelliteTR>(this)
    val surfaceRadarPorts = InfinitySlavePorts<TileUYK43_CD, TileUYK44SurfaceRadar>(this)

    val portContainer = PortsContainer(this, bmdPort, wcsPort, adsPort, spyPort, linkPort, actsPort, satellitePort, surfaceRadarPorts)
    override val info = CableConnectableInfo(setOf(SignalKind.Gray, SignalKind.White))

    var erAccess: ServerEntityRadarAccess = ServerEntityRadarAccess()
    var radarEnabledBuff = false
    var updateLI = false
    var _radarEnabledCli = false

    init {
        bmdPort.onChangeConnection.add { isAdd ->
            if (!isAdd && operatingMode == OperatingMode.BMD) {
                if (worldObj?.isRemote == false) {
                    operatingMode = OperatingMode.Manual
                }
            }
        }
        
        liContainer.onAdd.subscribe {
            addLLI.add(it)
        }
        liContainer.onRemove.subscribe {
            delLLI.add(it)
        }
        liContainer.onReplace.subscribe {
            upLLI.add(it)
        }
    }

    fun getThisRadarEnabled(): Boolean {
        if (surfaceRadarPorts.connected().isNotEmpty()) return true
        if (spyPort.hasConnection) return true
        return false
    }

    override fun doResetPhase() {}
    override fun doConnectPhase() {}
    override fun doSomethingPhase() {}

    override fun onUpdate() {
        super.onUpdate()
        
        if (!worldObj.isRemote && radarEnabledBuff != getThisRadarEnabled()) {
            radarEnabledBuff = getThisRadarEnabled()
            mil.usn.asm.network.PacketHandlerASM.sendPacketPlayersLoadingTheBlock(
                mil.usn.asm.network.tileSync.RadarEnabledMessage(this, radarEnabledBuff),
                worldObj,
                xCoord,
                zCoord
            )
        }

        // Cable connectivity check is handled by TickEventManager for CableDevice natively.

        // Radar + Link11 fusion
        if (!worldObj.isRemote && getThisRadarEnabled() && link11mode != mil.usn.asm.datalink.Link11Mode.Join) {
            val radarInfos = mutableListOf<mil.usn.asm.datalink.RadarSystemInfo>()
            radarInfos.add(mil.usn.asm.datalink.RadarSystemInfo())
            
            if (link11mode == mil.usn.asm.datalink.Link11Mode.Open) {
                mil.usn.asm.datalink.Link11.getChannel(link11ChannelNum)?.participated?.forEach { member ->
                    if (member !== this) {
                        radarInfos.add(member.getRadarSysteminfo())
                    }
                }
            }
            mil.usn.asm.radar.EntityRadar.updateRadar(erAccess, radarInfos.toTypedArray(), worldObj.totalWorldTime, worldObj)
        }

        // Auto target assignment throttling (distributing load over 100 ticks)
        if (operatingMode.isAuto()) {
            autoAddTimer++
            if (autoAddTimer >= 100) {
                autoAddTimer = 0
            }
            if (true) {
                    // Placeholder for actual WCS assignment logic if it doesn't already happen elsewhere
                    // Will iterate listTargetEntity and update threat priorities
                }
        }

        if (worldObj.isRemote) return

        // Update UI data tags (ally colors etc.)
        if (erAccess.dataUpdate) {
            for (li in liContainer.listLaunchingItem) {
                // Not implemented on server side yet, usually done via TileLSD packets directly
            }
            erAccess.dataUpdate = false
        }

        // Update Guns
        gunLI.update(shareRequestedEPMP)

        // LaunchingItem Client sync
        if (updateLI) {
            if (addLLI.isNotEmpty() || upLLI.isNotEmpty() || delLLI.isNotEmpty()) {
                // val msg = LaunchingItemUpdateToCliMessage(
// this, ...
                // // ... send ...
                addLLI.clear()
                upLLI.clear()
                delLLI.clear()
            }
            addLLI.clear()
            upLLI.clear()
            delLLI.clear()
            updateLI = false
        }
        
        // Mid-course guidance update for airborne missiles
        val unregisterListMissiles = java.util.LinkedList<java.util.UUID>()
        for ((uuid, mui) in listMissiles) {
            val missile = mui.missile ?: continue
            
            // Interval check
            mui.upDateCount++
            if (!mui.needUpdate && mui.upDateCount < mui.interval) continue
            
            // missile target point update
                updateMissileTargetPoint(mui, unregisterListMissiles)
            mui.needUpdate = false
            mui.upDateCount = 0
        }
    }
    override fun isFriend(entity: net.minecraft.entity.Entity): Boolean {
        if (worldObj.isRemote) return false
        return listMissiles.containsKey(entity.uniqueID)
    }

    override fun setLink11SettingForcibly(mode: mil.usn.asm.datalink.Link11Mode, channel: Int) {
        link11mode = mode
        link11ChannelNum = channel
        markDirty()
        // sync to client
        // val msg = LSDOperationMessage(...)
        // // ... send ...
    }

    override fun getRadarSysteminfo(): mil.usn.asm.datalink.RadarSystemInfo {
        val r = mil.usn.asm.datalink.RadarSystemInfo()
        r.tileCD = this
        r.radarType = mil.usn.asm.enums.RadarType.OPS20
        r.iff = this
        
        val antennas = mutableListOf<mil.usn.asm.radar.IRadarAntenna>()
        surfaceRadarPorts.connected().forEach { 
            val slave = it.masterTile
            if (slave != null) antennas.add(slave as mil.usn.asm.radar.IRadarAntenna)
        }
        
        val spy = spyPort.connection?.slaveTile
        if (spy != null) antennas.add(spy as mil.usn.asm.radar.IRadarAntenna)
        
        r.radarAntennas = antennas
        r.searchLength = 48
        return r
    }

            private fun updateMissileTargetPoint(mui: mil.usn.asm.toolStruct.launchingitem.MissileUpdateItem, unregisterListMissiles: java.util.LinkedList<java.util.UUID>) {
        val missile = mui.missile
        if (missile != null && !(missile as net.minecraft.entity.Entity).isDead) {
            // Placeholder: target is updated locally in original mod or via another packet
        } else {
            unregisterListMissiles.add(java.util.UUID.randomUUID()) // Stub
        }
    }
}
