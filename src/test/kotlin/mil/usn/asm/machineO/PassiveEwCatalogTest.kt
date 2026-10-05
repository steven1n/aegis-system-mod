package mil.usn.asm.machineO

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.ICableUpdateTile
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.machineO.nolQ2.BlockNOLQ2
import mil.usn.asm.machineO.nolQ2.TileNOLQ2
import mil.usn.asm.machineO.norq1.BlockNORQ1
import mil.usn.asm.machineO.norq1.TileNORQ1
import mil.usn.asm.machineO.orq1.BlockORQ1
import mil.usn.asm.machineO.orq1.TileORQ1
import mil.usn.asm.registry.RegistryBlock
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.Block
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityLivingBase
import net.minecraft.init.Blocks
import net.minecraft.item.ItemBlock
import net.minecraft.item.ItemStack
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
import kotlin.test.assertTrue

class PassiveEwCatalogTest {
    private data class Device(val block: Block, val tileClass: Class<out TileEntity>, val name: String,
        val tileId: String, val unlocalizedName: String, val icon: String, val renderBounds: List<Double>)

    private val devices = listOf(
        Device(BlockNOLQ2, TileNOLQ2::class.java, "NOLQ2", "TileNOLQ2", "tile.NOLQ-2,ECM", "asm:nolq_2",
            listOf(3.5, 70.0, 5.5, 5.5, 72.3, 7.5)),
        Device(BlockNORQ1, TileNORQ1::class.java, "NORQ", "TileNORQ1", "tile.NORQ-1", "asm:norq_1",
            listOf(3.9, 70.0, 5.9, 5.2, 72.0, 7.2)),
        Device(BlockORQ1, TileORQ1::class.java, "ORQ1", "TileORQ1", "tile.ORQ1", "asm:orq1",
            listOf(3.5, 70.0, 5.5, 5.5, 72.3, 7.5)),
    )

    @Test fun `canonical trio keeps physical White shape and flat item icons`() {
        val textureField = Block::class.java.getDeclaredField("textureName").apply { isAccessible = true }
        devices.forEach { device ->
            val entry = RegistryBlock.blockRegistrations.single { it.registryName == device.name }
            assertEquals(device.tileId, entry.tileRegistryName)
            assertEquals(device.tileClass, entry.tileClass)
            assertEquals(device.block, entry.block())
            assertEquals(device.unlocalizedName, device.block.unlocalizedName)
            assertEquals(device.icon, textureField.get(device.block))
            assertEquals(AegisSystemMod.ASMTabs, device.block.creativeTabToDisplayOn)
            val cable = device.block as mil.usn.asm.cable.ICableConnectableBlock
            assertEquals(setOf(SignalKind.White), cable.getConnectableInfo(Vec3I(4, 70, 6)).connectableSignals)
            assertEquals(setOf(CableKind.White, CableKind.Black), SignalKind.White.cables)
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
            assertEquals(device.tileClass,
                (device.block as net.minecraft.block.BlockContainer).createNewTileEntity(world, 0).javaClass)
            val physical = listOf(device.block.getCollisionBoundingBoxFromPool(world, 4, 70, 6),
                device.block.getSelectedBoundingBoxFromPool(world, 4, 70, 6))
            physical.forEach { box ->
                assertEquals(listOf(4.0, 70.0, 6.0, 5.0, 71.0, 7.0),
                    listOf(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ))
            }
            val tile = device.tileClass.getDeclaredConstructor().newInstance().apply {
                xCoord = 4; yCoord = 70; zCoord = 6
            }
            assertFalse(tile.canUpdate())
            val render = tile.renderBoundingBox
            assertEquals(device.renderBounds,
                listOf(render.minX, render.minY, render.minZ, render.maxX, render.maxY, render.maxZ))
            assertFalse(device.tileClass.declaredMethods.any { it.name in setOf("updateEntity", "onUpdate", "writeToNBT", "readFromNBT") })
            assertFalse(device.block.javaClass.declaredMethods.any { it.name in setOf("updateTick", "tickRate", "onBlockActivated") })
            assertEquals(false, device.block.onBlockActivated(world, 4, 70, 6, null, 0, 0f, 0f, 0f))
        }
        assertTrue(TileNOLQ2().enabled)
        assertTrue(TileNORQ1().enabled)
        assertTrue(TileORQ1().enabled)
    }

    @Test fun `placement writes four facings then schedules once then marks existing cable owner dirty`() {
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

    @Test fun `original structural S35 has action one and no device persistence`() {
        val manager = NetworkManager(false)
        devices.forEach { device ->
            TileEntity.addMapping(device.tileClass, device.tileId)
            val tile = device.tileClass.getDeclaredConstructor().newInstance().apply {
                xCoord = 4; yCoord = 70; zCoord = 6
            }
            val packet = tile.descriptionPacket as S35PacketUpdateTileEntity
            assertEquals(1, packet.func_148853_f())
            val tag = packet.func_148857_g()
            assertEquals(device.tileId, tag.getString("id"))
            assertEquals(4, tag.getInteger("x"))
            assertEquals(70, tag.getInteger("y"))
            assertEquals(6, tag.getInteger("z"))
            assertEquals(setOf("id", "x", "y", "z"), tag.func_150296_c())
            assertFalse(tag.hasKey("enabled"))
            assertFalse(tag.hasKey("netChannelNum"))
            val client = device.tileClass.getDeclaredConstructor().newInstance()
            client.onDataPacket(manager, packet)
            assertEquals(listOf(4, 70, 6), listOf(client.xCoord, client.yCoord, client.zCoord))
        }
        val channel = TileNORQ1()
        assertEquals(1, channel.netChannelNum)
        listOf(-81 to 39, -40 to 0, -1 to 39, 40 to 0, 81 to 1).forEach { (input, expected) ->
            channel.netChannelNum = input
            assertEquals(expected, channel.netChannelNum)
        }
    }

    private class RecordingWorld : World(
        null, "passive-ew-test", WorldProviderSurface(),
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
