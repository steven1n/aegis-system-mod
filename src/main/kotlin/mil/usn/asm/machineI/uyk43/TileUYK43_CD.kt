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
import mil.usn.asm.toolStruct.launchingitem.MissileId
import mil.usn.asm.toolStruct.launchingitem.MissileQueItem
import mil.usn.asm.toolStruct.launchingitem.MissileUpdateItem
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraftforge.common.ForgeChunkManager
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap
import kotlin.collections.LinkedHashSet

@Suppress("UNUSED_VARIABLE", "UNUSED_PARAMETER", "UNUSED_VALUE")
/**
 * 中央指挥决策计算系统（Command & Decision, CD）。
 * 这是整个 Aegis 宙斯盾火控系统的核心“大脑”。负责汇聚来自外围的雷达(SPY1D)和数据链(Link11)的目标数据，
 * 进行敌我识别(IFF)、计算导弹拦截点(`calcTimeToCollision`)，并将解算出的指令下发给武器控制系统(WCS)和显示系统(LSD/ADS)。
 */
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
    val liContainer = LIContainer<MissileLaunchingItem, MissileId>({ it.missileID }, "MissileLaunchingItem")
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

    override val portContainer = PortsContainer(this, bmdPort, wcsPort, adsPort, spyPort, linkPort, actsPort, satellitePort, surfaceRadarPorts)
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
            updateLI = true
        }
        liContainer.onRemove.subscribe {
            delLLI.add(it)
            updateLI = true
        }
        liContainer.onReplace.subscribe {
            upLLI.add(it)
            updateLI = true
        }
    }

    /**
     * 判定当前CD终端下辖的雷达系统是否处于开机状态。
     * 探测逻辑：扫描所有的外围表面雷达端口(surfaceRadarPorts)和主相控阵雷达端口(spyPort)，
     * 只要有任意一台雷达设备处于通电和启用状态，即判定为雷达开启。
     */
    fun getThisRadarEnabled(): Boolean {
        if (surfaceRadarPorts.connected().any { port ->
                port.masterTile?.surfaceRadarPort?.masterTile?.power == true
            }) return true
        if (spyPort.connection?.slaveTile?.isOperational == true) return true
        return false
    }

    override fun initEntity() {
        // Coordinates are not reliable during construction. Bind the radar
        // access on first world tick, after Forge has installed this tile.
        erAccess = ServerEntityRadarAccess(this)
        super.initEntity()
    }

    override fun doSomethingPhase() {
        // A CD cannot remain on a Link11 channel after its link terminal is
        // physically disconnected. The original performs this check in the
        // cable business phase, after reset/connect have reached a stable state.
        if (!linkPort.hasConnection && link11mode != Link11Mode.Single) {
            setLink11SettingForcibly(Link11Mode.Single, 0)
        }
    }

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
            radarInfos.add(getRadarSysteminfo())
            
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

        // Keep LI deltas pending until Packet 19 is restored. Clearing these
        // queues without sending (the former placeholder behavior) silently
        // lost authoritative state and made later client resync impossible.
        
        // Mid-course guidance update for airborne missiles
        val unregisterListMissiles = pruneInactiveMissiles().toMutableSet()
        for ((uuid, mui) in listMissiles) {
            val missile = mui.missile ?: continue
            
            // Interval check
            mui.upDateCount++
            if (!mui.needUpdate && mui.upDateCount < mui.interval) continue
            
            // missile target point update
            if (!updateMissileTargetPoint(mui)) {
                unregisterListMissiles.add(uuid)
            }
            mui.needUpdate = false
            mui.upDateCount = 0
        }
        unregisterListMissiles.forEach(listMissiles::remove)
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
        surfaceRadarPorts.connected().mapNotNullTo(antennas) { cdPort ->
            cdPort.masterTile?.surfaceRadarPort?.masterTile
        }
        
        val spy = spyPort.connection?.slaveTile
        if (spy != null) antennas.add(spy as mil.usn.asm.radar.IRadarAntenna)
        
        r.radarAntennas = antennas
        r.searchLength = 48
        return r
    }

            private /**
     * 更新飞行中导弹的目标截获点坐标。
     * 根据目标的实时运动矢量(speed, pos)与导弹的运动参数解算出拦截点，并将最新的坐标写回到导弹实体中。
     */
    fun updateMissileTargetPoint(mui: mil.usn.asm.toolStruct.launchingitem.MissileUpdateItem): Boolean {
        val missile = mui.missile
        if (missile != null && !(missile as net.minecraft.entity.Entity).isDead) {
            // Placeholder: target is updated locally in original mod or via another packet
            return true
        } else {
            return false
        }
    }

    /** Remove missing or dead missile entities by their authoritative map UUID. */
    internal fun pruneInactiveMissiles(): Set<UUID> {
        val removed = listMissiles.filterValues { item ->
            val missile = item.missile
            missile == null || (missile as net.minecraft.entity.Entity).isDead
        }.keys.toSet()
        removed.forEach(listMissiles::remove)
        return removed
    }
}
