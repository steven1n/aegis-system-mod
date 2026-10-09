package mil.usn.asm.registry

import cpw.mods.fml.common.registry.EntityRegistry
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.block.seat.EntitySeat
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS

object RegistryEntity {
    const val SEAT_NAME = "Seat"
    const val SEAT_ID = 4
    const val SEAT_TRACKING_RANGE = 30_000_000
    const val SEAT_UPDATE_FREQUENCY = Int.MAX_VALUE
    const val CIWS_NAME = "BulletCIWS"
    const val CIWS_ID = 1
    const val CIWS_TRACKING_RANGE = 30_000_000
    const val CIWS_UPDATE_FREQUENCY = 1

    fun registerAll() {
        EntityRegistry.registerModEntity(
            EntitySeat::class.java, SEAT_NAME, SEAT_ID, AegisSystemMod,
            SEAT_TRACKING_RANGE, SEAT_UPDATE_FREQUENCY, false,
        )
        EntityRegistry.registerModEntity(
            EntityBulletCIWS::class.java, CIWS_NAME, CIWS_ID, AegisSystemMod,
            CIWS_TRACKING_RANGE, CIWS_UPDATE_FREQUENCY, true,
        )
    }
}
