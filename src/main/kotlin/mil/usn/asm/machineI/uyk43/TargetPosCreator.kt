package mil.usn.asm.machineI.uyk43

import mil.usn.asm.radarEntity.server.ServerRadarEntityData
import mil.usn.asm.toolStruct.math.Coefficients
import mil.usn.asm.toolStruct.diagnostics.NanBlocker
import kotlin.math.abs
import mil.usn.asm.vector.Vec3D

class TargetPosCreator private constructor(
    private val posX: Double,
    private val posZ: Double,
    private val missilePos: Vec3D,
    val age: Int,
    val nan: NanBlocker,
    private val coefficientsOfY: Coefficients,
    private val coefficientsOnXZ: Coefficients?,
    private val moviesStatus: Movies,
    private val speedXZ: Double
) {
    fun distanceAt(elapsedTime: Int): Vec3D = distanceAt(elapsedTime.toDouble())

    fun distanceAt(elapsedTime: Double): Vec3D {
        var distanceX = 0.0
        var distanceY = 0.0
        var distanceZ = 0.0

        when (moviesStatus) {
            Movies.NotMoving -> {
                distanceX = posX - missilePos.x
                distanceY = coefficientsOfY.calculate(elapsedTime + age) - missilePos.y
                distanceZ = posZ - missilePos.z
            }
            Movies.MoviesX -> {
                distanceX = posX + speedXZ * elapsedTime - missilePos.x
                distanceY = coefficientsOfY.calculate(elapsedTime + age) - missilePos.y
                distanceZ = coefficientsOnXZ!!.calculate(distanceX + missilePos.x) - missilePos.z
            }
            Movies.MoviesZ -> {
                distanceZ = posZ + speedXZ * elapsedTime - missilePos.z
                distanceY = coefficientsOfY.calculate(elapsedTime + age) - missilePos.y
                distanceX = coefficientsOnXZ!!.calculate(distanceZ + missilePos.z) - missilePos.x
            }
        }

        val vec = Vec3D(distanceX, distanceY, distanceZ)
        return if (!vec.x.isNaN() && !vec.y.isNaN() && !vec.z.isNaN()) {
            vec
        } else {
            val msg = "distance(elapsedTime=$elapsedTime) = $vec"
            nan.nan(msg)
            vec
        }
    }

    companion object {
        operator fun invoke(
            target: ServerRadarEntityData,
            worldTime: Long,
            posX: Double,
            posZ: Double,
            missilePos: Vec3D,
            age: Int,
            nan: NanBlocker
        ): TargetPosCreator? {
            val coeffY = target.getCoefficientsOfNThDegreeFunctionOfY(2, worldTime, age) ?: return null
            
            val xSpeed = target.getXSpeedAverage()
            val zSpeed = target.getZSpeedAverage()
            
            var coefficientsOnXZ: Coefficients? = null
            var speedXZ = 0.0
            val status: Movies
            
            if (xSpeed == 0.0 && zSpeed == 0.0) {
                status = Movies.NotMoving
                speedXZ = Double.NaN
            } else if (abs(zSpeed) < abs(xSpeed)) {
                speedXZ = xSpeed
                coefficientsOnXZ = target.getCoefficientsOfNThDegreeFunctionOfXZ(1)
                status = Movies.MoviesX
            } else {
                speedXZ = zSpeed
                coefficientsOnXZ = target.getCoefficientsOfNThDegreeFunctionOfZX(1)
                status = Movies.MoviesZ
            }
            
            return TargetPosCreator(
                posX, posZ, missilePos, age, nan, 
                coeffY, 
                coefficientsOnXZ, 
                status, speedXZ
            )
        }
    }

    private enum class Movies {
        NotMoving, MoviesX, MoviesZ
    }
}
