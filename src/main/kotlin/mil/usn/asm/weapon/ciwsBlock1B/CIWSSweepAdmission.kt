package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS
import net.minecraft.util.AxisAlignedBB
import net.minecraft.world.ChunkCoordIntPair
import net.minecraft.world.WorldServer
import kotlin.math.floor

/** Finite horizontal cover for the original ray, sweep, inherited water and impact queries. */
internal object CIWSSweepAdmission {
    fun movement(bullet: EntityBulletCIWS, factor: Double = 1.0): Set<ChunkCoordIntPair>? {
        if (!arrayOf(bullet.posX, bullet.posY, bullet.posZ, bullet.motionX, bullet.motionY,
                bullet.motionZ, factor).all(Double::isFinite)) return null
        val box = bullet.boundingBox ?: return null
        if (!arrayOf(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
                bullet.posY + bullet.motionY * factor).all(Double::isFinite)) return null
        val x0 = bullet.posX
        val z0 = bullet.posZ
        val x1 = x0 + bullet.motionX * factor
        val z1 = z0 + bullet.motionZ * factor
        // Swept bullet AABB expands by 1; World entity traversal adds its 2-block radius.
        // The .25 smoking explosion entity envelope reaches 1.5 + 2 blocks from impact.
        return rectangle(minOf(x0, x1) - 3.5, maxOf(x0, x1) + 3.5,
            minOf(z0, z1) - 3.5, maxOf(z0, z1) + 3.5)
    }

    /** Load the impact query envelope before asking World for actual candidates. */
    fun impactBase(bullet: EntityBulletCIWS, hitX: Double, hitY: Double, hitZ: Double): Set<ChunkCoordIntPair>? {
        if (!arrayOf(hitX, hitY, hitZ).all(Double::isFinite)) return null
        val base = movement(bullet, 0.0)?.toMutableSet() ?: return null
        // The explosion's direct block/entity reads must be admitted even when no
        // candidate entity is found by the loaded-only query below.
        base.addAll(rectangle(hitX - 3.5, hitX + 3.5, hitZ - 3.5, hitZ + 3.5) ?: return null)
        if (base.size > 25) return null
        return base
    }

    /** Include every now-loaded candidate's actual box-to-impact density ray envelope. */
    fun impactCandidates(bullet: EntityBulletCIWS, hitX: Double, hitY: Double, hitZ: Double,
                         base: Set<ChunkCoordIntPair>): Set<ChunkCoordIntPair>? {
        val world = bullet.worldObj as? WorldServer ?: return null
        val all = base.toMutableSet()
        val query = AxisAlignedBB.getBoundingBox(hitX - 1.5, hitY - 1.5, hitZ - 1.5,
            hitX + 1.5, hitY + 1.5, hitZ + 1.5)
        val candidates = world.getEntitiesWithinAABBExcludingEntity(bullet, query)
        for (candidate in candidates) {
            val box = (candidate as? net.minecraft.entity.Entity)?.boundingBox ?: continue
            if (!arrayOf(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ)
                    .all(Double::isFinite)) return null
            val cover = rectangle(minOf(hitX, box.minX) - 1.0, maxOf(hitX, box.maxX) + 1.0,
                minOf(hitZ, box.minZ) - 1.0, maxOf(hitZ, box.maxZ) + 1.0) ?: return null
            all.addAll(cover)
            if (all.size > 25) return null
        }
        return all
    }

    private fun rectangle(minX: Double, maxX: Double, minZ: Double, maxZ: Double): Set<ChunkCoordIntPair>? {
        if (!arrayOf(minX, maxX, minZ, maxZ).all(Double::isFinite) ||
            minX < -30_000_000 || maxX > 30_000_000 || minZ < -30_000_000 || maxZ > 30_000_000) return null
        val cx0 = floor(minX).toInt() shr 4
        val cx1 = floor(maxX).toInt() shr 4
        val cz0 = floor(minZ).toInt() shr 4
        val cz1 = floor(maxZ).toInt() shr 4
        if ((cx1.toLong() - cx0 + 1L) * (cz1.toLong() - cz0 + 1L) > 25L) return null
        return buildSet { for (cx in cx0..cx1) for (cz in cz0..cz1) add(ChunkCoordIntPair(cx, cz)) }
    }
}
