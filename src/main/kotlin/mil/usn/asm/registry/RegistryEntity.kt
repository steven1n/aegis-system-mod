package mil.usn.asm.registry

import cpw.mods.fml.common.registry.EntityRegistry
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.block.seat.EntitySeat

object RegistryEntity {
    const val SEAT_NAME = "Seat"
    const val SEAT_ID = 4
    const val SEAT_TRACKING_RANGE = 30_000_000
    const val SEAT_UPDATE_FREQUENCY = Int.MAX_VALUE

    fun registerAll() {
        EntityRegistry.registerModEntity(
            EntitySeat::class.java, SEAT_NAME, SEAT_ID, AegisSystemMod,
            SEAT_TRACKING_RANGE, SEAT_UPDATE_FREQUENCY, false,
        )
    }
}
