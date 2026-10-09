package mil.usn.asm.machineI.cicClearBoard

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.ItemBlockCable
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.modelLoader.cardinalBaseAngle
import mil.usn.asm.registry.RegistryBlock
import net.minecraft.block.Block
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.entity.player.InventoryPlayer
import net.minecraft.init.Blocks
import net.minecraft.item.ItemStack
import net.minecraft.item.ItemBlock
import net.minecraft.profiler.Profiler
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World
import net.minecraft.world.WorldProviderSurface
import net.minecraft.world.WorldSettings
import net.minecraft.world.WorldType
import net.minecraft.world.chunk.IChunkProvider
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.test.assertFailsWith
import java.util.Random
import com.mojang.authlib.GameProfile
import java.util.UUID
import sun.misc.Unsafe

class ClearBoardCatalogTest {
    @Test
    fun `canonical block and tile retain original icon and physical Gray signal`() {
        val registration = RegistryBlock.blockRegistrations.single { it.registryName == "Clearboard" }
        assertEquals("TileClearBoard", registration.tileRegistryName)
        assertEquals(TileClearBoard::class.java, registration.tileClass)
        assertEquals(BlockClearBoard, registration.block())
        assertEquals("asm:cic_clearboard", Block::class.java.getDeclaredField("textureName").apply {
            isAccessible = true
        }.get(BlockClearBoard))
        assertEquals(AegisSystemMod.ASMTabs, BlockClearBoard.creativeTabToDisplayOn)
        assertEquals(setOf(SignalKind.Gray), BlockClearBoard.getConnectableInfo(mil.usn.asm.vector.Vec3I(0, 0, 0)).connectableSignals)
        assertEquals(setOf(CableKind.Gray, CableKind.Black), SignalKind.Gray.cables)
        assertFalse(mil.usn.asm.cable.CableDevice::class.java.isAssignableFrom(TileClearBoard::class.java))
    }

    @Test
    fun `placement writes facing and a valid variant before one inherited update request`() {
        val world = ClearBoardWorld()
        val placer = object : EntityLivingBase(world) {
            override fun getHeldItem(): ItemStack? = null
            override fun getEquipmentInSlot(slot: Int): ItemStack? = null
            override fun setCurrentItemOrArmor(slot: Int, stack: ItemStack?) = Unit
            override fun getLastActiveItems(): Array<ItemStack?> = arrayOfNulls(5)
        }
        BlockClearBoard::class.java.getDeclaredField("random").apply { isAccessible = true }
            .get(BlockClearBoard).let { it as Random }.setSeed(12345L)
        val cases = listOf(180f to 0, 270f to 1, 0f to 2, 90f to 3, -90f to 1, 450f to 3)
        val variants = mutableSetOf<Int>()
        repeat(12) {
            cases.forEach { (yaw, expectedFacing) ->
                placer.rotationYaw = yaw
                BlockClearBoard.onBlockPlacedBy(world, 4, 70, 6, placer, null)
                val metadata = world.metadataWrites.last()
                assertEquals(expectedFacing, metadata and 3)
                assertTrue(metadata in 0..11)
                variants += metadata shr 2
            }
        }
        assertEquals(setOf(0, 1, 2), variants)
        assertEquals(72, world.metadataWrites.size)
        assertEquals(72, world.scheduledUpdates.size)
        assertTrue(world.notifyFlags.all { it == 2 })
        assertTrue(world.scheduledUpdates.all { it.first === BlockClearBoard && it.second == 10 })
        assertEquals(List(72) { listOf("metadata", "schedule") }.flatten(), world.events)
        assertFalse(BlockClearBoard::class.java.declaredMethods.any { it.name == "updateTick" })
    }

    @Test
    fun `activation helper returns original empty Cable and other item truth table`() {
        val canLaunch = BlockClearBoard::class.java.getDeclaredMethod("canLaunch", ItemStack::class.java)
            .apply { isAccessible = true }
        assertTrue(canLaunch.invoke(BlockClearBoard, null) as Boolean)
        assertFalse(canLaunch.invoke(BlockClearBoard, ItemStack(ItemBlockCable(BlockCableForTest()))) as Boolean)
        assertTrue(canLaunch.invoke(BlockClearBoard, ItemStack(Blocks.stone)) as Boolean)

        val world = ClearBoardWorld()
        // The normal player constructor requires a bootstrapped Minecraft recipe registry.
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null) as Unsafe
        val player = (unsafe.allocateInstance(TestPlayer::class.java) as TestPlayer).apply {
            inventory = InventoryPlayer(this)
        }
        assertTrue(BlockClearBoard.onBlockActivated(world, 0, 64, 0, player, 0, 0f, 0f, 0f))
        player.inventory.mainInventory[player.inventory.currentItem] = ItemStack(ItemBlockCable(BlockCableForTest()))
        assertFalse(BlockClearBoard.onBlockActivated(world, 0, 64, 0, player, 0, 0f, 0f, 0f))
        player.inventory.mainInventory[player.inventory.currentItem] = ItemStack(Blocks.stone)
        assertTrue(BlockClearBoard.onBlockActivated(world, 0, 64, 0, player, 0, 0f, 0f, 0f))
        assertTrue(world.events.isEmpty())
    }

    @Test
    fun `unit Block shape default damage and render only Tile bounds remain separate`() {
        val world = ClearBoardWorld()
        val collision = BlockClearBoard.getCollisionBoundingBoxFromPool(world, 4, 70, 6)
        val selection = BlockClearBoard.getSelectedBoundingBoxFromPool(world, 4, 70, 6)
        for (box in listOf(collision, selection)) {
            assertEquals(4.0, box.minX)
            assertEquals(70.0, box.minY)
            assertEquals(6.0, box.minZ)
            assertEquals(5.0, box.maxX)
            assertEquals(71.0, box.maxY)
            assertEquals(7.0, box.maxZ)
        }
        assertEquals(0, BlockClearBoard.damageDropped(11))
        assertEquals(1, BlockClearBoard.quantityDropped(Random(1L)))
        assertEquals(0, ItemBlock(BlockClearBoard).getMetadata(11))
        assertFalse(BlockClearBoard.isOpaqueCube())
        assertFalse(BlockClearBoard.renderAsNormalBlock())
        assertEquals(-1, BlockClearBoard.getRenderType())

        val tile = TileClearBoard().apply { xCoord = 4; yCoord = 70; zCoord = 6 }
        val render = tile.getRenderBoundingBox()
        assertEquals(3.0, render.minX)
        assertEquals(69.5, render.minY)
        assertEquals(5.0, render.minZ)
        assertEquals(6.0, render.maxX)
        assertEquals(71.05, render.maxY)
        assertEquals(8.0, render.maxZ)
    }

    @Test
    fun `Tile has no update or persistence override and variant selection has no invalid fallback`() {
        val tile = TileClearBoard()
        assertFalse(tile.canUpdate())
        assertNotNull(TileClearBoard::class.java.getDeclaredConstructor())
        assertFalse(TileClearBoard::class.java.declaredMethods.any {
            it.name in setOf("updateEntity", "onUpdate", "readFromNBT", "writeToNBT")
        })
        assertEquals(3, ClearBoardModel.MODEL_RESOURCES.size)
        assertEquals(listOf(0f, 270f, 180f, 90f), (0..3).map(::cardinalBaseAngle))
        (0..11).forEach { metadata ->
            assertEquals("asm:models/CIC_CLEARBOARD_0${metadata / 4 + 1}.obj",
                ClearBoardModel.MODEL_RESOURCES[metadata shr 2].toString())
        }
        assertFailsWith<IndexOutOfBoundsException> { ClearBoardModel.MODEL_RESOURCES[12 shr 2] }
        assertEquals("asm:textures/models/uyq_21_on.png", ClearBoardModel.TEXTURE.toString())
    }

    private class BlockCableForTest : Block(net.minecraft.block.material.Material.iron)

    private class TestPlayer(world: World) : EntityPlayer(world, GameProfile(UUID.randomUUID(), "clearboard-test")) {
        override fun addChatMessage(message: net.minecraft.util.IChatComponent?) = Unit
        override fun canCommandSenderUseCommand(level: Int, command: String?): Boolean = false
        override fun getPlayerCoordinates() = net.minecraft.util.ChunkCoordinates(0, 64, 0)
    }

    private class ClearBoardWorld : World(
        null,
        "clearboard-test",
        WorldProviderSurface(),
        WorldSettings(0L, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT),
        Profiler(),
    ) {
        val events = mutableListOf<String>()
        val metadataWrites = mutableListOf<Int>()
        val notifyFlags = mutableListOf<Int>()
        val scheduledUpdates = mutableListOf<Pair<Block, Int>>()

        override fun setBlockMetadataWithNotify(x: Int, y: Int, z: Int, metadata: Int, flags: Int): Boolean {
            events += "metadata"
            metadataWrites += metadata
            notifyFlags += flags
            return true
        }

        override fun scheduleBlockUpdate(x: Int, y: Int, z: Int, block: Block, delay: Int) {
            events += "schedule"
            scheduledUpdates += block to delay
        }

        override fun getBlock(x: Int, y: Int, z: Int): Block = Blocks.air
        override fun getBlockMetadata(x: Int, y: Int, z: Int): Int = metadataWrites.lastOrNull() ?: 0
        override fun getTileEntity(x: Int, y: Int, z: Int): TileEntity? = null
        override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
        override fun getEntityByID(id: Int): Entity? = null
        override fun func_152379_p(): Int = 0
    }
}
