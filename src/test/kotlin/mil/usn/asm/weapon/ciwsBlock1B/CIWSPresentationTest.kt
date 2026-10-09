package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.modelLoader.MqoParser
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
}
