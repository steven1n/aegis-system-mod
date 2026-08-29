package mil.usn.asm.machineI.uyk43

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
import mil.usn.asm.machineI.other.TileUYK44SatelliteTR
import mil.usn.asm.machineI.other.TileUYK44SurfaceRadar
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

    fun getThisRadarEnabled(): Boolean = false // TODO: actual logic for radar

    override fun doResetPhase() {}
    override fun doConnectPhase() {}
    override fun doSomethingPhase() {}

    override fun onUpdate() {
        super.onUpdate()
        
        if (!worldObj.isRemote && radarEnabledBuff != getThisRadarEnabled()) {
            radarEnabledBuff = getThisRadarEnabled()
            // TODO: PacketHandlerASM.sendToLoadingPlayers(RadarEnabledMessage(this, radarEnabledBuff))
        }

        // Cable connectivity check is handled by TickEventManager for CableDevice natively.

        // Radar + Link11 fusion
        if (!worldObj.isRemote && getThisRadarEnabled() && link11mode != mil.usn.asm.datalink.Link11Mode.Join) {
            val radarInfos = mutableListOf<mil.usn.asm.datalink.RadarSystemInfo>()
            radarInfos.add(mil.usn.asm.datalink.RadarSystemInfo())
            
            if (link11mode == mil.usn.asm.datalink.Link11Mode.Open) {
                // TODO: Link11 Channel merging
            }
            mil.usn.asm.radar.EntityRadar.updateRadar(erAccess, radarInfos.toTypedArray(), worldObj.totalWorldTime, worldObj)
        }

        // Auto target assignment throttling (distributing load over 100 ticks)
        if (operatingMode.isAuto()) {
            autoAddTimer++
            if (autoAddTimer >= 100) {
                autoAddTimer = 0
            }
            // TODO: Target auto assignment logic
        }

        if (worldObj.isRemote) return

        // Update UI data tags (ally colors etc.)
        if (erAccess.dataUpdate) {
            for (li in liContainer.listLaunchingItem) {
                // TODO: UI sync tab color updates
            }
            erAccess.dataUpdate = false
        }

        // Update Guns
        gunLI.update(shareRequestedEPMP)

        // LaunchingItem Client sync
        if (updateLI) {
            // TODO: Send LaunchingItemUpdateToCliMessage packets for addLLI, upLLI, delLLI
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
            
            // TODO: call updateMissileTargetPoint(mui, unregisterListMissiles)
            mui.needUpdate = false
            mui.upDateCount = 0
        }
    }
    override fun isFriend(entity: net.minecraft.entity.Entity): Boolean = false // TODO
    /**
     * Integrates the missile flight numerically to find the predicted time of collision.
     * Original decompiled logic: Two-stage search (coarse 50-tick steps, then 1-tick refinement)
     * using trapezoidal integration for distance driven by predictedSpeed.
     */
    fun calcTimeToCollision(mui: mil.usn.asm.toolStruct.launchingitem.MissileUpdateItem, longTarget: Double) {
        val missile = mui.missile ?: return
        var spd = missile.speed
        var spd2: Double
        val acceleration = missile.acceleration
        var distAcc = spd + acceleration
        var longLaunchSquared: Double
        val longTargetSquared = longTarget * longTarget

        val speedDiff = missile.speed - missile.missileType.predictedSpeed( missile.entityAge.toDouble(), missile.pos, mui.targetPos)
        
        val timeStep = 50
        var elapsedTime = 50
        while (elapsedTime <= 1000) {
            spd2 = missile.missileType.predictedSpeed( missile.entityAge.toDouble(), missile.pos, mui.targetPos) + speedDiff
            distAcc += (spd + spd2) * 25.0
            longLaunchSquared = distAcc * distAcc
            
            if (longTargetSquared < longLaunchSquared) {
                elapsedTime -= timeStep
                distAcc -= spd * timeStep
                var dTime = 0
                while (dTime < timeStep) {
                    longLaunchSquared = distAcc * distAcc
                    if (longTargetSquared < longLaunchSquared) {
                        mui.timeToCollision = elapsedTime + dTime
                        mui.yLessThanMinus400At = -1L
                        if (elapsedTime < 200 && mui.interval > 40 && missile.targettype == mil.usn.asm.enums.TargetType.Entity) {
                            mui.interval = 0
                        }
                        mui.speedAtCollision = spd
                        return
                    }
                    distAcc += spd
                    dTime++
                }
                elapsedTime += timeStep
                distAcc += spd * timeStep
            }
            spd = spd2
            elapsedTime += timeStep
        }
        
        mui.interval = 50
        mui.timeToCollision = 1000
        mui.speedAtCollision = spd
    }
}
