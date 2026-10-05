package mil.usn.asm.machineO

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.ICableUpdateTile
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.machineO.strAntena.BlockSTR
import mil.usn.asm.machineO.strAntena.TileSTR
import mil.usn.asm.machineO.tacan.BlockTACAN
import mil.usn.asm.machineO.tacan.TileTACAN
import mil.usn.asm.registry.RegistryBlock
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.Block
import net.minecraft.block.BlockContainer
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityLivingBase
import net.minecraft.init.Blocks
import net.minecraft.item.ItemBlock
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.NetworkManager
import net.minecraft.network.play.server.S35PacketUpdateTileEntity
import net.minecraft.profiler.Profiler
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World
import net.minecraft.world.WorldProviderSurface
import net.minecraft.world.WorldSettings
import net.minecraft.world.WorldType
import net.minecraft.world.chunk.IChunkProvider
import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NavigationAntennaCatalogTest {
    private data class Device(
        val block: BlockContainer, val tileClass: Class<out TileEntity>, val name: String,
        val tileId: String, val unlocalizedName: String, val icon: String, val renderBounds: List<Double>,
    )

    private val devices = listOf(
        Device(BlockSTR, TileSTR::class.java, "STRBlock", "TileSTR", "tile.STR-antenna", "asm:str_antenna",
            listOf(3.345, 70.0, 5.345, 4.655, 73.0, 6.655)),
        Device(BlockTACAN, TileTACAN::class.java, "TACAN", "TileTACAN", "tile.TACAN", "asm:tacan",
            listOf(3.7, 70.0, 5.7, 5.3, 74.0, 7.3)),
    )

    @Test fun `canonical names icons factories and White physical shape match original devices`() {
        val textureField = Block::class.java.getDeclaredField("textureName").apply { isAccessible = true }
        devices.forEach { device ->
            val entry = RegistryBlock.blockRegistrations.single { it.registryName == device.name }
            assertEquals(device.tileId, entry.tileRegistryName)
            assertEquals(device.tileClass, entry.tileClass)
            assertEquals(device.block, entry.block())
            assertEquals(device.unlocalizedName, device.block.unlocalizedName)
            assertEquals(device.icon, textureField.get(device.block))
            assertEquals(AegisSystemMod.ASMTabs, device.block.creativeTabToDisplayOn)
            assertEquals(setOf(SignalKind.White),
                (device.block as ICableConnectableBlock).getConnectableInfo(Vec3I(4, 70, 6)).connectableSignals)
            assertEquals(setOf(CableKind.White, CableKind.Black), SignalKind.White.cables)
            assertFalse(SignalKind.White.cables.contains(CableKind.Gray))
            assertFalse(CableDevice::class.java.isAssignableFrom(device.tileClass))
            assertFalse(ICableUpdateTile::class.java.isAssignableFrom(device.tileClass))
            assertTrue(device.block.hasTileEntity(0))
            assertFalse(device.block.isOpaqueCube)
            assertFalse(device.block.renderAsNormalBlock())
            assertEquals(-1, device.block.renderType)
            assertEquals(0, device.block.damageDropped(3))
            assertEquals(1, device.block.quantityDropped(Random(1L)))
            assertEquals(0, ItemBlock(device.block).getMetadata(3))
            val world = RecordingWorld()
            assertEquals(device.tileClass, device.block.createNewTileEntity(world, 0).javaClass)
            listOf(device.block.getCollisionBoundingBoxFromPool(world, 4, 70, 6),
                device.block.getSelectedBoundingBoxFromPool(world, 4, 70, 6)).forEach { box ->
                assertEquals(listOf(4.0, 70.0, 6.0, 5.0, 71.0, 7.0),
                    listOf(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ))
            }
            val tile = device.tileClass.getDeclaredConstructor().newInstance().apply {
                xCoord = 4; yCoord = 70; zCoord = 6
            }
            assertFalse(tile.canUpdate())
            val box = tile.renderBoundingBox
            device.renderBounds.zip(listOf(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ))
                .forEach { (expected, actual) -> assertEquals(expected, actual, 1e-12) }
            assertFalse(device.tileClass.declaredMethods.any { it.name in setOf("updateEntity", "onUpdate", "readFromNBT", "writeToNBT") })
            assertFalse(device.block.javaClass.declaredMethods.any { it.name in setOf("updateTick", "tickRate", "onBlockActivated") })
            assertFalse(device.block.onBlockActivated(world, 4, 70, 6, null, 0, 0f, 0f, 0f))
        }
        assertTrue(TileSTR().enabled)
        assertTrue(TileTACAN().enabled)
    }

    @Test fun `metadata precedes one inherited schedule and then dirties existing owner`() {
        TickEventManager.resetCableTickUpdate(false)
        TickEventManager.resetCableTickUpdate(true)
        try {
            val world = RecordingWorld()
            val placer = object : EntityLivingBase(world) {
                override fun getHeldItem(): ItemStack? = null
                override fun getEquipmentInSlot(slot: Int): ItemStack? = null
                override fun setCurrentItemOrArmor(slot: Int, stack: ItemStack?) = Unit
                override fun getLastActiveItems(): Array<ItemStack?> = arrayOfNulls(5)
            }
            val cases = listOf(180f to 0, 270f to 1, 0f to 2, 90f to 3, -90f to 1, 450f to 3,
                44.99f to 2, 45f to 3, -45.01f to 1, -45f to 2)
            devices.forEach { device ->
                cases.forEach { (yaw, expected) ->
                    TickEventManager.resetCableTickUpdate(false)
                    TickEventManager.resetCableTickUpdate(true)
                    world.events.clear()
                    placer.rotationYaw = yaw
                    device.block.onBlockPlacedBy(world, 4, 70, 6, placer, null)
                    assertEquals(expected, world.metadata)
                    assertEquals(listOf("metadata", "schedule"), world.events)
                    assertEquals(2, world.flag)
                    assertEquals(device.block, world.scheduledBlock)
                    assertEquals(10, world.delay)
                    assertTrue(TickEventManager.serverParts.needUpdate)
                    assertTrue(TickEventManager.clientParts.needUpdate)
                    assertEquals(0, TickEventManager.serverParts.cableTickUpdateListSize)
                    assertEquals(0, TickEventManager.clientParts.cableTickUpdateListSize)
                    assertTrue(TickEventManager.serverParts.snapshotCableDevices().isEmpty())
                }
            }
        } finally {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    @Test fun `STR structural S35 differs from TACAN inherited null packet`() {
        TileEntity.addMapping(TileSTR::class.java, "TileSTR")
        TileEntity.addMapping(TileTACAN::class.java, "TileTACAN")
        val str = TileSTR().apply { xCoord = 4; yCoord = 70; zCoord = 6; netChannelNum = 39 }
        val packet = str.descriptionPacket as S35PacketUpdateTileEntity
        assertEquals(1, packet.func_148853_f())
        val tag = packet.func_148857_g()
        assertEquals(setOf("id", "x", "y", "z"), tag.func_150296_c())
        assertEquals("TileSTR", tag.getString("id"))
        assertEquals(listOf(4, 70, 6), listOf(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z")))
        val received = TileSTR()
        received.onDataPacket(NetworkManager(false), packet)
        assertEquals(listOf(4, 70, 6), listOf(received.xCoord, received.yCoord, received.zCoord))
        assertEquals(1, received.netChannelNum)

        val tacan = TileTACAN().apply { xCoord = 4; yCoord = 70; zCoord = 6; netChannelNum = 39 }
        assertNull(tacan.descriptionPacket)
        assertFalse(TileTACAN::class.java.declaredMethods.any { it.name in setOf("getDescriptionPacket", "onDataPacket") })
        val tacanTag = NBTTagCompound().also(tacan::writeToNBT)
        assertEquals(setOf("id", "x", "y", "z"), tacanTag.func_150296_c())
        assertEquals("TileTACAN", tacanTag.getString("id"))
        assertEquals(1, TileTACAN().apply { readFromNBT(tacanTag) }.netChannelNum)

        assertEquals(1, TileSTR().netChannelNum)
        assertEquals(1, TileTACAN().netChannelNum)
        listOf(-81 to 39, -40 to 0, -1 to 39, 40 to 0, 81 to 1).forEach { (input, expected) ->
            assertEquals(expected, TileSTR().apply { netChannelNum = input }.netChannelNum)
            assertEquals(expected, TileTACAN().apply { netChannelNum = input }.netChannelNum)
        }
    }

    private class RecordingWorld : World(
        null, "navigation-antenna-test", WorldProviderSurface(),
        WorldSettings(0L, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT), Profiler(),
    ) {
        val events = mutableListOf<String>()
        var metadata = 0
        var flag = -1
        var scheduledBlock: Block? = null
        var delay = -1
        override fun setBlockMetadataWithNotify(x: Int, y: Int, z: Int, metadata: Int, flags: Int): Boolean {
            events += "metadata"
            this.metadata = metadata
            flag = flags
            return true
        }
        override fun scheduleBlockUpdate(x: Int, y: Int, z: Int, block: Block, delay: Int) {
            assertFalse(TickEventManager.serverParts.needUpdate)
            assertFalse(TickEventManager.clientParts.needUpdate)
            events += "schedule"
            scheduledBlock = block
            this.delay = delay
        }
        override fun getBlock(x: Int, y: Int, z: Int): Block = Blocks.air
        override fun getBlockMetadata(x: Int, y: Int, z: Int): Int = metadata
        override fun getTileEntity(x: Int, y: Int, z: Int): TileEntity? = null
        override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
        override fun getEntityByID(id: Int): Entity? = null
        override fun func_152379_p(): Int = 0
    }
}
