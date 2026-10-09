package mil.usn.asm.registry

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.cable.TileCable
import mil.usn.asm.block.hitbox.ItemBigBlock
import mil.usn.asm.block.hitbox.ItemBlockHitBox
import mil.usn.asm.block.hitbox.TileHitBox
import mil.usn.asm.block.hitbox.BlockHitBox
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame

class RegistryBlockTest {
    @Test
    fun `manifest contains the two consoles and all six migrated radars`() {
        assertEquals(
            setOf(
                "UYK-43",
                "UYK-44",
                "OPS20",
                "OPS24B",
                "OPS28Block",
                "SPS49Block",
                "SPY1D_V5",
                "SPY1D_V6", "HitBoxBlock",
                "Clearboard",
                "Control",
                "NOLQ2",
                "NORQ",
                "ORQ1",
                "STRBlock",
                "TACAN",
                "BMDLBlock",
                "BMDRBlock",
                "NoraBlock",
                "USC-42",
                "CIWS_Block1B",
            ),
            RegistryBlock.blockRegistrations.map { it.registryName }.toSet(),
        )
    }

    @Test
    fun `UYQ21 adds only canonical Control and Tile Fire identities`() {
        val entry = RegistryBlock.blockRegistrations.single { it.registryName == "Control" }
        assertEquals("Tile_Fire", entry.tileRegistryName)
        assertSame(mil.usn.asm.machineI.uyq21.BlockUYQ21, entry.block())
        assertSame(mil.usn.asm.machineI.uyq21.TileUYQ21::class.java, entry.tileClass)
        assertEquals(4, RegistryEntity.SEAT_ID)
        assertEquals("Seat", RegistryEntity.SEAT_NAME)
    }

    @Test
    fun `navigation antenna registrations follow the EW trio before hidden HitBox`() {
        val registrations = RegistryBlock.blockRegistrations
        assertEquals(listOf("NOLQ2", "NORQ", "ORQ1", "STRBlock", "TACAN"),
            registrations.map { it.registryName }.filter { it in setOf("NOLQ2", "NORQ", "ORQ1", "STRBlock", "TACAN") })
        assertEquals(listOf("TileSTR", "TileTACAN"),
            registrations.filter { it.registryName in setOf("STRBlock", "TACAN") }.map { it.tileRegistryName })
    }

    @Test
    fun `paired BMD registrations follow TACAN before hidden HitBox`() {
        val registrations = RegistryBlock.blockRegistrations
        assertEquals(listOf("TACAN", "BMDLBlock", "BMDRBlock", "NoraBlock", "USC-42", "CIWS_Block1B", "HitBoxBlock"),
            registrations.takeLast(7).map { it.registryName })
        assertEquals(listOf("TileBMDL", "TileBMDR"),
            registrations.filter { it.registryName in setOf("BMDLBlock", "BMDRBlock") }.map { it.tileRegistryName })
    }

    @Test
    fun `NORA has its canonical tile identity and ordinary block item registration path`() {
        val entry = RegistryBlock.blockRegistrations.single { it.registryName == "NoraBlock" }
        assertEquals("Tile_Nora", entry.tileRegistryName)
        assertSame(mil.usn.asm.machineO.nora1.BlockNORA, entry.block())
        assertSame(mil.usn.asm.machineO.nora1.TileNORA::class.java, entry.tileClass)
        assertEquals("HitBoxBlock", RegistryBlock.blockRegistrations.last().registryName)
    }

    @Test
    fun `passive EW trio follows existing entries in exact original order`() {
        val registrations = RegistryBlock.blockRegistrations
        assertEquals(listOf("NOLQ2", "NORQ", "ORQ1"),
            registrations.map { it.registryName }.filter { it in setOf("NOLQ2", "NORQ", "ORQ1") })
        assertEquals(listOf("TileNOLQ2", "TileNORQ1", "TileORQ1"),
            registrations.filter { it.registryName in setOf("NOLQ2", "NORQ", "ORQ1") }
                .map { it.tileRegistryName })
        assertEquals("HitBoxBlock", registrations.last().registryName)
    }

    @Test
    fun `physical cable has a no arg tile and three metadata kinds`() {
        assertNotNull(TileCable::class.java.getDeclaredConstructor().newInstance())
        assertEquals(3, mil.usn.asm.cable.CableKind.values().size)
    }

    @Test
    fun `spy cores and proxy keep Forge reflection compatible item and tile constructors`() {
        assertNotNull(ItemBigBlock::class.java.getDeclaredConstructor(net.minecraft.block.Block::class.java))
        assertNotNull(ItemBlockHitBox::class.java.getDeclaredConstructor(net.minecraft.block.Block::class.java))
        assertNotNull(TileHitBox::class.java.getDeclaredConstructor().newInstance())
        assertEquals("TileHitBox", RegistryBlock.blockRegistrations.single { it.registryName == "HitBoxBlock" }.tileRegistryName)
    }

    @Test
    fun `block and tile registry names are unique`() {
        val blockNames = RegistryBlock.blockRegistrations.map { it.registryName }
        assertEquals(blockNames.size, blockNames.toSet().size)

        val tileNames = RegistryBlock.blockRegistrations.map { it.tileRegistryName } +
            RegistryBlock.additionalTileRegistrations.map { it.registryName }
        assertEquals(tileNames.size, tileNames.toSet().size)
    }

    @Test
    fun `every registered tile can be restored through a no-arg constructor`() {
        val tileClasses = RegistryBlock.blockRegistrations.map { it.tileClass } +
            RegistryBlock.additionalTileRegistrations.map { it.tileClass }

        tileClasses.forEach { tileClass ->
            assertNotNull(
                tileClass.getDeclaredConstructor(),
                "${tileClass.name} must have a no-arg constructor for NBT loading",
            )
        }
    }

    @Test
    fun `every registered block uses the authoritative creative tab`() {
        RegistryBlock.blockRegistrations.filter { it.registryName != "HitBoxBlock" }.forEach { entry ->
            assertSame(AegisSystemMod.ASMTabs, entry.block().creativeTabToDisplayOn)
        }
        assertNull(BlockHitBox.INSTANCE.creativeTabToDisplayOn)
        val textureName = net.minecraft.block.Block::class.java.getDeclaredField("textureName")
            .apply { isAccessible = true }
            .get(BlockHitBox.INSTANCE) as String
        assertEquals("minecraft:iron_block", textureName)
        assertEquals(-1, BlockHitBox.INSTANCE.renderType)
    }

    @Test
    fun `early rewrite block names have explicit world migration targets`() {
        RegistryBlock.legacyBlockRegistryNames.forEach { legacyName ->
            assertNotNull(RegistryBlock.legacyBlockFor(legacyName))
        }
        assertNull(RegistryBlock.legacyBlockFor("asm:not-a-real-block"))
    }
}
