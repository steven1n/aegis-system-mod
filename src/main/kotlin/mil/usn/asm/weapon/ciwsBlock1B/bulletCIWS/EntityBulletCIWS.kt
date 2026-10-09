package mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS

import mil.usn.asm.weapon.ciwsBlock1B.CIWSChunkTickets
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.monster.EntityEnderman
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.DamageSource
import net.minecraft.util.MovingObjectPosition
import net.minecraft.util.Vec3
import net.minecraft.world.World
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Original CIWS swept projectile with explicit server ticket admission and authoritative impact. */
class EntityBulletCIWS(world: World) : Entity(world) {
    var shootingCIWS: TileCIWSBlock1B? = null
        private set
    private var power = 0.5
    private var age = 0
    private var limit = 40
    private var localRetired = false

    init {
        renderDistanceWeight = 10.0
        setSize(0.02f, 0.02f)
        noClip = true
    }

    constructor(world: World, shooter: TileCIWSBlock1B, pitch: Double, yaw: Double,
                speed: Double, interceptLimit: Int) : this(world) {
        require(shooter.worldObj === world && pitch.isFinite() && yaw.isFinite() && speed.isFinite())
        renderDistanceWeight = 4.0
        shootingCIWS = shooter
        val pitchRadians = Math.toRadians(pitch) + rand.nextDouble() * 0.003 - 0.0015
        val yawRadians = Math.toRadians(yaw) + rand.nextDouble() * 0.003 - 0.015
        setLocationAndAngles(shooter.xCoord + 0.5, shooter.yCoord + shooter.gunHeight,
            shooter.zCoord + 0.5, yawRadians.toFloat(), pitchRadians.toFloat())
        yOffset = 0.0f
        val horizontal = cos(pitchRadians)
        motionX = horizontal * cos(yawRadians)
        motionY = sin(pitchRadians)
        motionZ = horizontal * sin(yawRadians)
        val length = sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ)
        motionX = motionX / length * speed
        motionY = motionY / length * speed
        motionZ = motionZ / length * speed
        rotationYaw = Math.toDegrees(atan2(motionX, motionZ)).toFloat()
        prevRotationYaw = rotationYaw
        rotationPitch = Math.toDegrees(atan2(motionY, sqrt(motionX * motionX + motionZ * motionZ))).toFloat()
        prevRotationPitch = rotationPitch
        limit = interceptLimit + 3
    }

    override fun entityInit() {
        dataWatcher.addObject(6, 10.0f)
        // Ticket request waits until the firing constructor has positioned the muzzle.
    }

    fun firstUpdate(num: Int) {
        val oldX = motionX
        val oldY = motionY
        val oldZ = motionZ
        val factor = firstStepFactor(num)
        motionX *= factor
        motionY *= factor
        motionZ *= factor
        try {
            onUpdate()
        } catch (failure: Throwable) {
            setDead()
            throw failure
        } finally {
            motionX = oldX
            motionY = oldY
            motionZ = oldZ
        }
    }

    override fun onUpdate() {
        if (isDead) return
        if (worldObj.isRemote) {
            super.onUpdate()
            setPosition(posX + motionX, posY + motionY, posZ + motionZ)
            return
        }
        if (!CIWSChunkTickets.admitStep(this)) { setDead(); return }
        super.onUpdate()
        if (prevRotationPitch == 0f && prevRotationYaw == 0f) orientFromMotion()
        val start = Vec3.createVectorHelper(posX, posY, posZ)
        val fullEnd = Vec3.createVectorHelper(posX + motionX, posY + motionY, posZ + motionZ)
        var hit = worldObj.rayTraceBlocks(start, fullEnd)
        val end = hit?.hitVec ?: fullEnd
        @Suppress("UNCHECKED_CAST")
        val entities = worldObj.getEntitiesWithinAABBExcludingEntity(this,
            boundingBox.addCoord(motionX, motionY, motionZ).expand(1.0, 1.0, 1.0)) as List<Entity>
        var closest = 0.0
        for (entity in entities) {
            if (!entity.canBeCollidedWith()) continue
            val intercept = entity.boundingBox.expand(0.2, 0.2, 0.2).calculateIntercept(start, end) ?: continue
            val distance = start.distanceTo(intercept.hitVec)
            if (distance < closest || closest == 0.0) {
                hit = MovingObjectPosition(entity)
                closest = distance
            }
        }
        val hitEntity = hit?.entityHit
        if (hitEntity is EntityPlayer && hitEntity.capabilities.disableDamage) hit = null
        if (hit != null) {
            val entity = hit.entityHit
            if (entity == null) {
                val impact = hit.hitVec
                if (!CIWSChunkTickets.admitImpact(this, impact.xCoord, impact.yCoord, impact.zCoord)) {
                    setDead(); return
                }
                setPosition(impact.xCoord, impact.yCoord, impact.zCoord)
                explode()
                setDead()
                return
            }
            if (entity !is EntityEnderman && entity !is EntityBulletCIWS) {
                val impact = hit.hitVec
                if (!CIWSChunkTickets.admitImpact(this, impact.xCoord, impact.yCoord, impact.zCoord)) {
                    setDead(); return
                }
                setPosition(impact.xCoord - motionX * 0.01, impact.yCoord - motionY * 0.01,
                    impact.zCoord - motionZ * 0.01)
                val speed = net.minecraft.util.MathHelper.sqrt_double(motionX * motionX + motionY * motionY + motionZ * motionZ)
                val base = ceil(speed.toDouble() * power).toInt()
                val damage = base + rand.nextInt(base / 2 + 2)
                val shooter = shootingCIWS
                val source = if (shooter == null) DamageSource.causeThrownDamage(this, this)
                    else DamageSourceBulletCIWS(this, shooter)
                if (entity.attackEntityFrom(source, damage.toFloat()) && entity is EntityLivingBase)
                    entity.arrowCountInEntity = entity.arrowCountInEntity + 1
                explode()
                setDead()
                return
            }
        }
        if (isCollidedHorizontally) {
            if (!CIWSChunkTickets.admitImpact(this, posX, posY, posZ)) { setDead(); return }
            explode()
            setDead()
            return
        }
        moveEntity(motionX, motionY, motionZ)
        orientFromMotion()
        while (rotationPitch - prevRotationPitch < -180f) prevRotationPitch -= 360f
        while (rotationPitch - prevRotationPitch >= 180f) prevRotationPitch += 360f
        while (rotationYaw - prevRotationYaw < -180f) prevRotationYaw -= 360f
        while (rotationYaw - prevRotationYaw >= 180f) prevRotationYaw += 360f
        rotationPitch = prevRotationPitch + (rotationPitch - prevRotationPitch) * 0.2f
        rotationYaw = prevRotationYaw + (rotationYaw - prevRotationYaw) * 0.2f
        if (isInWater) repeat(4) {
            worldObj.spawnParticle("bubble", posX - motionX * 0.25, posY - motionY * 0.25,
                posZ - motionZ * 0.25, motionX, motionY, motionZ)
        }
        if (isWet) extinguish()
        age++
        if (age >= limit) setDead() // Original expiry does not explode.
    }

    private fun orientFromMotion() {
        val horizontal = net.minecraft.util.MathHelper.sqrt_double(motionX * motionX + motionZ * motionZ)
        rotationYaw = Math.toDegrees(atan2(motionX, motionZ)).toFloat()
        rotationPitch = Math.toDegrees(atan2(motionY, horizontal.toDouble())).toFloat()
    }

    private fun explode() {
        if (!worldObj.isRemote) worldObj.createExplosion(this, posX, posY, posZ, 0.25f, true)
    }

    override fun setDead() {
        if (!localRetired && !worldObj.isRemote) CIWSChunkTickets.releaseActive(this)
        super.setDead()
    }

    fun localOnlyRetire() {
        localRetired = true
        clearOwnerReferences()
        super.setDead()
    }

    fun clearOwnerReferences() { shootingCIWS = null }

    override fun writeEntityToNBT(tag: NBTTagCompound) { tag.setDouble("power", power) }
    override fun readEntityFromNBT(tag: NBTTagCompound) {
        if (tag.hasKey("power", 2)) power = tag.getDouble("power")
    }

    override fun canTriggerWalking() = false
    override fun getShadowSize() = 0.0f
    override fun canAttackWithItem() = false

    override fun attackEntityFrom(source: DamageSource, amount: Float): Boolean {
        val remaining = (dataWatcher.getWatchableObjectFloat(6) - amount).coerceIn(0.0f, 10.0f)
        dataWatcher.updateObject(6, remaining)
        if (remaining <= 0.0f) setDead()
        return true
    }

    companion object {
        internal fun firstStepFactor(num: Int): Double = (1.0 / 3.0) * num
    }
}
