package mil.usn.asm.display

import mil.usn.asm.AegisSystemMod
import net.minecraft.util.ResourceLocation

/** Separate visual-extension identities; these do not participate in missile runtime behavior. */
enum class MissileDisplayKind(
    val registryName: String,
    val modelName: String,
    val pose: MissileDisplayPose,
    val sourceBounds: MissileDisplayBounds,
) {
    ASTER_15("MissileDisplay_ASTER_15", "ASTER_15.obj", MissileDisplayPose.ASTER, MissileDisplayBounds(0f, 4.2f, -0.449f, 0.449f, -0.449f, 0.449f)),
    ASTER_30("MissileDisplay_ASTER_30", "ASTER_30.obj", MissileDisplayPose.ASTER, MissileDisplayBounds(0f, 4.9f, -0.449f, 0.449f, -0.449f, 0.449f)),
    SM2_BLOCK3B("MissileDisplay_SM2_Block3B", "SM_2_block3B.obj", MissileDisplayPose.UPRIGHT_Y, MissileDisplayBounds(-0.343654f, 0.343654f, -2.367498f, 2.357498f, -0.343653f, 0.343654f)),
    SM2_BLOCK4("MissileDisplay_SM2_Block4", "SM_2_block4.obj", MissileDisplayPose.UPRIGHT_Y, MissileDisplayBounds(-0.5369785f, 0.5369785f, -0.027976379f, 6.6126084f, -0.53697914f, 0.53697914f)),
    SM3_BLOCK1A("MissileDisplay_SM3_Block1A", "SM_3_block1A.obj", MissileDisplayPose.UPRIGHT_Y, MissileDisplayBounds(-0.5369794f, 0.5369775f, -0.05544159f, 6.5851526f, -0.67064196f, 0.40331635f)),
    TOMAHAWK("MissileDisplay_Tomahawk", "BGM_109_TOMAHAWK.obj", MissileDisplayPose.TOMAHAWK, MissileDisplayBounds(-1.2983868f, 1.2983868f, -0.6115978f, 0.6116572f, -3.16437f, 3.0963087f));

    val modelResource: ResourceLocation
        get() = ResourceLocation(AegisSystemMod.DOMAIN, "models/$modelName")
}

enum class MissileDisplayPose { ASTER, UPRIGHT_Y, TOMAHAWK }

data class MissileDisplayBounds(
    val minX: Float, val maxX: Float,
    val minY: Float, val maxY: Float,
    val minZ: Float, val maxZ: Float,
)

data class MissileDisplayPoint(val x: Float, val y: Float, val z: Float)

data class MissileDisplayWorldBounds(
    val minX: Double, val minY: Double, val minZ: Double,
    val maxX: Double, val maxY: Double, val maxZ: Double,
)

/** CPU counterpart of the TESR transform; it also owns the exact all-vertex culling envelope. */
object MissileDisplayGeometry {
    fun axisPoint(kind: MissileDisplayKind, x: Float, y: Float, z: Float): MissileDisplayPoint = when (kind.pose) {
        MissileDisplayPose.ASTER -> MissileDisplayPoint(y, -x, z) // GL rotate Z -90
        MissileDisplayPose.UPRIGHT_Y -> MissileDisplayPoint(x, y, z)
        MissileDisplayPose.TOMAHAWK -> MissileDisplayPoint(x, -z, y) // GL rotate X +90
    }

    fun groundOffset(kind: MissileDisplayKind): Float = when (kind.pose) {
        MissileDisplayPose.ASTER -> kind.sourceBounds.maxX
        MissileDisplayPose.UPRIGHT_Y -> -kind.sourceBounds.minY
        MissileDisplayPose.TOMAHAWK -> kind.sourceBounds.maxZ
    }

    fun transform(kind: MissileDisplayKind, metadata: Int, x: Float, y: Float, z: Float): MissileDisplayPoint {
        val axis = axisPoint(kind, x, y, z)
        val grounded = MissileDisplayPoint(axis.x, axis.y + groundOffset(kind), axis.z)
        val (cos, sin) = when (metadata and 3) {
            0 -> 1f to 0f
            1 -> 0f to -1f
            2 -> -1f to 0f
            else -> 0f to 1f
        }
        return MissileDisplayPoint(
            cos * grounded.x + sin * grounded.z,
            grounded.y,
            -sin * grounded.x + cos * grounded.z,
        )
    }

    fun renderBounds(kind: MissileDisplayKind, metadata: Int): MissileDisplayWorldBounds {
        val b = kind.sourceBounds
        val points = listOf(
            transform(kind, metadata, b.minX, b.minY, b.minZ),
            transform(kind, metadata, b.minX, b.minY, b.maxZ),
            transform(kind, metadata, b.minX, b.maxY, b.minZ),
            transform(kind, metadata, b.minX, b.maxY, b.maxZ),
            transform(kind, metadata, b.maxX, b.minY, b.minZ),
            transform(kind, metadata, b.maxX, b.minY, b.maxZ),
            transform(kind, metadata, b.maxX, b.maxY, b.minZ),
            transform(kind, metadata, b.maxX, b.maxY, b.maxZ),
        )
        return MissileDisplayWorldBounds(
            points.minBy { it.x }!!.x.toDouble() + 0.5, points.minBy { it.y }!!.y.toDouble(), points.minBy { it.z }!!.z.toDouble() + 0.5,
            points.maxBy { it.x }!!.x.toDouble() + 0.5, points.maxBy { it.y }!!.y.toDouble(), points.maxBy { it.z }!!.z.toDouble() + 0.5,
        )
    }
}
