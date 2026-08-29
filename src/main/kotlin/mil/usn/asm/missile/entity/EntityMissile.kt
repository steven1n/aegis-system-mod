package mil.usn.asm.missile.entity

import mil.usn.asm.enums.LaunchableMissileType
import mil.usn.asm.enums.TargetType
import mil.usn.asm.vector.Vec3D

interface EntityMissile {
    val speed: Double
    val acceleration: Double
    val entityAge: Int
    val missileType: LaunchableMissileType
    val targettype: TargetType
    val pos: Vec3D

    /**
     * Receives a new WCS mid-course aim point. Existing placeholder missile
     * implementations remain source-compatible and explicitly report that
     * they cannot accept guidance until their entity runtime is restored.
     */
    fun acceptGuidanceTarget(target: Vec3D): Boolean = false

    /** Entity-backed missiles inherit death state; pure test/runtime adapters may override. */
    val isOperational: Boolean
        get() = (this as? net.minecraft.entity.Entity)?.isDead != true
}
