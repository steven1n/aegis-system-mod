package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.ASMConfigCore
import mil.usn.asm.block.seat.EntitySeat
import mil.usn.asm.toolStruct.WeaponEntity
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS
import mil.usn.asm.weapon.otoM127mm.bullet127.EntityBullet127mm
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityHanging
import net.minecraft.entity.item.EntityItem
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.Vec3
import net.minecraft.world.World
import kotlin.math.atan2
import kotlin.math.sqrt

/** The CIWS-local EntityRadar.autoWeaponRadar/Internal path over loaded entities. */
internal object CIWSTargeting {
    data class Solution(val target: Entity?, val time: Int, val yaw: Double, val pitch: Double)

    fun select(tile: TileCIWSBlock1B, retained: Entity?, refresh: Boolean): Solution {
        val world = tile.worldObj ?: return empty()
        var candidate = if (!refresh && retained != null && retained.worldObj === world && !retained.isDead)
            interceptFor(tile, retained) else null
        if (candidate == null) {
            var highestRisk = Double.NEGATIVE_INFINITY
            @Suppress("UNCHECKED_CAST")
            for (entity in world.loadedEntityList.toList().filterIsInstance<Entity>()) {
                if (!eligible(entity)) continue
                val result = interceptFor(tile, entity) ?: continue
                val risk = risk(tile, entity)
                if (risk > highestRisk) {
                    highestRisk = risk
                    candidate = result
                }
            }
        }
        return candidate ?: empty()
    }

    internal fun eligible(entity: Entity): Boolean {
        if (entity.isDead || entity is EntityItem || entity is EntityHanging || entity is EntityBulletCIWS ||
            entity is EntityBullet127mm || entity is EntitySeat ||
            entity is EntityPlayer && entity.capabilities.isFlying) return false
        val wrapped = WeaponEntity(entity)
        return wrapped.canAttackWithItem() && !ASMConfigCore.noneLookType.contains(wrapped.entityString)
    }

    private fun interceptFor(tile: TileCIWSBlock1B, entity: Entity): Solution? {
        val world = tile.worldObj ?: return null
        if (entity.worldObj !== world || entity.isDead) return null
        val ox = tile.xCoord + 0.5
        val oy = tile.yCoord + tile.gunHeight
        val oz = tile.zCoord + 0.5
        val midpoint = entity.posY + entity.height / 2.0
        val upper = entity.posY + entity.height * 5.0 / 6.0
        val targetY = when {
            clearLOS(world, ox, oy, oz, entity.posX, midpoint, entity.posZ) -> midpoint
            clearLOS(world, ox, oy, oz, entity.posX, upper, entity.posZ) -> upper
            else -> return null
        }
        var dx = entity.posX - ox
        var dy = targetY - oy
        var dz = entity.posZ - oz
        val relativeYaw = CIWSRotationState.metadataYaw(tile.getBlockMetadata())
        for (time in 0 until 27) {
            if (dx * dx + dy * dy + dz * dz <= (55.0 * time) * (55.0 * time)) {
                val pitch = Math.toDegrees(atan2(dy, sqrt(dx * dx + dz * dz)))
                val yaw = Math.toDegrees(atan2(dz, dx))
                val yawFromBase = wrap(yaw - relativeYaw)
                if (pitch in -25.0..85.0 && yawFromBase in -150.0..150.0)
                    return Solution(entity, time + 1, yaw, pitch)
            }
            dx += entity.posX - entity.prevPosX
            dy += entity.posY - entity.prevPosY
            dz += entity.posZ - entity.prevPosZ
        }
        return null
    }

    private fun clearLOS(world: World, x0: Double, y0: Double, z0: Double,
                         x1: Double, y1: Double, z1: Double): Boolean {
        if (!arrayOf(x0, y0, z0, x1, y1, z1).all(Double::isFinite)) return false
        // Mirror World.func_147447_a's bounded voxel DDA before its getBlock calls.
        // The original trace visits at most 201 block cells; no rectangular long-range scan.
        var x = x0
        var y = y0
        var z = z0
        var bx = kotlin.math.floor(x).toInt()
        var by = kotlin.math.floor(y).toInt()
        var bz = kotlin.math.floor(z).toInt()
        val endX = kotlin.math.floor(x1).toInt()
        val endY = kotlin.math.floor(y1).toInt()
        val endZ = kotlin.math.floor(z1).toInt()
        for (step in 0..200) {
            if (!world.chunkProvider.chunkExists(bx shr 4, bz shr 4)) return false
            if (bx == endX && by == endY && bz == endZ) break
            val dx = x1 - x
            val dy = y1 - y
            val dz = z1 - z
            val tx = if (endX > bx && dx != 0.0) (bx + 1.0 - x) / dx
                else if (endX < bx && dx != 0.0) (bx.toDouble() - x) / dx else Double.POSITIVE_INFINITY
            val ty = if (endY > by && dy != 0.0) (by + 1.0 - y) / dy
                else if (endY < by && dy != 0.0) (by.toDouble() - y) / dy else Double.POSITIVE_INFINITY
            val tz = if (endZ > bz && dz != 0.0) (bz + 1.0 - z) / dz
                else if (endZ < bz && dz != 0.0) (bz.toDouble() - z) / dz else Double.POSITIVE_INFINITY
            val axis = if (tx < ty && tx < tz) 0 else if (ty < tz) 1 else 2
            val fraction = when (axis) { 0 -> tx; 1 -> ty; else -> tz }
            if (!fraction.isFinite()) break
            x += dx * fraction
            y += dy * fraction
            z += dz * fraction
            bx = kotlin.math.floor(x).toInt()
            by = kotlin.math.floor(y).toInt()
            bz = kotlin.math.floor(z).toInt()
            // Vanilla selects the preceding voxel when crossing a negative face.
            if (axis == 0 && dx < 0) bx--
            if (axis == 1 && dy < 0) by--
            if (axis == 2 && dz < 0) bz--
        }
        return world.rayTraceBlocks(Vec3.createVectorHelper(x0, y0, z0), Vec3.createVectorHelper(x1, y1, z1)) == null
    }

    internal fun risk(tile: TileCIWSBlock1B, entity: Entity): Double {
        val x = tile.xCoord.toDouble()
        val y = tile.yCoord.toDouble()
        val z = tile.zCoord.toDouble()
        val oldDistance = sqrt(square(entity.lastTickPosX - x) + square(entity.lastTickPosY - y) + square(entity.lastTickPosZ - z))
        val dx = entity.posX - x
        val dy = entity.posY - y
        val dz = entity.posZ - z
        val distance = sqrt(square(dx) + square(dy) + square(dz))
        val yaw = Math.toDegrees(atan2(dz, dx))
        val pitch = Math.toDegrees(atan2(dy, sqrt(square(dx) + square(dz))))
        return -distance + (oldDistance - distance) * 100.0 -
            sqrt(square(yaw - tile.angYaw) + square(pitch - tile.angPitch)) * 0.1 + 100.0
    }

    private fun square(value: Double) = value * value
    private fun wrap(angle: Double): Double {
        var result = angle % 360.0
        if (result > 180.0) result -= 360.0
        if (result < -180.0) result += 360.0
        return result
    }
    private fun empty() = Solution(null, 0, 0.0, 0.0)
}
