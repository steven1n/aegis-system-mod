package mil.usn.asm.radarEntity.server

import mil.usn.asm.CommonVars
import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.Entity

class ComplexServerRadarEntityData(
    rea: ServerEntityRadarAccess,
    entities: Iterable<SingleServerRadarEntityData>
) : ServerRadarEntityData(
    CommonVars.getTrackNo("Complex"), 
    "Complex", 
    Vec3D(0.0, 0.0, 0.0), 
    0L, 
    rea
) {

    val isValidComplex = true
    private val _entityList = LinkedHashSet<SingleServerRadarEntityData>()
    val entityList: Set<SingleServerRadarEntityData> get() = _entityList
    
    override var entityHeight: Float = 0f
        private set
        
    override var ally: Ally = Ally.Unknown

    init {
        for (e in entities) {
            registerEntity(e)
        }
        updateComplexValues()
    }

    fun registerEntity(entity: SingleServerRadarEntityData) {
        entity.registerComplex = this
        _entityList.add(entity)
        updateComplexValues()
    }

    fun removeEntity(entity: SingleServerRadarEntityData) {
        entity.registerComplex = null
        _entityList.remove(entity)
        if (_entityList.size <= 1) {
            entityRadarAccess.lostRadarEntityByTrack(trNo)
        } else {
            updateComplexValues()
        }
    }

    private fun updateComplexValues() {
        if (_entityList.isEmpty()) return
        
        var sumX = 0.0
        var sumY = 0.0
        var sumZ = 0.0
        var highest = Float.MIN_VALUE
        var lowest = Float.MAX_VALUE
        
        for (e in _entityList) {
            sumX += e.entityPos.x
            sumY += e.entityPos.y
            sumZ += e.entityPos.z
            if (e.entityPos.y.toFloat() > highest) highest = e.entityPos.y.toFloat()
            if (e.entityPos.y.toFloat() < lowest) lowest = e.entityPos.y.toFloat()
        }
        
        val n = _entityList.size.toDouble()
        val avgPos = Vec3D(sumX / n, sumY / n, sumZ / n)
        this.entityHeight = highest - lowest
        // Assume update uses current time from world
        update(avgPos, 0L, SREDUpdateConfig.default) 
    }

    val isRemoved: Boolean get() = this.status == RadarEntityStatus.Lost

    fun checkIsSpited(rea: ServerEntityRadarAccess) {
        val entitySet = _entityList.toMutableSet()
        entitySet.removeIf { it.isRemoved }
        
        val sets = mutableSetOf<Set<SingleServerRadarEntityData>>()
        
        while (entitySet.isNotEmpty()) {
            val first = entitySet.first()
            val group = LinkedHashSet<SingleServerRadarEntityData>()
            val queue = mutableListOf(first)
            
            while (queue.isNotEmpty()) {
                val current = queue.removeAt(0)
                if (group.add(current)) {
                    entitySet.remove(current)
                    for (near in current.nearEntities) {
                        if (near in entitySet && near !in queue) {
                            queue.add(near)
                        }
                    }
                }
            }
            sets.add(group)
        }
        
        val sortedSets = sets.sortedByDescending { it.size }
        if (sortedSets.isEmpty()) {
            rea.lostRadarEntityByTrack(trNo)
            return
        }
        
        val largest = sortedSets[0]
        _entityList.clear()
        _entityList.addAll(largest)
        
        if (_entityList.size <= 1) {
            for (e in _entityList) {
                e.registerComplex = null
            }
            rea.lostRadarEntityByTrack(trNo)
        } else {
            updateComplexValues()
        }
        
        for (i in 1 until sortedSets.size) {
            val group = sortedSets[i]
            if (group.size > 1) {
                rea.createComplex(group)
            } else {
                for (e in group) {
                    e.registerComplex = null
                }
            }
        }
    }

    override fun realEntityPos(world: net.minecraft.world.World): Vec3D {
        if (_entityList.isEmpty()) return Vec3D(0.0, 0.0, 0.0)
        var sumX = 0.0
        var sumY = 0.0
        var sumZ = 0.0
        for(e in _entityList) {
            val p = e.realEntityPos(world)
            sumX += p.x
            sumY += p.y
            sumZ += p.z
        }
        val s = _entityList.size.toDouble()
        return Vec3D(sumX / s, sumY / s, sumZ / s)
    }

    override fun realEntityMotion(world: net.minecraft.world.World): Vec3D {
        if (_entityList.isEmpty()) return Vec3D(0.0, 0.0, 0.0)
        var sumX = 0.0
        var sumY = 0.0
        var sumZ = 0.0
        for(e in _entityList) {
            val p = e.realEntityMotion(world)
            sumX += p.x
            sumY += p.y
            sumZ += p.z
        }
        val s = _entityList.size.toDouble()
        return Vec3D(sumX / s, sumY / s, sumZ / s)
    }

    override fun realEntities(world: net.minecraft.world.World): List<Entity> {
        return _entityList.map { it.entity }
    }

    override val representativeEntity: Entity get() = _entityList.first().entity

    override fun sync(radarData: ServerEntityRadarAccess) {
        val list = _entityList.toList()
        _entityList.clear()
        for(e in list) {
            val fromEra = radarData.getEntityDataFromEntity(e.entityID, false)
            if (fromEra != null) {
                registerEntity(fromEra)
            }
        }
    }
}
