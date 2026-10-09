package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.modelLoader.MqoParser
import net.minecraft.client.particle.EntityFX
import net.minecraft.client.renderer.texture.TextureManager
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSPresentationTest {
    @Test fun `platform and bullet assets contain original render groups and fire icons`() {
        fun resource(path: String): ByteArray = javaClass.classLoader.getResourceAsStream("assets/asm/$path")!!.use { it.readBytes() }
        val platform = MqoParser.parse(resource("models/ciws_block1b.mqo"))
        val bullet = MqoParser.parse(resource("models/ciws_20_102mmap.mqo"))
        (0..3).forEach { assertTrue(platform.containsPart("obj$it")) }
        assertTrue(bullet.containsPart("obj1"))
        (0..3).forEach { assertTrue(resource("textures/blocks/fire$it.png").isNotEmpty()) }
        assertTrue(resource("textures/blocks/ciws_block1b.png").isNotEmpty())
    }

    @Test fun `layer two smoke overrides texture index setter and writes both atlas coordinates`() {
        val smoke = newSmoke()
        assertEquals(2, smoke.fxLayer)
        EntityFX::class.java.getMethod("setParticleTextureIndex", Int::class.javaPrimitiveType)
            .invoke(smoke, 23)
        assertEquals(7, textureIndex(smoke, "particleTextureIndexX"))
        assertEquals(1, textureIndex(smoke, "particleTextureIndexY"))
    }

    @Test fun `layer two smoke update advances age and selects its original texture frame`() {
        val smoke = newSmoke()
        setParticleField(smoke, "particleMaxAge", 16)
        smoke.onUpdate()
        assertEquals(1, textureIndex(smoke, "particleAge"))
        assertEquals(0, textureIndex(smoke, "particleTextureIndexX"))
        assertEquals(0, textureIndex(smoke, "particleTextureIndexY"))
    }

    private fun newSmoke(): EntityFX {
        val unsafeClass = Class.forName("sun.misc.Unsafe")
        val unsafeField = unsafeClass.getDeclaredField("theUnsafe").apply { isAccessible = true }
        val textureManager = unsafeClass.getMethod("allocateInstance", Class::class.java)
            .invoke(unsafeField.get(null), TextureManager::class.java) as TextureManager
        val smokeClass = Class.forName("mil.usn.asm.weapon.ciwsBlock1B.client.CIWSFireParticles\$Smoke")
        val constructor = smokeClass.declaredConstructors.single().apply { isAccessible = true }
        return constructor.newInstance(UYQTestWorld(remote = true), .5, 64.0, .5,
            0.0, 0.0, 0.0, .85, textureManager) as EntityFX
    }

    private fun textureIndex(smoke: EntityFX, fieldName: String): Int =
        EntityFX::class.java.getDeclaredField(fieldName).apply { isAccessible = true }.getInt(smoke)

    private fun setParticleField(smoke: EntityFX, fieldName: String, value: Int) {
        EntityFX::class.java.getDeclaredField(fieldName).apply { isAccessible = true }.setInt(smoke, value)
    }
}
