package mil.usn.asm.toolStruct.launchingitem

import mil.usn.asm.vector.Vec3D
import java.io.Serializable

/**
 * What a launching item is aimed at: either a fixed world-space point, or a
 * tracked radar contact (with separate server/client-side representations,
 * matching this project's consistent split between server-authoritative
 * data and client-display data — see `radarEntity`'s
 * `ServerRadarEntityData`/`ClientRadarEntityData`).
 *
 * Rewritten from `toolStruct/MissileTarget.kt` +
 * `MissileTargetEntity`/`MissileTargetEntityServer`/`MissileTargetEntityClient`/
 * `MissileTargetPosition`.
 */
sealed class MissileTarget : Serializable {
    abstract val position: Vec3D
}

data class MissileTargetPosition(val target: Vec3D) : MissileTarget() {
    override val position: Vec3D get() = target
}

sealed class MissileTargetEntity : MissileTarget()

// TODO: [depends on radarEntity, not yet rewritten] These two need a real
// `ServerRadarEntityData`/`ClientRadarEntityData` reference (from the
// `radarEntity` module) to know the tracked contact's current position —
// this project rewrites modules one at a time and hasn't reached
// `radarEntity` yet. Come back here once it exists and:
//   1. give `MissileTargetEntityServer`/`MissileTargetEntityClient` a real
//      constructor parameter of that type instead of the placeholder `Any`
//      below,
//   2. implement `position` by reading the tracked contact's actual
//      position instead of throwing,
//   3. implement the original's `writeData`/`readData` (which converts a
//      server-side target to client-representation format before writing,
//      so the wire format is the same regardless of which side serializes
//      it) and the original's deliberate ban on Java's default
//      `writeObject`/`readObject` serialization for the server variant.
// Everything elsewhere in this rewrite that only depends on the sealed
// `MissileTarget`/`MissileTargetEntity` supertypes (not on these two
// concretely) is unaffected by leaving them unfinished for now.

@Deprecated("Placeholder pending the `radarEntity` module — see TODO above.")
data class MissileTargetEntityServer(val placeholder: Any) : MissileTargetEntity() {
    override val position: Vec3D
        get() = error("MissileTargetEntityServer isn't wired up to a real radar contact yet (pending radarEntity module)")
}

@Deprecated("Placeholder pending the `radarEntity` module — see TODO above.")
data class MissileTargetEntityClient(val placeholder: Any) : MissileTargetEntity() {
    override val position: Vec3D
        get() = error("MissileTargetEntityClient isn't wired up to a real radar contact yet (pending radarEntity module)")
}