package mil.usn.asm.toolStruct

import mil.usn.asm.radarEntity.server.ServerRadarEntityData

/**
 * **三大"统一双重表示"适配器模式之三**（见 AI_ONBOARDING.md 1.5 节）。
 *
 * 目标来自雷达航迹而非直接可见实体时，武器使用此适配器统一访问目标位置信息。
 * 位置、速度与状态直接读取 [ServerRadarEntityData]，不会退回可能过期的实体快照。
 */
class WeaponRadarEntityData(baseEntity: ServerRadarEntityData) : WeaponEntityData() {
    var baseEntity: ServerRadarEntityData = baseEntity
        internal set

    override val posX: Double get() = baseEntity.entityX
    override val posY: Double get() = baseEntity.entityY
    override val posZ: Double get() = baseEntity.entityZ
    override val height: Float get() = baseEntity.entityHeight
    override val lastTickPosX: Double get() = baseEntity.prevTickPos.x
    override val lastTickPosY: Double get() = baseEntity.prevTickPos.y
    override val lastTickPosZ: Double get() = baseEntity.prevTickPos.z
    override val prevPosX: Double get() = baseEntity.prevTickPos.x
    override val prevPosY: Double get() = baseEntity.prevTickPos.y
    override val prevPosZ: Double get() = baseEntity.prevTickPos.z
    override val entityString: String get() = baseEntity.entityName
    override val isDead: Boolean get() = baseEntity.status.isVisibleFromRadar

    override fun canAttackWithItem(): Boolean = true
}
