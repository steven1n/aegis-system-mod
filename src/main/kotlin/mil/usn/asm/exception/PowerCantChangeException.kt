package mil.usn.asm.exception

/**
 * Thrown when a device's power state cannot be toggled because a
 * precondition is unmet — e.g. a naval gun refusing to power on until its
 * fire-control radar is connected.
 *
 * Rewritten from `exception/PowerCantChangeException.kt` (the project's only
 * custom exception). The original carries just a reason string and no extra
 * state; callers surface [reason] to the player, typically via
 * `PowerMessage` -> `PowerCantChangeMessage` -> the `ToastPowerCantChange`
 * toast.
 */
class PowerCantChangeException(reason: String?) : Exception(reason)