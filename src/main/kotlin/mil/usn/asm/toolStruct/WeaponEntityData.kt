package mil.usn.asm.toolStruct

import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityList

/**
 * **三大"统一双重表示"适配器模式之三**（见 `AI_ONBOARDING.md` 1.5 节）。
 *
 * 武器在瞄准/交战时，目标可能有两种完全不同的来源：
 *  - [WeaponEntity]：一个**真实的游戏实体**（CIWS 直接看到的东西）
 *  - `WeaponRadarEntityData`：一条**雷达航迹**（CD 经指挥链下发的目标，
 *    武器自己可能根本看不见它）
 *
 * 这个 sealed 基类把两者收敛成同一组取值接口，武器代码于是只写一份。
 */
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

/** 目标是一个真实游戏实体——各项直接取自实体本身。 */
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

    override val isDead: Boolean get() = baseEntity.isDead

    /** 优先用注册名，未注册的实体退回它的显示名。 */
    override val entityString: String
        get() = EntityList.getEntityString(baseEntity) ?: baseEntity.commandSenderName

    override fun canAttackWithItem(): Boolean = baseEntity.canAttackWithItem()
}
