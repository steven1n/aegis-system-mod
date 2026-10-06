package mil.usn.asm.machineO.bmd

import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.ICableUpdateTile
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.machineO.bmdL.BlockBMDL
import mil.usn.asm.machineO.bmdL.TileBMDL
import mil.usn.asm.machineO.bmdRUHF.BlockBMDR
import mil.usn.asm.machineO.bmdRUHF.TileBMDR
import mil.usn.asm.roateModelBase.RotateModelTile
import mil.usn.asm.roateModelBase.RotateModelTileBase
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.Block
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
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

class BmdCatalogTest {
    private data class Device(
        val block: BlockContainer, val tileClass: Class<out TileBMD>, val id: String,
        val name: String, val icon: String,
    )

    private val devices = listOf(
        Device(BlockBMDL, TileBMDL::class.java, "TileBMDL", "tile.BMD_L", "asm:bmd_l"),
        Device(BlockBMDR, TileBMDR::class.java, "TileBMDR", "tile.BMD_R", "asm:bmd_r"),
    )

    @Test fun `original identity rock physical signal and separate render extent`() {
        val texture = Block::class.java.getDeclaredField("textureName").apply { isAccessible = true }
        devices.forEach { device ->
            assertSame(Material.rock, device.block.material)
            assertFalse(device.block.material === Material.iron)
            assertEquals(device.name, device.block.unlocalizedName)
            assertEquals(device.icon, texture.get(device.block))
            assertSame(AegisSystemMod.ASMTabs, device.block.creativeTabToDisplayOn)
            assertEquals(setOf(SignalKind.White),
                (device.block as ICableConnectableBlock).getConnectableInfo(Vec3I(4, 70, 6)).connectableSignals)
            assertEquals(setOf(CableKind.White, CableKind.Black), SignalKind.White.cables)
            assertFalse(SignalKind.White.cables.contains(CableKind.Gray))
            assertFalse(CableDevice::class.java.isAssignableFrom(device.tileClass))
            assertFalse(ICableUpdateTile::class.java.isAssignableFrom(device.tileClass))
            assertTrue(RotateModelTileBase::class.java.isAssignableFrom(device.tileClass))
            assertFalse(RotateModelTile::class.java.isAssignableFrom(device.tileClass))
            assertTrue(device.block.hasTileEntity(0))
            assertFalse(device.block.isOpaqueCube)
            assertFalse(device.block.renderAsNormalBlock())
            assertEquals(-1, device.block.renderType)
            assertEquals(0, device.block.damageDropped(3))
            assertEquals(1, device.block.quantityDropped(Random(1)))
            assertEquals(0, ItemBlock(device.block).getMetadata(3))
            val world = RecordingWorld()
            assertEquals(device.tileClass.name, device.block.createNewTileEntity(world, 0).javaClass.name)
            listOf(device.block.getCollisionBoundingBoxFromPool(world, 4, 70, 6),
                device.block.getSelectedBoundingBoxFromPool(world, 4, 70, 6)).forEach { box ->
                assertEquals(listOf(4.0, 70.0, 6.0, 5.0, 71.0, 7.0),
                    listOf(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ))
            }
            val tile = newTile(device).apply { xCoord = 4; yCoord = 70; zCoord = 6 }
            assertTrue(tile.canUpdate())
            assertEquals(setOf(SignalKind.White), tile.info.connectableSignals)
            val box = tile.renderBoundingBox
            assertEquals(listOf(3.7, 70.0, 5.7, 5.3, 72.75, 7.3),
                listOf(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ))
            assertEquals(0.0, tile.getCableExtendedLong(net.minecraft.util.EnumFacing.NORTH))
            assertFalse(device.block.javaClass.declaredMethods.any { it.name in setOf("updateTick", "tickRate") })
        }
    }

    @Test fun `placement writes four facing values schedules once then dirties both views`() {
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
            val cases = listOf(180f to 0, 270f to 1, 0f to 2, 90f to 3,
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
                    assertSame(device.block, world.scheduledBlock)
                    assertEquals(10, world.delay)
                    assertTrue(TickEventManager.serverParts.needUpdate)
                    assertTrue(TickEventManager.clientParts.needUpdate)
                    assertEquals(0, TickEventManager.serverParts.cableTickUpdateListSize)
                    assertEquals(0, TickEventManager.clientParts.cableTickUpdateListSize)
                }
            }
        } finally {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    @Test fun `fresh local state steps once per installed update and explicit validation is one shot`() {
        TickEventManager.resetCableTickUpdate(false)
        TickEventManager.resetCableTickUpdate(true)
        try {
            devices.forEach { device ->
                val tile = newTile(device)
                assertEquals(0f, tile.angle)
                assertEquals(18f, tile.angleSPD)
                assertTrue(tile.rotateONOFF)
                assertFalse(tile.isInited)
                tile.invalidate()
                assertTrue(tile.isInvalid)
                tile.updateEntity()
                assertTrue(tile.isInited)
                assertFalse(tile.isInvalid, "first init must call validate after dirty notification")
                assertEquals(360f, tile.angle)
                assertTrue(TickEventManager.serverParts.needUpdate)
                assertTrue(TickEventManager.clientParts.needUpdate)
                TickEventManager.resetCableTickUpdate(false)
                TickEventManager.resetCableTickUpdate(true)
                tile.updateEntity()
                assertEquals(342f, tile.angle)
                assertFalse(TickEventManager.serverParts.needUpdate, "raw angle step does not dirty Cable")
                assertFalse(TickEventManager.clientParts.needUpdate)
                tile.updateEntity()
                assertEquals(324f, tile.angle)
                tile.invalidate()
                tile.updateEntity()
                assertTrue(tile.isInvalid, "BMD must not explicitly validate after first init")
                assertEquals(306f, tile.angle)
            }
        } finally {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    @Test fun `raw zero boundary and disabled state follow original step`() {
        TickEventManager.resetCableTickUpdate(false)
        TickEventManager.resetCableTickUpdate(true)
        try {
            devices.forEach { device ->
                val tile = newTile(device)
                val atSpeed = NBTTagCompound().apply {
                    setString("id", device.id)
                    setFloat("angle", 18f)
                    setFloat("angleSPD", 18f)
                    setBoolean("rotateONOFF", true)
                }
                tile.readFromNBT(atSpeed)
                tile.updateEntity()
                assertEquals(360f, tile.angle, "angle zero must reset to 360")
                val disabled = NBTTagCompound().apply {
                    setString("id", device.id)
                    setFloat("angle", 77f)
                    setFloat("angleSPD", 18f)
                    setBoolean("rotateONOFF", false)
                }
                tile.readFromNBT(disabled)
                repeat(2) { tile.updateEntity() }
                assertEquals(77f, tile.angle)
            }
        } finally {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    @Test fun `break removes Tile through superclass then dirties only world side`() {
        try {
            devices.forEach { device ->
                listOf(false, true).forEach { remote ->
                    TickEventManager.resetCableTickUpdate(false)
                    TickEventManager.resetCableTickUpdate(true)
                    val world = RecordingWorld().apply { isRemote = remote }
                    device.block.breakBlock(world, 4, 70, 6, device.block, 0)
                    assertEquals(listOf("removeTile"), world.events)
                    assertEquals(!remote, TickEventManager.serverParts.needUpdate)
                    assertEquals(remote, TickEventManager.clientParts.needUpdate)
                    assertEquals(0, TickEventManager.serverParts.cableTickUpdateListSize)
                    assertEquals(0, TickEventManager.clientParts.cableTickUpdateListSize)
                }
            }
        } finally {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    @Test fun `raw NBT missing keys overwrite constructor defaults and S35 applies before next step`() {
        TickEventManager.resetCableTickUpdate(false)
        TickEventManager.resetCableTickUpdate(true)
        try {
            devices.forEach { device ->
            TileEntity.addMapping(device.tileClass, device.id)
            val empty = NBTTagCompound().apply {
                setString("id", device.id)
                setInteger("x", 4); setInteger("y", 70); setInteger("z", 6)
            }
            val missing = newTile(device).apply { readFromNBT(empty) }
            assertEquals(0f, missing.angle)
            assertEquals(0f, missing.angleSPD)
            assertFalse(missing.rotateONOFF)
            missing.updateEntity()
            assertEquals(0f, missing.angle)

            val server = newTile(device).apply { xCoord = 4; yCoord = 70; zCoord = 6 }
            server.updateEntity()
            val packet = server.descriptionPacket as S35PacketUpdateTileEntity
            assertEquals(1, packet.func_148853_f())
            val tag = packet.func_148857_g()
            assertEquals(setOf("id", "x", "y", "z", "angle", "angleSPD", "rotateONOFF"), tag.func_150296_c())
            assertEquals(device.id, tag.getString("id"))
            assertEquals(listOf(4, 70, 6), listOf(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z")))
            assertEquals(360f, tag.getFloat("angle"))
            assertEquals(18f, tag.getFloat("angleSPD"))
            assertTrue(tag.getBoolean("rotateONOFF"))
            val client = newTile(device)
            client.onDataPacket(null, packet)
            assertEquals(360f, client.angle)
            assertEquals(18f, client.angleSPD)
            assertTrue(client.rotateONOFF)
            client.updateEntity()
            assertEquals(342f, client.angle)
            val saved = NBTTagCompound().also(client::writeToNBT)
            val restored = newTile(device).apply { readFromNBT(saved) }
            assertEquals(342f, restored.angle)
            assertEquals(18f, restored.angleSPD)
            assertTrue(restored.rotateONOFF)
            val raw = NBTTagCompound().apply {
                setString("id", device.id)
                setInteger("x", 4); setInteger("y", 70); setInteger("z", 6)
                setFloat("angle", -12f); setFloat("angleSPD", -3f); setBoolean("rotateONOFF", true)
            }
            restored.readFromNBT(raw)
            assertEquals(-12f, restored.angle)
            assertEquals(-3f, restored.angleSPD)
            restored.updateEntity()
            assertEquals(360f, restored.angle)
            }
        } finally {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    private fun newTile(device: Device): TileBMD = device.tileClass.getDeclaredConstructor().newInstance()

    private class RecordingWorld : World(
        null, "bmd-catalog-test", WorldProviderSurface(),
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
        override fun removeTileEntity(x: Int, y: Int, z: Int) {
            assertFalse(TickEventManager.serverParts.needUpdate)
            assertFalse(TickEventManager.clientParts.needUpdate)
            events += "removeTile"
        }
        override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
        override fun getEntityByID(id: Int): Entity? = null
        override fun func_152379_p(): Int = 0
    }
}
