package mil.usn.asm.radarEntity.client

import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.radar.RadarDataNewMessage
import mil.usn.asm.radarEntity.CommonEntityRadarAccess
import mil.usn.asm.radarEntity.IEntityRadarAccess
import mil.usn.asm.radarEntity.debugPoint.DebugPointData
import mil.usn.asm.toolStruct.EntityBasicInfo
import mil.usn.asm.vector.Vec3I

class ClientEntityRadarAccess : CommonEntityRadarAccess(), IEntityRadarAccess<ClientRadarEntityData> {

    public override var radarSearchPosition: Vec3I = Vec3I(0, 0, 0)
        

    public override var dataUpdate: Boolean = false
        

    private val entityByTrackNo = HashMap<Int, ClientRadarEntityData>(IEntityRadarAccess.EXPECTED_TRACKED_ENTITIES)
    override val listRMED: MutableSet<ComplexClientRadarEntityData> = LinkedHashSet()

    private val entityBasicInfoByEntityId = HashMap<Int, EntityBasicInfo>(IEntityRadarAccess.EXPECTED_TRACKED_ENTITIES)

    override val entityList: Collection<ClientRadarEntityData>
        get() = entityByTrackNo.values

    override fun getEntityDataFromTrack(trackNo: Int): ClientRadarEntityData? {
        return entityByTrackNo[trackNo]
    }

    override fun addRadarEntity(entity: ClientRadarEntityData) {
        entityByTrackNo[entity.trNo] = entity
        entity.bindFor(this)
        if (entity is ComplexClientRadarEntityData) {
            listRMED.add(entity)
        }
    }

    override fun lostRadarEntityByTrack(trackNo: Int) {
        val entity = entityByTrackNo.remove(trackNo)
        if (entity is ComplexClientRadarEntityData) {
            listRMED.remove(entity)
        }
    }

    override fun containsEntityByTrack(trackNo: Int): Boolean {
        return entityByTrackNo.containsKey(trackNo)
    }

    fun onRadarDataNewMessage(entityList: List<ClientRadarEntityData>, debugPoints: List<DebugPointData>, radarSearchPosition: Vec3I?) {
        clearRadarData()
        if (radarSearchPosition != null) {
            this.radarSearchPosition = radarSearchPosition
        }
        for (e in entityList) {
            e.bindFor(this)
        }
        for (e in entityList) {
            addRadarEntity(e)
        }
        for (e in entityList) {
            e.update(e)
        }
        super.setDebugPoints(debugPoints)
    }

    private fun clearRadarData() {
        entityByTrackNo.clear()
        listRMED.clear()
    }

    /** Client proxy lifetime exceeds a world; no radar state may cross that boundary. */
    fun reset() {
        clearRadarData()
        entityBasicInfoByEntityId.clear()
        clearDebugPoints()
        radarSearchPosition = Vec3I(0, 0, 0)
        dataUpdate = false
    }

    fun getEntityBasicInfo(entityId: Int): EntityBasicInfo? {
        return entityBasicInfoByEntityId[entityId]
    }

    override fun equals(other: Any?): Boolean {
        if (other !is ClientEntityRadarAccess) return false
        return radarSearchPosition == other.radarSearchPosition
    }

    override fun hashCode(): Int {
        return radarSearchPosition.hashCode()
    }
}
