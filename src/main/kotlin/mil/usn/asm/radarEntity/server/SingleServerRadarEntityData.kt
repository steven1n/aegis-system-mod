package mil.usn.asm.radarEntity.server

import mil.usn.asm.CommonVars
import mil.usn.asm.radarEntity.ISingleRadarEntityData
import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.TargetKind
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.toolStruct.EntityBasicInfo
import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.Entity

class SingleServerRadarEntityData(
    val trAlly: EntityBasicInfo,
    val rider: MutableList<EntityBasicInfo>,
    val entity: Entity,
    rea: ServerEntityRadarAccess,
    entityName: String = entity.commandSenderName ?: "Unknown"
) : ServerRadarEntityData(
    CommonVars.getTrackNo(entityName), 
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
        
    var registerComplex: ComplexServerRadarEntityData? = null
        internal set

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
        ally = trAlly.ally
        checkCanInComplex()
    }

    fun updateByNewValue(entity: Entity?, entityInfo: EntityBasicInfo, config: SREDUpdateConfig) {
        if (entity != null) {
            this.entityHeight = entity.height
            update(Vec3D(entity.posX, entity.posY, entity.posZ), entity.worldObj.totalWorldTime, config)
            checkCanInComplex()
        }
    }

    internal fun checkCanInComplex() {
        val allSingles = entityRadarAccess.entityList.asSequence().filterIsInstance<SingleServerRadarEntityData>()
        val threshold = 10.0 // ASMConfigCore or similar
        val newNear = allSingles
            .filter { it != this && !it.isRemoved }
            .filter { (it.entityPos - this.entityPos).norm < threshold }
            .toSet()

        this.nearEntities = newNear
        for (other in newNear) {
            other.nearEntities = other.nearEntities + this
        }
    }

    val isRemoved: Boolean get() = this.status == RadarEntityStatus.Lost

    override fun onRemove() {
        super.onRemove()
        for (other in nearEntities) {
            other.nearEntities = other.nearEntities - this
        }
        nearEntities = emptySet()
        registerComplex?.checkIsSpited(entityRadarAccess as ServerEntityRadarAccess)
    }

    override fun realEntityPos(world: net.minecraft.world.World): Vec3D {
        return Vec3D(entity.posX, entity.posY, entity.posZ)
    }

    override fun realEntityMotion(world: net.minecraft.world.World): Vec3D {
        return Vec3D(entity.motionX, entity.motionY, entity.motionZ)
    }

    override fun realEntities(world: net.minecraft.world.World): List<Entity> {
        return listOf(entity)
    }

    override val representativeEntity: Entity get() = entity

    override fun sync(radarData: ServerEntityRadarAccess) {}
    fun updateRiders(riders: List<mil.usn.asm.toolStruct.EntityBasicInfo>, time: Long) {}
}
