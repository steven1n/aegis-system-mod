package mil.usn.asm.machineI.uyk43

import mil.usn.asm.machineI.uyk44.TileUYK44SatelliteTR
import mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar
import mil.usn.asm.machineO.nora1.TileNORA

import mil.usn.asm.cable.*
import mil.usn.asm.datalink.ILink11Member
import mil.usn.asm.datalink.Link11
import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.datalink.installed
import mil.usn.asm.enums.ActsMode
import mil.usn.asm.enums.MissileLaunchSyncAuto
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.li.LaunchingItemDataNewMessage
import mil.usn.asm.network.li.LaunchingItemUpdateToCliMessage
import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.radarEntity.server.IEntityRadarAccess
import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.radarEntity.server.SingleServerRadarEntityData
import mil.usn.asm.toolStruct.IFriendIdentification
import mil.usn.asm.toolStruct.launchingitem.MissileLaunchingItem
import mil.usn.asm.toolStruct.launchingitem.MissileId
import mil.usn.asm.toolStruct.launchingitem.MissileQueItem
import mil.usn.asm.toolStruct.launchingitem.MissileTargetEntity
import mil.usn.asm.toolStruct.launchingitem.MissileTargetEntityServer
import mil.usn.asm.toolStruct.launchingitem.MissileUpdateItem
import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.nbt.NBTTagCompound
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

    /** A client-only receipt fact. Null means that no Packet 76 has been applied to this Tile. */
    internal data class RadarObservation(val enabled: Boolean, val appliedClientTick: Long)
    private var radarObservation: RadarObservation? = null
    internal val lastRadarObservation: RadarObservation? get() = radarObservation

    internal fun recordRadarObservation(enabled: Boolean, appliedClientTick: Long) {
        if (worldObj?.isRemote == true && !isInvalid && mode == UYK43Type.CD && actsMode == ActsMode.Normal) {
            radarObservation = RadarObservation(enabled, appliedClientTick)
        }
    }

    private fun clearRadarObservation() {
        radarObservation = null
    }

    internal fun clearRadarObservationForUnavailableClock() {
        if (worldObj?.isRemote == true && !isInvalid && mode == UYK43Type.CD && actsMode == ActsMode.Normal) {
            clearRadarObservation()
        }
    }

    override fun invalidate() {
        clearRadarObservation()
        clearLink11Observation()
        if (worldObj?.isRemote == false) Link11.retire(this)
        releaseLink11Subscribers()
        super.invalidate()
    }

    override fun onChunkUnload() {
        clearRadarObservation()
        clearLink11Observation()
        if (worldObj?.isRemote == false) Link11.retire(this)
        releaseLink11Subscribers()
        super.onChunkUnload()
    }

    // --- Core state ---
    val listTargetEntity: MutableMap<Int, ServerRadarEntityData> = HashMap(120)
    var link11ChannelNum: Int = 0
    var link11mode: Link11Mode = Link11Mode.Single
    var actsMode: ActsMode = ActsMode.Normal
    internal var pendingLink11Restore: Pair<Link11Mode, Int>? = null
        private set
    /** Headless World fixtures lack a Chunk; normal gameplay delegates to TileEntity.markDirty. */
    internal var markLink11Dirty: () -> Unit = { markDirty() }
    /** Headless seam; normal runtime always uses the source-backed radar projection unchanged. */
    internal var link11RadarInfoTestAdapter: ((mil.usn.asm.datalink.RadarSystemInfo) -> mil.usn.asm.datalink.RadarSystemInfo)? = null
    internal data class Link11Observation(val mode: Link11Mode, val channel: Int, val appliedClientTick: Long)
    private var link11Observation: Link11Observation? = null
    internal val lastLink11Observation: Link11Observation? get() = link11Observation
    private val accessListeners = LinkedHashSet<(ServerEntityRadarAccess?, ServerEntityRadarAccess?) -> Unit>()

    internal fun recordLink11Observation(mode: Link11Mode, channel: Int, appliedClientTick: Long) {
        if (worldObj?.isRemote == true && !isInvalid && this.mode == UYK43Type.CD && actsMode == ActsMode.Normal) {
            link11Observation = Link11Observation(mode, channel, appliedClientTick)
        }
    }

    internal fun clearLink11Observation() { link11Observation = null }
    internal fun discardLink11Restore() { pendingLink11Restore = null }

    /** The Tile owns notifications; each container owns its exact subscribed access handle. */
    internal fun subscribeLink11Access(listener: (ServerEntityRadarAccess?, ServerEntityRadarAccess?) -> Unit) {
        accessListeners.add(listener)
    }

    internal fun unsubscribeLink11Access(listener: (ServerEntityRadarAccess?, ServerEntityRadarAccess?) -> Unit) {
        accessListeners.remove(listener)
    }

    private fun releaseLink11Subscribers() {
        accessListeners.toList().forEach { it(erAccess, null) }
        accessListeners.clear()
    }

    internal fun changeLink11Access(next: ServerEntityRadarAccess) {
        val previous = erAccess
        if (previous === next) return
        erAccess = next
        accessListeners.toList().forEach { it(previous, next) }
    }

    internal fun resetLink11Membership() {
        if (worldObj?.isRemote == false && !isInvalid) changeLink11Access(ServerEntityRadarAccess(this))
        setLink11SettingForcibly(Link11Mode.Single, 0)
    }

    internal fun isLink11Quiescent(): Boolean = !wcsPort.hasConnection && listMissiles.isEmpty() &&
        liContainer.listLaunchingItem.none { it.target is MissileTargetEntity } && erAccess.recorders.isEmpty()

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
    val normalTileNora: TileNORA?
        get() = satellitePort.masterTile?.norPort?.masterTile
    val normalNoraEnabled: Boolean
        get() = normalTileNora != null
    val surfaceRadarPorts = InfinitySlavePorts<TileUYK43_CD, TileUYK44SurfaceRadar>(this)

    override val portContainer = PortsContainer(this, bmdPort, wcsPort, adsPort, spyPort, linkPort, actsPort, satellitePort, surfaceRadarPorts)
    override val info = CableConnectableInfo(setOf(SignalKind.Gray, SignalKind.White))

    /** null means the live NORMAL graph is unavailable or exceeds the accepted bounds. */
    fun getNormalPowerTiles(): List<net.minecraft.tileentity.TileEntity>? = NormalPowerGraph.collect(this)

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
            enqueueLatest(addLLI, it)
            updateLI = true
        }
        liContainer.onRemove.subscribe {
            enqueueLatest(delLLI, it)
            updateLI = true
        }
        liContainer.onReplace.subscribe {
            enqueueLatest(upLLI, it)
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
        changeLink11Access(ServerEntityRadarAccess(this))
        super.initEntity()
    }

    override fun doSomethingPhase() {
        // A CD cannot remain on a Link11 channel after its link terminal is
        // physically disconnected. The original performs this check in the
        // cable business phase, after reset/connect have reached a stable state.
        if (!linkPort.hasConnection && worldObj?.isRemote != true &&
            (Link11.effective(this).first != Link11Mode.Single ||
                link11mode != Link11Mode.Single && pendingLink11Restore == null)) Link11.retire(this)
    }

    override fun onUpdate() {
        super.onUpdate()
        val world = worldObj ?: return
        if (!installed(world, this)) return
        if (!world.isRemote) Link11.reconcile(this)
        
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
        val effectiveLink = if (world.isRemote) Link11Mode.Single else Link11.effective(this).first
        val members = if (effectiveLink == Link11Mode.Open) Link11.participantsForProducer(this) else null
        val producerEnabled = if (effectiveLink == Link11Mode.Open)
            members?.any { it.getThisRadarEnabled() } == true
        else getThisRadarEnabled()
        if (!world.isRemote && effectiveLink != Link11Mode.Join &&
            (effectiveLink != Link11Mode.Open || members != null) && producerEnabled &&
            (effectiveLink != Link11Mode.Open || Link11.claimProducerTick(this, world.totalWorldTime))) {
            val radarInfos = mutableListOf<mil.usn.asm.datalink.RadarSystemInfo>()
            if (effectiveLink == Link11Mode.Open) members?.forEach { radarInfos.add(it.radarSystemInfoForUpdate()) }
            else radarInfos.add(radarSystemInfoForUpdate())
            mil.usn.asm.radar.EntityRadar.updateRadar(erAccess, radarInfos.toTypedArray(), worldObj.totalWorldTime, worldObj)
        }

        // Auto target assignment throttling (distributing load over 100 ticks)
        if (!worldObj.isRemote) updateAutomaticWcsTargets()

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

        syncLaunchingItemDeltas()
        
        // Mid-course guidance update for airborne missiles
        val unregisterListMissiles = pruneInactiveMissiles().toMutableSet()
        for ((uuid, mui) in listMissiles) {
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
        clearLink11Observation()
        link11mode = mode
        link11ChannelNum = channel
        markLink11Dirty()
        // sync to client
        // val msg = LSDOperationMessage(...)
        // // ... send ...
    }

    override fun readFromNBT(compound: NBTTagCompound) {
        clearRadarObservation()
        clearLink11Observation()
        super.readFromNBT(compound)
        link11mode = Link11Mode.values().getOrNull(compound.getInteger(NBT_NET_MODE))
            ?: Link11Mode.Single
        link11ChannelNum = if (link11mode == Link11Mode.Single) 0
            else compound.getInteger(NBT_NET_CHANNEL).coerceAtLeast(0)
        pendingLink11Restore = if (link11mode != Link11Mode.Single) link11mode to link11ChannelNum else null
        operatingMode = if (compound.hasKey(NBT_OPERATING_MODE)) {
            OperatingMode.values()
                .firstOrNull { it.memberID == compound.getInteger(NBT_OPERATING_MODE) }
                ?: OperatingMode.HalfAuto
        } else {
            OperatingMode.HalfAuto
        }
        actsMode = ActsMode.values().getOrNull(compound.getInteger(NBT_ACTS_MODE))
            ?: ActsMode.Normal
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        compound.setInteger(NBT_NET_MODE, link11mode.ordinal)
        compound.setInteger(NBT_NET_CHANNEL, link11ChannelNum)
        compound.setInteger(NBT_OPERATING_MODE, operatingMode.memberID)
        compound.setInteger(NBT_ACTS_MODE, actsMode.ordinal)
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

    private fun radarSystemInfoForUpdate(): mil.usn.asm.datalink.RadarSystemInfo {
        val source = getRadarSysteminfo()
        return link11RadarInfoTestAdapter?.invoke(source) ?: source
    }

    /**
     * 更新飞行中导弹的目标截获点坐标。
     * 根据目标的实时运动矢量(speed, pos)与导弹的运动参数解算出拦截点，并将最新的坐标写回到导弹实体中。
     */
    fun updateMissileTargetPoint(mui: MissileUpdateItem): Boolean {
        val missile = mui.missile ?: return false
        if (!missile.isOperational) return false

        val target = mui.trackedTarget
        val worldTime = worldObj?.totalWorldTime ?: 0L
        if (target != null &&
            target.status != RadarEntityStatus.Found &&
            target.notFoundAt >= 0L &&
            worldTime - target.notFoundAt > TARGET_LOST_GRACE_TICKS
        ) return false

        val targetPosition = target?.entityPos ?: mui.targetPos
        val targetVelocity = target?.let {
            runCatching { it.motion }.getOrNull()?.takeIf { motion -> motion.isFinite() }
        } ?: Vec3D(0.0, 0.0, 0.0)
        val solution = MissileGuidanceSolver.solve(missile, targetPosition, targetVelocity) ?: return false
        val aim = solution.aim

        if (aim.targetPosY <= -400.0) {
            val firstLowTick = mui.yLessThanMinus400At
            if (firstLowTick == null) {
                mui.yLessThanMinus400At = worldTime
            } else if (worldTime - firstLowTick >= TARGET_BELOW_WORLD_GRACE_TICKS) {
                return false
            }
            return true
        }
        if (aim.targetPosY <= 0.0) return true

        val aimPoint = Vec3D(aim.targetPosX, aim.targetPosY, aim.targetPosZ)
        if (!missile.acceptGuidanceTarget(aimPoint)) return false
        mui.targetPos = aimPoint
        mui.timeToCollision = solution.ticksToCollision
        mui.speedAtCollision = aim.speed
        mui.yLessThanMinus400At = null
        mui.tightenIntervalIfClose(solution.ticksToCollision)
        return true
    }

    /** Remove missing or dead missile entities by their authoritative map UUID. */
    internal fun pruneInactiveMissiles(): Set<UUID> {
        val removed = listMissiles.filterValues { item ->
            val missile = item.missile
            missile == null || !missile.isOperational
        }.keys.toSet()
        removed.forEach(listMissiles::remove)
        return removed
    }

    private fun Vec3D.isFinite(): Boolean = x.isFinite() && y.isFinite() && z.isFinite()

    private fun enqueueLatest(queue: MutableList<MissileLaunchingItem>, item: MissileLaunchingItem) {
        queue.removeAll { it.missileID == item.missileID }
        queue.add(item)
    }

    internal fun nextMissileId(): MissileId {
        while (liContainer.getLaunchingItemByItemId(MissileId(_nextMissileId), false) != null) {
            _nextMissileId = if (_nextMissileId == Int.MAX_VALUE) 1 else _nextMissileId + 1
        }
        val result = MissileId(_nextMissileId)
        _nextMissileId = if (_nextMissileId == Int.MAX_VALUE) 1 else _nextMissileId + 1
        return result
    }

    /** Applies one bounded slice of the original 100-tick automatic target scan. */
    internal fun assignAutomaticTargets(
        candidates: Collection<ServerRadarEntityData>,
        maxAttempts: Int,
    ): List<MissileLaunchingItem> {
        if (!operatingMode.isAuto() || !wcsPort.hasConnection || maxAttempts <= 0) return emptyList()

        val assignedTracks = liContainer.listLaunchingItem.asSequence()
            .mapNotNull { (it.target as? MissileTargetEntity)?.target?.trNo }
            .toHashSet()
        val added = ArrayList<MissileLaunchingItem>()
        candidates.asSequence()
            .filter { it.trNo !in assignedTracks && it.trNo !in tryAdded }
            .take(maxAttempts)
            .forEach { target ->
                tryAdded.add(target.trNo)
                if (target.ally != Ally.Enemy || !target.status.isVisibleFromRadar) return@forEach
                if (target is SingleServerRadarEntityData && target.registerComplex != null) return@forEach
                if (!liContainer.canAddLI()) return@forEach

                val item = MissileLaunchingItem(
                    nextMissileId(),
                    MissileTargetEntityServer(target),
                    null,
                ).also { it.isAddedByAuto = true }
                if (liContainer.addLaunchingItem(item)) {
                    assignedTracks.add(target.trNo)
                    added.add(item)
                }
            }
        return added
    }

    private fun updateAutomaticWcsTargets() {
        if (!operatingMode.isAuto() ||
            !wcsPort.hasConnection ||
            !getThisRadarEnabled() ||
            link11mode == mil.usn.asm.datalink.Link11Mode.Join
        ) {
            autoAddTimer = 0
            tryAdded.clear()
            return
        }
        autoAddTimer++
        val candidates = erAccess.entityList
        val attempts = if (autoAddTimer >= AUTO_ASSIGN_CYCLE_TICKS) {
            Int.MAX_VALUE
        } else {
            (candidates.size + AUTO_ASSIGN_CYCLE_TICKS - 1) / AUTO_ASSIGN_CYCLE_TICKS
        }
        assignAutomaticTargets(candidates, attempts)
        if (autoAddTimer >= AUTO_ASSIGN_CYCLE_TICKS) {
            autoAddTimer = 0
            tryAdded.clear()
        }
    }

    fun replaceLaunchingItemsFromNetwork(items: Collection<MissileLaunchingItem>) {
        require(items.size <= liContainer.limit) { "too many launching items: ${items.size}" }
        liContainer.clear()
        items.forEach { liContainer.addLaunchingItem(it.clone()) }
        clearPendingLaunchingItemDeltas()
    }

    fun applyLaunchingItemDelta(mode: MissileLaunchSyncAuto, items: Collection<MissileLaunchingItem>) {
        when (mode) {
            MissileLaunchSyncAuto.Add -> items.forEach { item ->
                val copy = item.clone()
                if (liContainer.getLaunchingItemByItemId(copy.missileID, false) == null) {
                    liContainer.addLaunchingItem(copy)
                } else {
                    liContainer.replaseLaunchingItem(copy, false)
                }
            }
            MissileLaunchSyncAuto.Update -> items.forEach { item ->
                liContainer.replaseLaunchingItem(item.clone(), false)
            }
            MissileLaunchSyncAuto.Del -> liContainer.removeLaunchingItems(items.map { it.missileID })
        }
        clearPendingLaunchingItemDeltas()
    }

    fun requestShareLIData(player: EntityPlayerMP) {
        if (!shareRequestedEPMP.contains(player)) shareRequestedEPMP.add(player)
        PacketHandlerASM.sendPacketEPM(
            LaunchingItemDataNewMessage(this, liContainer.listLaunchingItem),
            player,
        )
    }

    fun unRequestLIData(player: EntityPlayerMP) {
        shareRequestedEPMP.remove(player)
    }

    private fun syncLaunchingItemDeltas() {
        if (!updateLI) return
        val packets = listOf(
            LaunchingItemUpdateToCliMessage(this, addLLI, MissileLaunchSyncAuto.Add),
            LaunchingItemUpdateToCliMessage(this, upLLI, MissileLaunchSyncAuto.Update),
            LaunchingItemUpdateToCliMessage(this, delLLI, MissileLaunchSyncAuto.Del),
        )
        shareRequestedEPMP.forEach { player ->
            packets.forEach { PacketHandlerASM.sendPacketEPM(it, player) }
        }
        clearPendingLaunchingItemDeltas()
    }

    internal fun clearPendingLaunchingItemDeltas() {
        addLLI.clear()
        upLLI.clear()
        delLLI.clear()
        updateLI = false
    }

    private companion object {
        const val NBT_NET_MODE = "NetMode"
        const val NBT_NET_CHANNEL = "NetChannelNum"
        const val NBT_OPERATING_MODE = "operatingMode"
        const val NBT_ACTS_MODE = "actsMode"
        const val AUTO_ASSIGN_CYCLE_TICKS = 100
        const val TARGET_LOST_GRACE_TICKS = 100L
        const val TARGET_BELOW_WORLD_GRACE_TICKS = 100L
    }
}
