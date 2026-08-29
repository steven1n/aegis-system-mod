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
}
