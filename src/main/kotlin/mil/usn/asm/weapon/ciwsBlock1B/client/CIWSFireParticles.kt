package mil.usn.asm.weapon.ciwsBlock1B.client

import cpw.mods.fml.common.eventhandler.SubscribeEvent
import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.hooks.RegisterIconsEvent
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import net.minecraft.client.Minecraft
import net.minecraft.client.particle.EntityAuraFX
import net.minecraft.client.particle.EntityExplodeFX
import net.minecraft.client.particle.EntityFX
import net.minecraft.client.renderer.texture.TextureManager
import net.minecraft.client.renderer.Tessellator
import net.minecraft.util.IIcon
import net.minecraft.util.ResourceLocation
import net.minecraft.world.World
import org.lwjgl.opengl.GL11
import kotlin.math.cos
import kotlin.math.sin

/** CIWS muzzle effects only. The four fire icons are owned by the existing block-atlas hook. */
@SideOnly(Side.CLIENT)
object CIWSFireParticles {
    private var fireIcons: Array<IIcon>? = null

    @SubscribeEvent
    fun registerIcons(event: RegisterIconsEvent) {
        if (event.textureType == 0) fireIcons = Array(4) { event.registerIcon("asm:fire$it") }
    }

    fun fire(tile: TileCIWSBlock1B) {
        val world = tile.worldObj ?: return
        val mc = Minecraft.getMinecraft()
        if (!world.isRemote || mc.theWorld !== world) return
        val view = mc.renderViewEntity ?: return
        val pitch = Math.toRadians(tile.angPitch)
        val yaw = Math.toRadians(tile.angYaw)
        val horizontal = cos(pitch)
        val vx = horizontal * cos(yaw)
        val vy = sin(pitch)
        val vz = horizontal * sin(yaw)
        val x = tile.xCoord + 0.5 + vx * 2.5
        val y = tile.yCoord + tile.gunHeight + vy * 2.5
        val z = tile.zCoord + 0.5 + vz * 2.5
        val renderer = mc.effectRenderer
        fun emit(effect: () -> EntityFX) {
            // Original CustomParticle.spawnParticle evaluates this independently
            // for every call, including rejected calls and their world RNG draw.
            var density = mc.gameSettings.particleSetting
            if (density == 1 && world.rand.nextInt(3) == 0) density = 2
            if (view.getDistanceSq(x, y, z) <= 150.0 * 150.0 && density <= 1)
                renderer.addEffect(effect())
        }
        var mx = vx * 6.25
        var my = vy * 6.25
        var mz = vz * 6.25
        // Source TileCIWSBlock1B.fire: one group of four, then twenty groups of five.
        emit { WhiteFlash(world, x, y, z, mx * .04, my * .04, mz * .04) }
        emit { Smoke(world, x, y, z, mx * .07, my * .07, mz * .07, .85, mc.textureManager) }
        emit { DarkSmoke(world, x, y, z, mx * .1, my * .1, mz * .1) }
        emit { Smoke(world, x, y, z, mx * .12, my * .12, mz * .12, .8, mc.textureManager) }
        mx *= .75; my *= .75; mz *= .75
        repeat(20) {
            emit { Aura(world, x, y, z, mx * .07, my * .07, mz * .07) }
            emit { DarkSmoke(world, x, y, z, mx * .07, my * .07, mz * .07) }
            emit { Aura(world, x, y, z, mx * .08, my * .08, mz * .08) }
            emit { DarkSmoke(world, x, y, z, mx * .09, my * .09, mz * .09) }
            emit { Aura(world, x, y, z, mx * .11, my * .11, mz * .11) }
            mx *= 1.2; my *= 1.2; mz *= 1.2
        }
    }

    private class WhiteFlash(world: World, x: Double, y: Double, z: Double,
                             vx: Double, vy: Double, vz: Double) : EntityExplodeFX(world, x, y, z, vx, vy, vz) {
        init {
            val bright = rand.nextFloat() * .1f + .9f
            particleRed = bright; particleGreen = bright; particleBlue = bright
            particleMaxAge = (64.0 / (rand.nextFloat() * .8 + .2)).toInt() + 2
            particleScale = rand.nextFloat() * 2f + 2.2f
            motionY += rand.nextDouble() * .1 - .113
            motionY += rand.nextDouble() * .3 - .125
            motionX += rand.nextDouble() * .3 - .15
            motionZ += rand.nextDouble() * .3 - .15
        }
        override fun onUpdate() { super.onUpdate(); motionY -= .0025 }
    }

    private class Aura(world: World, x: Double, y: Double, z: Double,
                       vx: Double, vy: Double, vz: Double) : EntityAuraFX(world, x, y, z, vx, vy, vz) {
        init { particleScale *= 4f; motionX /= .02f; motionY /= .02f; motionZ /= .02f }
    }

    private abstract class SourceParticle(world: World, x: Double, y: Double, z: Double,
                                          vx: Double, vy: Double, vz: Double,
                                          dpy: Double) : EntityFX(world, x, y, z, 0.0, 0.0, 0.0) {
        protected var smokeScale = 1f
        protected val deathY = if (y != 0.0) y + dpy else 0.0

        init {
            motionX = motionX * .1f + vx
            motionY = motionY * .1f + vy
            motionZ = motionZ * .1f + vz
            noClip = true
        }

        protected fun ageScale(partialTicks: Float): Float {
            val denominator = particleAge + partialTicks
            return if (denominator <= 0f) 1f else (particleMaxAge / denominator * 32f).coerceIn(0f, 1f)
        }

        override fun getBrightness(partialTicks: Float): Float {
            val factor = if (particleAge * 2f + partialTicks <= 0f) 1f
                else (particleMaxAge / (particleAge * 2f + partialTicks)).coerceIn(0f, 1f)
            return super.getBrightness(partialTicks) * factor + 1f - factor
        }

        protected fun advance() {
            prevPosX = posX; prevPosY = posY; prevPosZ = posZ
            if (particleAge++ >= particleMaxAge) setDead()
            if (deathY != 0.0 && posY > deathY) setDead()
        }
    }

    private class Smoke(world: World, x: Double, y: Double, z: Double,
                        vx: Double, vy: Double, vz: Double, dpy: Double,
                        private val textureManager: TextureManager) : SourceParticle(world, x, y, z, vx, vy, vz, dpy) {
        init {
            particleRed = 1f; particleGreen = 1f; particleBlue = 1f
            particleScale = (rand.nextFloat() + .5f) * 2f
            smokeScale = particleScale
            particleMaxAge = (8.0 / (Math.random() * .8 + .2)).toInt() * 5
        }
        override fun getFXLayer() = 2
        override fun setParticleTextureIndex(index: Int) {
            particleTextureIndexX = index % 16
            particleTextureIndexY = index / 16
        }
        override fun renderParticle(tessellator: Tessellator, partialTicks: Float,
                                    rotationX: Float, rotationXZ: Float, rotationZ: Float,
                                    rotationYZ: Float, rotationXY: Float) {
            particleScale = smokeScale * ageScale(partialTicks)
            isolatedBatch(tessellator, {
                textureManager.bindTexture(ResourceLocation("textures/particle/particles.png"))
            }) {
                super.renderParticle(tessellator, partialTicks, rotationX, rotationXZ, rotationZ, rotationYZ, rotationXY)
            }
        }
        override fun onUpdate() {
            advance()
            setParticleTextureIndex(7 - (particleMaxAge - particleAge) * 8 / particleMaxAge)
            moveEntity(motionX, motionY, motionZ)
            if (posY == prevPosY) { motionX *= 1.1; motionZ *= 1.1 }
            motionY += .005
            if (kotlin.math.abs(motionX) > .01) motionX *= .6
            if (motionY > .3) motionY *= .9
            if (kotlin.math.abs(motionZ) > .01) motionZ *= .6
            if (onGround && particleMaxAge > 5) particleAge = 5
        }
    }

    private class DarkSmoke(world: World, x: Double, y: Double, z: Double,
                            vx: Double, vy: Double, vz: Double) : SourceParticle(world, x, y, z, vx, vy, vz, 0.0) {
        init {
            val color = rand.nextFloat() * .3f + .25f
            particleRed = color; particleGreen = color; particleBlue = color
            particleScale = rand.nextFloat() * 2f
            smokeScale = particleScale
            particleMaxAge = (8.0 / (Math.random() * .8 + .2)).toInt() * 5
        }
        override fun getFXLayer() = 1
        override fun getBrightnessForRender(partialTicks: Float): Int {
            val factor = if (particleAge * 2f + partialTicks <= 0f) 1f
                else (particleMaxAge / (particleAge * 2f + partialTicks)).coerceIn(0f, 1f)
            particleAlpha = factor * .2f
            val brightness = factor * .2f
            val packed = super.getBrightnessForRender(partialTicks)
            val sky = packed and 120
            val block = packed shr 14 and 120
            return (minOf(85, ((sky + (brightness * 5f * 16f).toInt()) * .5f).toInt()) or block) shl 7
        }
        override fun onUpdate() {
            advance()
            moveEntity(motionX, motionY, motionZ)
            motionY += .005
            if (kotlin.math.abs(motionX) > .01) motionX *= .8
            if (motionY > .2) motionY *= .9
            if (kotlin.math.abs(motionZ) > .01) motionZ *= .8
            if (onGround && particleMaxAge > 5) particleAge = 5
        }
        override fun renderParticle(tessellator: Tessellator, partialTicks: Float,
                                    rotationX: Float, rotationXZ: Float, rotationZ: Float,
                                    rotationYZ: Float, rotationXY: Float) {
            val icon = fireIcons?.getOrNull(rand.nextInt(4)) ?: return
            particleScale = smokeScale * ageScale(partialTicks) * 3f * 1.5f
            setParticleIcon(icon)
            isolatedBatch(tessellator) {
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE)
                super.renderParticle(tessellator, partialTicks, rotationX, rotationXZ, rotationZ, rotationYZ, rotationXY)
            }
        }
    }

    /**
     * EffectRenderer keeps one quad batch open for a whole particle layer. Isolate
     * source particles that bind a different atlas or change blending, and always
     * leave the caller's layer with exactly one active batch, even on exceptions.
     */
    private fun isolatedBatch(
        tessellator: Tessellator,
        bindTexture: (() -> Unit)? = null,
        emit: () -> Unit,
    ) {
        var callerBatchNeedsRestart = false
        var ownBatchOpen = false
        var attributesPushed = false
        var failure: Throwable? = null

        fun cleanup(action: () -> Unit) {
            try {
                action()
            } catch (cleanupFailure: Throwable) {
                val original = failure
                if (original == null) failure = cleanupFailure
                else if (original !== cleanupFailure) original.addSuppressed(cleanupFailure)
            }
        }

        try {
            // Tessellator.draw clears isDrawing before issuing its GL submission.
            callerBatchNeedsRestart = true
            tessellator.draw()
            GL11.glPushAttrib(GL11.GL_TEXTURE_BIT or GL11.GL_COLOR_BUFFER_BIT)
            attributesPushed = true
            tessellator.startDrawingQuads()
            ownBatchOpen = true
            bindTexture?.invoke()
            emit()
            // Mark closed before draw: Forge's Tessellator clears its state first,
            // including when the subsequent GL submission reports an error.
            ownBatchOpen = false
            tessellator.draw()
        } catch (throwable: Throwable) {
            failure = throwable
        } finally {
            if (ownBatchOpen) {
                ownBatchOpen = false
                cleanup { tessellator.draw() }
            }
            if (attributesPushed) cleanup { GL11.glPopAttrib() }
            if (callerBatchNeedsRestart) cleanup { tessellator.startDrawingQuads() }
        }

        failure?.let { throw it }
    }
}
