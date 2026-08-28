package mil.usn.asm.toolStruct
open class WeaponEntityData(override val entity: net.minecraft.entity.Entity) : WeaponEntity {
    val posX get() = entity.posX
    val posY get() = entity.posY
    val posZ get() = entity.posZ
    val prevPosX get() = entity.prevPosX
    val prevPosY get() = entity.prevPosY
    val prevPosZ get() = entity.prevPosZ
    val lastTickPosX get() = entity.lastTickPosX
    val lastTickPosY get() = entity.lastTickPosY
    val lastTickPosZ get() = entity.lastTickPosZ
    val height get() = entity.height
    val width get() = entity.width
}
