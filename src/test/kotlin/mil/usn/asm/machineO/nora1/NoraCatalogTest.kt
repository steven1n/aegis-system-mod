package mil.usn.asm.machineO.nora1

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.machineI.uyk44.TileUYK44SatelliteTR
import mil.usn.asm.registry.RegistryBlock
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.Block
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityLivingBase
import net.minecraft.init.Blocks
import net.minecraft.item.ItemBlock
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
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

class NoraCatalogTest {
    @Test
    fun `canonical block has original identity icon bounds and physical White signal`() {
        val entry = RegistryBlock.blockRegistrations.single { it.registryName == "NoraBlock" }
        assertEquals("Tile_Nora", entry.tileRegistryName)
        assertSame(TileNORA::class.java, entry.tileClass)
        assertSame(BlockNORA, entry.block())
        assertSame(AegisSystemMod.ASMTabs, BlockNORA.creativeTabToDisplayOn)
        assertEquals("asm:nora_1", Block::class.java.getDeclaredField("textureName").apply { isAccessible = true }.get(BlockNORA))
        assertEquals(setOf(SignalKind.White), BlockNORA.getConnectableInfo(Vec3I(0, 0, 0)).connectableSignals)
        assertEquals(setOf(SignalKind.Gray, SignalKind.White), TileUYK44SatelliteTR().info.connectableSignals)
        assertTrue(BlockNORA.isOpaqueCube().not())
        assertFalse(BlockNORA.renderAsNormalBlock())
        assertEquals(-1, BlockNORA.renderType)
        assertEquals(0, ItemBlock(BlockNORA).getMetadata(9))
        assertEquals(0, BlockNORA.damageDropped(9))
        assertEquals(1, BlockNORA.quantityDropped(Random(1)))

        val world = NoraWorld()
        val collision = BlockNORA.getCollisionBoundingBoxFromPool(world, 4, 70, 6)
        val selection = BlockNORA.getSelectedBoundingBoxFromPool(world, 4, 70, 6)
        listOf(collision, selection).forEach {
            assertEquals(4.0, it.minX); assertEquals(70.0, it.minY); assertEquals(6.0, it.minZ)
            assertEquals(5.0, it.maxX); assertEquals(71.0, it.maxY); assertEquals(7.0, it.maxZ)
        }
        val tile = TileNORA().apply { xCoord = 4; yCoord = 70; zCoord = 6 }
        val render = tile.renderBoundingBox
        assertEquals(3.5, render.minX); assertEquals(70.0, render.minY); assertEquals(5.5, render.minZ)
        assertEquals(5.5, render.maxX); assertEquals(72.1, render.maxY); assertEquals(7.5, render.maxZ)
    }

    @Test
    fun `placement performs facing metadata then one inherited schedule then dirty notification`() {
        val world = NoraWorld()
        val placer = object : EntityLivingBase(world) {
            override fun getHeldItem(): ItemStack? = null
            override fun getEquipmentInSlot(slot: Int): ItemStack? = null
            override fun setCurrentItemOrArmor(slot: Int, stack: ItemStack?) = Unit
            override fun getLastActiveItems(): Array<ItemStack?> = arrayOfNulls(5)
        }
        listOf(180f to 0, 270f to 1, 0f to 2, 90f to 3).forEach { (yaw, facing) ->
            placer.rotationYaw = yaw
            world.events.clear()
            BlockNORA.onBlockPlacedBy(world, 4, 70, 6, placer, null)
            assertEquals(facing, world.metadata)
            assertEquals(2, world.flags)
            assertSame(BlockNORA, world.scheduledBlock)
            assertEquals(10, world.delay)
            assertEquals(listOf("metadata", "schedule"), world.events)
        }
        assertFalse(BlockNORA::class.java.declaredMethods.any { it.name in setOf("breakBlock", "updateTick") })
        assertTrue(TileNORA().canUpdate())
    }

    @Test
    fun `vanilla S35 is structural and original dormant state is not persisted`() {
        TileEntity.addMapping(TileNORA::class.java, "Tile_Nora")
        val tile = TileNORA().apply { xCoord = 5; yCoord = 64; zCoord = 7 }
        val packet = tile.descriptionPacket as S35PacketUpdateTileEntity
        assertEquals(1, packet.func_148853_f())
        val compound = packet.func_148857_g()
        assertEquals(5, compound.getInteger("x"))
        assertEquals(64, compound.getInteger("y"))
        assertEquals(7, compound.getInteger("z"))
        assertFalse(compound.hasKey("enabled"))
        assertFalse(compound.hasKey("mode"))
        assertEquals(setOf("id", "x", "y", "z"), compound.func_150296_c().map { it.toString() }.toSet())
        assertTrue(TileNORA::class.java.declaredFields.any { it.name == "enabled" && java.lang.reflect.Modifier.isPrivate(it.modifiers) })
        assertFalse(TileNORA::class.java.declaredMethods.any { it.name in setOf("readFromNBT", "writeToNBT") })

        val client = TileNORA()
        client.onDataPacket(null, packet)
        assertEquals(5, client.xCoord)
        assertThrows(NullPointerException::class.java) { client.onDataPacket(null, null) }
        assertNotNull(BlockNORA.createNewTileEntity(NoraWorld(), 0))
    }

    private class NoraWorld : World(null, "nora-catalog", WorldProviderSurface(),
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
