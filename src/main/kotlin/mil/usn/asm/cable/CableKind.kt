package mil.usn.asm.cable

/**
 * Physical cable color/kind. Rewritten from `cable/CableKind.kt`.
 */
enum class CableKind {
    White,
    Gray,
    Black,
}

/**
 * Logical signal kind carried over a cable, and which [CableKind]s can carry it.
 *
 * Rewritten from `cable/SignalKind.kt`. The original used a reflection-based
 * workaround here because it needed each constant to reference *sibling*
 * enum constants during construction (a genuine forward-reference problem
 * within the same enum). That problem doesn't apply here: [SignalKind] only
 * references [CableKind], a completely separate, already-fully-defined enum,
 * so a plain `when` is enough — no reflection needed.
 */
enum class SignalKind {
    White,
    Gray,
    ;

    /** Which [CableKind]s can carry this signal. Black is the "universal" cable. */
    val cables: Set<CableKind>
        get() = when (this) {
            White -> setOf(CableKind.White, CableKind.Black)
            Gray -> setOf(CableKind.Gray, CableKind.Black)
        }
}

/**
 * Declares which [SignalKind]s a device is willing to connect over.
 * Rewritten from `cable/CableConnectableInfo.kt`.
 */
data class CableConnectableInfo(
    val connectableSignals: Set<SignalKind>,
)