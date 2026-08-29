package mil.usn.asm.machineI.uyk43

import mil.usn.asm.toolStruct.launchingitem.GunLaunchingItem
import net.minecraft.entity.player.EntityPlayerMP

/**
 * Explicit safety gate for the not-yet-restored naval-gun command runtime.
 *
 * The former empty [update] method made callers believe gun orders were
 * accepted and then silently discarded them. Until real gun mounts expose
 * power, operating mode, ammunition and fire-control-radar state, every
 * command is rejected with a stable reason and no state is mutated.
 */
class GunLIController(val tileuyk43Cd: TileUYK43_CD) {
    val availability: GunLIAvailability = GunLIAvailability.Disabled(
        "naval-gun runtime is unavailable: TileNavalGun is not operationally implemented",
    )

    val isEnabled: Boolean
        get() = availability is GunLIAvailability.Enabled

    fun submit(item: GunLaunchingItem): GunLICommandResult {
        @Suppress("UNUSED_VARIABLE")
        val ignored = item
        return GunLICommandResult.Disabled((availability as GunLIAvailability.Disabled).reason)
    }

    fun update(shareRequestedEPMP: List<EntityPlayerMP>) {
        @Suppress("UNUSED_VARIABLE")
        val ignored = shareRequestedEPMP
        // Deliberately inert: submit() cannot enqueue work while disabled.
    }
}

sealed class GunLIAvailability {
    object Enabled : GunLIAvailability()
    data class Disabled(val reason: String) : GunLIAvailability()
}

sealed class GunLICommandResult {
    object Accepted : GunLICommandResult()
    data class Disabled(val reason: String) : GunLICommandResult()
}
