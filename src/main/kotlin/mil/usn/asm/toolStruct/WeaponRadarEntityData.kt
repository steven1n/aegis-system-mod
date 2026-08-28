package mil.usn.asm.toolStruct

import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.radarEntity.server.SingleServerRadarEntityData
import mil.usn.asm.radarEntity.server.ComplexServerRadarEntityData
import net.minecraft.entity.Entity

/**
 * **三大"统一双重表示"适配器模式之三**（见 AI_ONBOARDING.md 1.5 节）。
 *
 * 目标来自雷达航迹而非直接可见实体时，武器使用此适配器统一访问目标位置信息。
 * 从 [ServerRadarEntityData] 取出代表实体列表的第一个作为委托实体。
 */
class WeaponRadarEntityData : WeaponEntityData {

    val type: Int
    val sred: ServerRadarEntityData

    constructor(sred: SingleServerRadarEntityData) : super(sred.representativeEntity) {
        this.type = 0
        this.sred = sred
    }

    constructor(sred: ComplexServerRadarEntityData) : super(sred.representativeEntity) {
        this.type = 1
        this.sred = sred
    }

    constructor(sred: ServerRadarEntityData) : super(sred.representativeEntity) {
        this.type = if (sred is ComplexServerRadarEntityData) 1 else 0
        this.sred = sred
    }
}
