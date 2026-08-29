package mil.usn.asm.radarEntity.server

import mil.usn.asm.CommonVars
import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.vector.Vec3D
import mil.usn.asm.vector.average
import net.minecraft.entity.Entity
import net.minecraft.world.World

/** A formation track made from connected groups of nearby single tracks. */
class ComplexServerRadarEntityData(
    era: ServerEntityRadarAccess,
    entities: Iterable<SingleServerRadarEntityData>,
) : ServerRadarEntityData(
    newComplexId(era, entities),
    "Complex",
    Vec3D(Double.NaN, Double.NaN, Double.NaN),
    0L,
    era,
) {
    private val _entityList = LinkedHashSet<SingleServerRadarEntityData>()
    val entityList: Set<SingleServerRadarEntityData> get() = _entityList

    override var ally: Ally = entities.groupBy { it.ally }
        .maxByOrNull { it.value.size }
        ?.key
        ?: Ally.Unknown
        set(value) {
            _entityList.forEach { it.ally = value }
            field = value
        }

    override val entityHeight: Float
        get() {
            if (_entityList.isEmpty()) return 0f
            val highest = _entityList.maxOf { it.entityY + it.entityHeight }
            val lowest = _entityList.minOf { it.entityY }
            return (highest - lowest).toFloat()
        }

    val isValidComplex: Boolean get() = _entityList.size > 1
    val isNotValidComplex: Boolean get() = !isValidComplex

    fun registerEntity(entity: SingleServerRadarEntityData) {
        entity.registerComplex?.takeIf { it !== this }?.unregisterEntity(entity)
        _entityList.add(entity)
        entity.registerComplex = this
        entity.ally = ally
    }

    fun tryRegisterEntity(entity: SingleServerRadarEntityData) {
        if (_entityList.any { (it.entityPos - entity.entityPos).norm < NEAR_DISTANCE }) {
            registerEntity(entity)
        }
    }

    fun unregisterEntity(entity: SingleServerRadarEntityData) {
        if (_entityList.remove(entity)) entity.registerComplex = null
    }

    fun unregisterAllEntity() {
        val iterator = _entityList.iterator()
        while (iterator.hasNext()) {
            val entity = iterator.next()
            iterator.remove()
            entity.registerComplex = null
        }
    }

    fun update(worldTime: Long, config: SREDUpdateConfig) {
        update(_entityList.map { it.entityPos }.average(), worldTime, config)
        visibleSystems = _entityList.flatMapTo(LinkedHashSet()) { it.visibleSystems }
    }

    /** Rebuild connected components after members move apart. */
    fun checkIsSpited(createComplex: (Iterable<SingleServerRadarEntityData>) -> ComplexServerRadarEntityData) {
        val remaining = _entityList
            .filter { !it.isLost && it.status.isVisibleFromRadar }
            .toMutableSet()
        val groups = ArrayList<Set<SingleServerRadarEntityData>>()

        while (remaining.isNotEmpty()) {
            val group = LinkedHashSet<SingleServerRadarEntityData>()
            val queue = ArrayDeque<SingleServerRadarEntityData>()
            queue.add(remaining.first())
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                if (!remaining.remove(current) || !group.add(current)) continue
                current.nearEntities
                    .filter { it in remaining }
                    .forEach(queue::addLast)
            }
            if (group.isNotEmpty()) groups.add(group)
        }

        if (groups.isEmpty()) {
            unregisterAllEntity()
            return
        }
        if (groups.size == 1) return
        val sortedGroups = groups.sortedByDescending { it.size }
        unregisterAllEntity()
        sortedGroups.first().forEach(::registerEntity)

        for (group in sortedGroups.drop(1)) {
            if (group.size <= 1) continue
            val existing = group.asSequence()
                .mapNotNull { it.registerComplex }
                .filterNot { it === this }
                .maxByOrNull { it.entityList.size }
            val destination = existing ?: createComplex(group)
            group.forEach(destination::registerEntity)
        }
    }

    override fun realEntityPos(world: World): Vec3D = _entityList.mapNotNull { member ->
        world.getEntityByID(member.entityID)?.let { Vec3D(it.posX, it.posY, it.posZ) }
    }.average()

    override fun realEntityMotion(world: World): Vec3D = _entityList.mapNotNull { member ->
        world.getEntityByID(member.entityID)?.let { Vec3D(it.motionX, it.motionY, it.motionZ) }
    }.average()

    override fun realEntities(world: World): List<Entity> =
        _entityList.flatMap { it.realEntities(world) }

    override val representativeEntity: Entity get() = _entityList.first().representativeEntity

    override fun onRemove() = unregisterAllEntity()

    override fun sync(radarData: ServerEntityRadarAccess) {
        val oldMembers = _entityList.toList()
        unregisterAllEntity()
        oldMembers.forEach { old ->
            radarData.getEntityDataFromEntity(old.entityID, false)?.let { current ->
                registerEntity(current)
                current.update(old, radarData)
            }
        }
    }

    private companion object {
        const val NEAR_DISTANCE = 5.0

        fun newComplexId(
            era: ServerEntityRadarAccess,
            entities: Iterable<SingleServerRadarEntityData>,
        ): Int {
            val reusable = entities.groupBy { it.trAlly.complexTrackNo }
                .filterKeys { it != null }
                .maxByOrNull { it.value.size }
                ?.key
            if (reusable != null && !era.containsEntityByTrack(reusable)) return reusable
            return CommonVars.trNoMax++
        }
    }
}
