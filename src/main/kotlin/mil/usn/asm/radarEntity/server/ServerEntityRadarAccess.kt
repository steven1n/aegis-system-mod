package mil.usn.asm.radarEntity.server

import cpw.mods.fml.common.eventhandler.SubscribeEvent
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent
import mil.usn.asm.ASMConfigCore
import mil.usn.asm.CommonVars
import mil.usn.asm.Logger
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.radar.RadarDataNewMessage
import mil.usn.asm.observer.Observable
import mil.usn.asm.observer.Subject
import mil.usn.asm.radarEntity.CommonEntityRadarAccess
import mil.usn.asm.radarEntity.IEntityRadarAccess
import mil.usn.asm.radarEntity.debugPoint.DebugPointData
import mil.usn.asm.radarEntity.recording.RadarDataRecorder
import mil.usn.asm.toolStruct.EntityBasicInfo
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.player.EntityPlayerMP
import java.lang.ref.ReferenceQueue
import java.lang.ref.WeakReference
import java.util.concurrent.CopyOnWriteArrayList

class ServerEntityRadarAccess() : CommonEntityRadarAccess(), IEntityRadarAccess<ServerRadarEntityData> {

    override var radarSearchPosition: Vec3I = Vec3I(0, 0, 0)

    override var dataUpdate: Boolean = false

    internal var isUpdatedAllEntities: Boolean = true
    internal var updateI: Int = 0
    internal var updateAllEntityListCnt: Int =
        runCatching { ASMConfigCore.rsUptime }.getOrDefault(0)
    
    internal val addedEntityList: ArrayList<ServerRadarEntityData> = ArrayList()
    internal val updateEntityList: ArrayList<ServerRadarEntityData> = ArrayList()
    internal val delEntityList: ArrayList<ServerRadarEntityData> = ArrayList()

    lateinit var tileCD: TileUYK43_CD
        internal set

    val shareRequestedPlayers = CopyOnWriteArrayList<EntityPlayerMP>()

    private val entityByEntityId = HashMap<Int, SingleServerRadarEntityData>(IEntityRadarAccess.EXPECTED_TRACKED_ENTITIES)
    private val entityByTrackNo = HashMap<Int, ServerRadarEntityData>(IEntityRadarAccess.EXPECTED_TRACKED_ENTITIES)
    
    override val listRMED: MutableSet<ComplexServerRadarEntityData> = LinkedHashSet()

    private val _onAddEntity = Subject<ServerRadarEntityData>()
    val onAddEntity: Observable<ServerRadarEntityData> by _onAddEntity

    private val _onModificationEntity = Subject<ServerRadarEntityData>()
    val onModificationEntity: Observable<ServerRadarEntityData> by _onModificationEntity

    private val _onRemoveEntity = Subject<ServerRadarEntityData>()
    val onRemoveEntity: Observable<ServerRadarEntityData> by _onRemoveEntity

    private val entityBasicInfoByEntityId = HashMap<Int, mil.usn.asm.toolStruct.EntityBasicInfo>(IEntityRadarAccess.EXPECTED_TRACKED_ENTITIES)
    private val _recorders: MutableList<RadarDataRecorder> = ArrayList()

    init {
        EventHandler.addInstance(this)
    }

    constructor(tileCD: TileUYK43_CD) : this() {
        this.tileCD = tileCD
        this.radarSearchPosition = tileCD.pos
    }

    override val entityList: Collection<ServerRadarEntityData>
        get() = entityByTrackNo.values

    @Deprecated(message = "don't call this", level = DeprecationLevel.ERROR)
    fun clearNowRadarData() {
        clearRadarData()
    }

    /** Clears the authoritative radar picture; callers must already be on the server thread. */
    fun clearRadarData() {
        entityByEntityId.clear()
        entityByTrackNo.clear()
        entityBasicInfoByEntityId.clear()
        listRMED.clear()
        CommonVars.trNoMax = 0
    }

    val shareRequestedEDP: Set<EntityPlayerMP>
        get() = shareRequestedPlayers.toSet()

    fun radarDataRequestShare(playerMP: EntityPlayerMP) {
        if (shareRequestedPlayers.addIfAbsent(playerMP)) {
            sendRadarDataNewMessageTo(playerMP)
        }
    }

    fun radarDataRequestShare(playerMPs: Collection<EntityPlayerMP>) {
        for (playerMP in playerMPs) {
            radarDataRequestShare(playerMP)
        }
    }

    fun radarDataUnRequest(playerMP: EntityPlayerMP) {
        shareRequestedPlayers.remove(playerMP)
    }

    fun radarDataAllUnRequest() {
        shareRequestedPlayers.clear()
    }

    fun sendRadarDataNewMessageTo(playerMP: EntityPlayerMP) {
        PacketHandlerASM.sendPacketEPM(
            RadarDataNewMessage(
                entityList,
                getAllDebugPoint(),
                radarSearchPosition
            ), 
            playerMP
        )
    }

    public override fun getUpdateMap(): Map<String, DebugPointData?> {
        return super.getUpdateMap()
    }

    fun getEntityDataFromEntity(entityId: Int, notFoundError: Boolean = true): SingleServerRadarEntityData? {
        val entity = entityByEntityId[entityId]
        if (entity != null) return entity
        if (notFoundError) {
            Logger.error("entity $entityId not found in the ServerREA")
        }
        return null
    }

    override fun getEntityDataFromTrack(trackNo: Int): ServerRadarEntityData? {
        return entityByTrackNo[trackNo]
    }

    fun createComplex(entities: Iterable<SingleServerRadarEntityData>): ComplexServerRadarEntityData {
        val complex = ComplexServerRadarEntityData(this, entities)
        addRadarEntity(complex)
        for (entity in entities) {
            complex.registerEntity(entity)
        }
        return complex
    }

    override fun addRadarEntity(entity: ServerRadarEntityData) {
        entityByTrackNo[entity.trNo] = entity
        if (entity is SingleServerRadarEntityData) {
            entityByEntityId[entity.entityID] = entity
            val ally = entity.trAlly
            setEntityBasicInfo(entity.entityID, ally)
        } else if (entity is ComplexServerRadarEntityData) {
            listRMED.add(entity)
        }
        _onAddEntity(entity)
    }

    override fun lostRadarEntityByTrack(trackNo: Int) {
        val entity = entityByTrackNo[trackNo] ?: return
        entity.lost()
        entityByTrackNo.remove(trackNo)
        
        if (entity is SingleServerRadarEntityData) {
            entityByEntityId.remove(entity.entityID)
        } else if (entity is ComplexServerRadarEntityData) {
            listRMED.remove(entity)
            for (subEntity in entity.entityList) {
                _onModificationEntity(subEntity)
            }
        }
        _onRemoveEntity(entity)
        entity.onRemove()
    }

    override fun containsEntityByTrack(trackNo: Int): Boolean {
        return entityByTrackNo.containsKey(trackNo)
    }

    fun containsEntityByEntityId(entityId: Int): Boolean {
        return entityByEntityId.containsKey(entityId)
    }

    fun getEntityBasicInfo(entityId: Int): mil.usn.asm.toolStruct.EntityBasicInfo? {
        return entityBasicInfoByEntityId[entityId]
    }

    fun setEntityBasicInfo(entityId: Int, info: mil.usn.asm.toolStruct.EntityBasicInfo) {
        entityBasicInfoByEntityId[entityId] = info
    }

    val recorders: List<RadarDataRecorder>
        get() = _recorders

    fun addRecorder(recorder: RadarDataRecorder) {
        _recorders.add(recorder)
    }

    fun removeRecorder(recorder: RadarDataRecorder) {
        _recorders.remove(recorder)
    }

    override fun equals(other: Any?): Boolean {
        return other is ServerEntityRadarAccess && other.radarSearchPosition == this.radarSearchPosition
    }

    override fun hashCode(): Int {
        return radarSearchPosition.hashCode()
    }

    companion object EventHandler {
        private val queue = ReferenceQueue<ServerEntityRadarAccess>()
        /** Written by Tile construction and the cleaner thread, read by FML's logout thread. */
        private val references = CopyOnWriteArrayList<WeakReference<ServerEntityRadarAccess>>()

        init {
            ReferenceThread.start()
        }

        @SubscribeEvent
        fun onPlayerLoggedOut(event: PlayerLoggedOutEvent) {
            for (reference in references) {
                val access = reference.get()
                if (access != null) {
                    access.shareRequestedPlayers.removeAll { it.entityId == event.player.entityId }
                } else {
                    references.remove(reference)
                }
            }
        }

        private fun addInstance(reference: ServerEntityRadarAccess) {
            references.add(WeakReference(reference, queue))
        }

        private object ReferenceThread : Thread("ServerEntityRadarAccess Reference Cleaner") {
            init {
                isDaemon = true
            }

            override fun run() {
                while (true) {
                    try {
                        val ref = queue.remove()
                        references.remove(ref)
                    } catch (e: InterruptedException) {
                        break
                    }
                }
            }
        }
    }
}
