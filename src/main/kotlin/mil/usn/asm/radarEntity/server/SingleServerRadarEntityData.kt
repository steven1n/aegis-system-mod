package mil.usn.asm.radarEntity.server

import mil.usn.asm.ASMConfigCore
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.radarEntity.ISingleRadarEntityData
import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.toolStruct.EntityBasicInfo
import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.Entity

class SingleServerRadarEntityData(
    val trAlly: EntityBasicInfo,
    riders: MutableList<EntityBasicInfo>,
    val entity: Entity,
    rea: ServerEntityRadarAccess,
    entityName: String = entity.commandSenderName ?: "Unknown"
) : ServerRadarEntityData(
    trAlly.trackNo,
    entityName, 
    Vec3D(entity.posX, entity.posY, entity.posZ), 
    entity.worldObj?.totalWorldTime ?: 0L, 
    rea
), ISingleRadarEntityData {

    override val entityID: Int get() = entity.entityId
    
    override var entityHeight: Float = entity.height
        private set

    var spd: Double = 0.0
        private set

    var rider: MutableList<EntityBasicInfo> = riders
        internal set
        
    var registerComplex: ComplexServerRadarEntityData? = null
        internal set(value) {
            field = value
            rider.forEach { it.complexTrackNo = value?.trNo }
        }

    var nearEntities: Set<SingleServerRadarEntityData> = emptySet()
        internal set

    override var ally: Ally = Ally.Unknown
        set(value) {
            field = value
            for (r in rider) {
                r.ally = value
            }
        }

    init {
        AegisSystemMod.proxy.dataAddUPIDTr[entityID] = trAlly
        rider.add(trAlly)
        ally = trAlly.ally
        trAlly.complexTrackNo?.let { complexTrackNo ->
            (entityRadarAccess.getEntityDataFromTrack(complexTrackNo) as? ComplexServerRadarEntityData)
                ?.registerEntity(this)
        }
    }

    fun update(update: SingleServerRadarEntityData, radarData: ServerEntityRadarAccess) {
        ally = update.ally
        spd = update.spd
        rider = update.rider
        entityHeight = update.entityHeight
        update.registerComplex?.let { oldComplex ->
            (radarData.getEntityDataFromTrack(oldComplex.trNo) as? ComplexServerRadarEntityData)
                ?.registerEntity(this)
        }
    }

    internal fun checkCanInComplex(
        era: ServerEntityRadarAccess,
        firstUpdate: Boolean,
        createComplex: (Iterable<SingleServerRadarEntityData>) -> ComplexServerRadarEntityData,
    ) {
        val newNear = era.entityList.asSequence()
            .filterIsInstance<SingleServerRadarEntityData>()
            .filter { it.status.isVisibleFromRadar }
            .filterNot { it.trNo == trNo }
            .filter { (entityPos - it.entityPos).norm < NEAR_DISTANCE }
            .toSet()

        nearEntities = newNear
        for (other in newNear) {
            other.nearEntities = other.nearEntities + this
        }

        if (!firstUpdate || registerComplex != null) return
        val closest = newNear.minByOrNull { (it.entityPos - entityPos).normPow2 } ?: return
        val complex = closest.registerComplex
        if (complex == null) {
            createComplex(newNear.filter { it.registerComplex == null } + this)
        } else {
            complex.registerEntity(this)
        }
    }

    val isLost: Boolean
        get() = status == RadarEntityStatus.Lost ||
            lostCnt >= runCatching { ASMConfigCore.rsLost }.getOrDefault(Int.MAX_VALUE)
    val isRemoved: Boolean get() = status == RadarEntityStatus.Lost

    override fun onRemove() {
        super.onRemove()
        for (other in nearEntities) {
            other.nearEntities = other.nearEntities - this
        }
        nearEntities = emptySet()
        registerComplex?.checkIsSpited(entityRadarAccess::createComplex)
    }

    override fun realEntityPos(world: net.minecraft.world.World): Vec3D {
        val current = world.getEntityByID(entityID)
        return current?.let { Vec3D(it.posX, it.posY, it.posZ) } ?: entityPos
    }

    override fun realEntityMotion(world: net.minecraft.world.World): Vec3D {
        val current = world.getEntityByID(entityID)
        return current?.let { Vec3D(it.motionX, it.motionY, it.motionZ) } ?: motion
    }

    override fun realEntities(world: net.minecraft.world.World): List<Entity> {
        return listOfNotNull(world.getEntityByID(entityID))
    }

    override val representativeEntity: Entity get() = entity

    override fun sync(radarData: ServerEntityRadarAccess) {}
    fun updateRiders(riders: List<mil.usn.asm.toolStruct.EntityBasicInfo>, time: Long) {
        if (lastUpdateTime == time) {
            rider.addAll(riders)
        } else {
            rider = riders.toMutableList()
        }
    }

    private companion object {
        const val NEAR_DISTANCE = 5.0
    }
}
