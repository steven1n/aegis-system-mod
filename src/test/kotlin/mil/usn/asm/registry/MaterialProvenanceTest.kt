package mil.usn.asm.registry

import mil.usn.asm.block.hitbox.BigBlockContainer
import mil.usn.asm.cable.BlockCable
import net.minecraft.block.Block
import net.minecraft.block.material.Material
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class MaterialProvenanceTest {
    @Test
    fun `registered block materials match original constructors`() {
        // BO-047: original clean-source constructors, ASM.jar bytecode, and Forge SRG fields.
        // field_151576_e = rock; field_151573_f = iron.
        val originalMaterials = listOf(
            "Clearboard" to Material.iron,
            "Control" to Material.iron,
            "UYK-43" to Material.iron,
            "UYK-44" to Material.iron,
            "OPS20" to Material.rock,
            "OPS24B" to Material.rock,
            "OPS28Block" to Material.rock,
            "SPS49Block" to Material.rock,
            "SPY1D_V5" to Material.rock,
            "SPY1D_V6" to Material.rock,
            "NOLQ2" to Material.rock,
            "NORQ" to Material.rock,
            "ORQ1" to Material.rock,
            "STRBlock" to Material.rock,
            "TACAN" to Material.rock,
            "BMDLBlock" to Material.rock,
            "BMDRBlock" to Material.rock,
            "NoraBlock" to Material.rock,
            "USC-42" to Material.rock,
            "CIWS_Block1B" to Material.rock,
            "HitBoxBlock" to Material.rock,
            "Cable" to Material.iron,
        )
        val registrations = RegistryBlock.blockRegistrations.map { it.registryName to it.block() } +
            ("Cable" to BlockCable)

        assertEquals(21, RegistryBlock.blockRegistrations.size)
        assertEquals(22, registrations.size)
        assertEquals(registrations.size, registrations.map { it.first }.toSet().size)
        assertEquals(originalMaterials.map { it.first }, registrations.map { it.first })
        registrations.zip(originalMaterials).forEach { (actual, expected) ->
            assertSame(expected.second, actual.second.material, actual.first)
        }
        assertEquals(17, registrations.count { it.second.material === Material.rock })
        assertEquals(5, registrations.count { it.second.material === Material.iron })

        val spyCores = registrations.filter { it.first in setOf("SPY1D_V5", "SPY1D_V6") }
        assertEquals(2, spyCores.size)
        spyCores.forEach { (name, block) ->
            assertTrue(block.javaClass.superclass === BigBlockContainer::class.java, name)
        }

        val hitBox = registrations.single { it.first == "HitBoxBlock" }.second
        assertNull(hitBox.creativeTabToDisplayOn)
        val textureName = Block::class.java.getDeclaredField("textureName").apply { isAccessible = true }
        assertEquals("minecraft:iron_block", textureName.get(hitBox))
    }
}
