package mil.usn.asm.toolStruct
import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.radarEntity.server.SingleServerRadarEntityData
import mil.usn.asm.radarEntity.server.ComplexServerRadarEntityData
class WeaponRadarEntityData : WeaponEntityData {
    val type: Int
    val sred: ServerRadarEntityData
    constructor(sred: SingleServerRadarEntityData) : super(sred.realEntities(null!!)[0]) {
        this.type = 0
        this.sred = sred
    }
    constructor(sred: ComplexServerRadarEntityData) : super(sred.realEntities(null!!)[0]) {
        this.type = 1
        this.sred = sred
    }
    constructor(sred: ServerRadarEntityData) : super(sred.realEntities(null!!)[0]) {
        this.type = if (sred is ComplexServerRadarEntityData) 1 else 0
        this.sred = sred
    }
}
