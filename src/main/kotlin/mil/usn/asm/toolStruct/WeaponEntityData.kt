package mil.usn.asm.toolStruct

import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityList

/** Common targeting view shared by direct entities and server radar tracks. */
sealed class WeaponEntityData {
    abstract val posX: Double
    abstract val posY: Double
    abstract val posZ: Double
    abstract val height: Float
    abstract val lastTickPosX: Double
    abstract val lastTickPosY: Double
    abstract val lastTickPosZ: Double
    abstract val prevPosX: Double
    abstract val prevPosY: Double
    abstract val prevPosZ: Double
    abstract val entityString: String
    abstract val isDead: Boolean
    abstract fun canAttackWithItem(): Boolean

    val pos: Vec3D get() = Vec3D(posX, posY, posZ)
}

/** Target backed by a live Minecraft entity. */
class WeaponEntity(baseEntity: Entity) : WeaponEntityData() {
    var baseEntity: Entity = baseEntity
        internal set

    override val posX: Double get() = baseEntity.posX
    override val posY: Double get() = baseEntity.posY
    override val posZ: Double get() = baseEntity.posZ
    override val height: Float get() = baseEntity.height
    override val lastTickPosX: Double get() = baseEntity.lastTickPosX
    override val lastTickPosY: Double get() = baseEntity.lastTickPosY
    override val lastTickPosZ: Double get() = baseEntity.lastTickPosZ
    override val prevPosX: Double get() = baseEntity.prevPosX
    override val prevPosY: Double get() = baseEntity.prevPosY
    override val prevPosZ: Double get() = baseEntity.prevPosZ
    override val entityString: String
        get() = EntityList.getEntityString(baseEntity) ?: baseEntity.commandSenderName
    override val isDead: Boolean get() = baseEntity.isDead

    override fun canAttackWithItem(): Boolean = baseEntity.canAttackWithItem()
}
