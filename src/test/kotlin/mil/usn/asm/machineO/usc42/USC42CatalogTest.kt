package mil.usn.asm.machineO.usc42

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.registry.RegistryBlock
import net.minecraft.block.Block
import net.minecraft.block.material.Material
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityLivingBase
import net.minecraft.init.Blocks
import net.minecraft.item.ItemBlock
import net.minecraft.item.ItemStack
import net.minecraft.profiler.Profiler
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World
import net.minecraft.world.WorldProviderSurface
import net.minecraft.world.WorldSettings
import net.minecraft.world.WorldType
import net.minecraft.world.chunk.IChunkProvider
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.Random

class USC42CatalogTest {
    @Test fun `canonical registered source device has original flat block presentation`() {
        val entry = RegistryBlock.blockRegistrations.single { it.registryName == "USC-42" }
        assertEquals("TileUSC42", entry.tileRegistryName)
        assertSame(BlockUSC42, entry.block())
        assertSame(TileUSC42::class.java, entry.tileClass)
        assertSame(Material.rock, BlockUSC42.material)
        assertSame(AegisSystemMod.ASMTabs, BlockUSC42.creativeTabToDisplayOn)
        assertEquals("tile.USC-42", BlockUSC42.unlocalizedName)
        assertEquals("asm:usc_42", Block::class.java.getDeclaredField("textureName").apply { isAccessible = true }.get(BlockUSC42))
        assertEquals(-1, BlockUSC42.renderType)
        assertFalse(BlockUSC42.isOpaqueCube())
        assertFalse(BlockUSC42.renderAsNormalBlock())
        assertEquals(setOf(SignalKind.White), BlockUSC42.getConnectableInfo(mil.usn.asm.vector.Vec3I(0, 0, 0)).connectableSignals)
        assertEquals(0, ItemBlock(BlockUSC42).getMetadata(9))
        assertEquals(0, BlockUSC42.damageDropped(9))
        assertEquals(1, BlockUSC42.quantityDropped(Random(1)))
        val world = USCWorld()
        val collision = BlockUSC42.getCollisionBoundingBoxFromPool(world, 4, 70, 6)
        val selection = BlockUSC42.getSelectedBoundingBoxFromPool(world, 4, 70, 6)
        for (bounds in listOf(collision, selection)) {
            assertEquals(4.0, bounds.minX); assertEquals(70.0, bounds.minY); assertEquals(6.0, bounds.minZ)
            assertEquals(5.0, bounds.maxX); assertEquals(71.0, bounds.maxY); assertEquals(7.0, bounds.maxZ)
        }
        val tile = TileUSC42().apply { xCoord = 4; yCoord = 70; zCoord = 6 }
        val render = tile.renderBoundingBox
        assertEquals(3.5, render.minX); assertEquals(70.0, render.minY); assertEquals(5.5, render.minZ)
        assertEquals(5.5, render.maxX); assertEquals(72.0, render.maxY); assertEquals(7.5, render.maxZ)
    }

    @Test fun `original four facings schedule one inherited update after metadata`() {
        val world = USCWorld()
        val placer = object : EntityLivingBase(world) {
            override fun getHeldItem(): ItemStack? = null
            override fun getEquipmentInSlot(slot: Int): ItemStack? = null
            override fun setCurrentItemOrArmor(slot: Int, stack: ItemStack?) = Unit
            override fun getLastActiveItems(): Array<ItemStack?> = arrayOfNulls(5)
        }
        try {
            listOf(180f to 0, 270f to 1, 0f to 2, 90f to 3).forEach { (yaw, facing) ->
                placer.rotationYaw = yaw
                world.events.clear()
                BlockUSC42.onBlockPlacedBy(world, 4, 70, 6, placer, null)
                assertEquals(facing, world.metadata)
                assertEquals(2, world.flags)
                assertSame(BlockUSC42, world.scheduledBlock)
                assertEquals(10, world.delay)
                assertEquals(listOf("metadata", "schedule"), world.events)
            }
        } finally {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    private class USCWorld : World(null, "usc-catalog", WorldProviderSurface(),
        WorldSettings(0L, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT), Profiler()) {
        val events = mutableListOf<String>()
        var metadata = 0
        var flags = 0
        var scheduledBlock: Block? = null
        var delay = 0
        override fun setBlockMetadataWithNotify(x: Int, y: Int, z: Int, metadata: Int, flags: Int): Boolean {
            events += "metadata"; this.metadata = metadata; this.flags = flags; return true
        }
        override fun scheduleBlockUpdate(x: Int, y: Int, z: Int, block: Block, delay: Int) {
            events += "schedule"; scheduledBlock = block; this.delay = delay
        }
        override fun getBlock(x: Int, y: Int, z: Int): Block = Blocks.air
        override fun getBlockMetadata(x: Int, y: Int, z: Int): Int = metadata
        override fun getTileEntity(x: Int, y: Int, z: Int): TileEntity? = null
        override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
        override fun getEntityByID(id: Int): Entity? = null
        override fun func_152379_p(): Int = 0
    }
}
