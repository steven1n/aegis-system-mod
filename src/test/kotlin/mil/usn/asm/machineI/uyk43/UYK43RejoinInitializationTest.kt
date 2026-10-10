package mil.usn.asm.machineI.uyk43

import mil.usn.asm.TickEventManager
import net.minecraft.block.Block
import net.minecraft.block.material.Material
import net.minecraft.entity.Entity
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.IProgressUpdate
import net.minecraft.world.World
import net.minecraft.world.WorldProviderSurface
import net.minecraft.world.WorldSettings
import net.minecraft.world.WorldType
import net.minecraft.world.chunk.IChunkProvider
import net.minecraft.profiler.Profiler
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class UYK43RejoinInitializationTest {
    internal class TileWorld : World(null, "uyk43-rejoin", WorldProviderSurface(),
        WorldSettings(0L, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT), Profiler()) {
        private data class At(val x: Int, val y: Int, val z: Int)
        private val tiles = mutableMapOf<At, TileEntity>()
        private val other = object : Block(Material.rock) {}
        var loaded = true
        var correctBlock = true
        init { isRemote = true }
        override fun setTileEntity(x: Int, y: Int, z: Int, tile: TileEntity) {
            tiles.put(At(x, y, z), tile)?.invalidate()
            tile.setWorldObj(this)
            tile.xCoord = x; tile.yCoord = y; tile.zCoord = z
            tile.validate()
            loadedTileEntityList.add(tile)
        }
        override fun getTileEntity(x: Int, y: Int, z: Int): TileEntity? = tiles[At(x, y, z)]
        override fun getBlock(x: Int, y: Int, z: Int): Block =
            when (tiles[At(x, y, z)]) {
                is TileUYK43 -> if (correctBlock) BlockUYK43 else other
                is mil.usn.asm.machineI.uyq21.TileUYQ21 -> mil.usn.asm.machineI.uyq21.BlockUYQ21
                else -> other
            }
        override fun blockExists(x: Int, y: Int, z: Int): Boolean = loaded && y in 0..255
        override fun markBlockForUpdate(x: Int, y: Int, z: Int) = Unit
        override fun getEntityByID(id: Int): Entity? = null
        override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
        override fun func_152379_p(): Int = 0
    }

    @AfterEach fun cleanup() {
        TickEventManager.resetCableTickUpdate(true)
        TickEventManager.resetCableTickUpdate(false)
    }

    private fun tag(mode: UYK43Type) = NBTTagCompound().also { it.setInteger("mode", mode.ordinal) }

    @Test fun `mode description contains only ordinal and validates all modes`() {
        UYK43Type.values().forEach { mode ->
            val tile = mode.createTE()
            val packet = tile.descriptionPacket as net.minecraft.network.play.server.S35PacketUpdateTileEntity
            val data = packet.func_148857_g()
            assertEquals(setOf("mode"), data.func_150296_c())
            assertEquals(mode, UYK43ClientSync.modeOf(data, packet.func_148853_f()))
        }
        assertNull(UYK43ClientSync.modeOf(NBTTagCompound(), 0))
        assertNull(UYK43ClientSync.modeOf(NBTTagCompound().also { it.setString("mode", "ADS") }, 0))
        assertNull(UYK43ClientSync.modeOf(NBTTagCompound().also { it.setInteger("mode", -1) }, 0))
        assertNull(UYK43ClientSync.modeOf(NBTTagCompound().also {
            it.setInteger("mode", UYK43Type.values().size)
        }, 0))
        assertNull(UYK43ClientSync.modeOf(tag(UYK43Type.ADS), 1))
    }

    @Test fun `S35 installs exact ADS once and rejects retired or changed world source`() {
        val world = TileWorld()
        val base = TileUYK43()
        world.setTileEntity(18, 64, 0, base) // watcher distance exceeds ordinary 8-block Packet 72
        var requests = 0
        assertTrue(UYK43ClientSync.apply(base, world, world, 18, 64, 0, 0,
            tag(UYK43Type.ADS)) { requests++ })
        val ads = world.getTileEntity(18, 64, 0) as TileUYK43_ADS
        assertTrue(ads.isInited)
        assertEquals(1, requests)
        assertFalse(UYK43ClientSync.apply(base, world, world, 18, 64, 0, 0,
            tag(UYK43Type.CD)) { requests++ })
        assertFalse(UYK43ClientSync.apply(ads, world, TileWorld(), 18, 64, 0, 0,
            tag(UYK43Type.ADS)) { requests++ })
        assertTrue(UYK43ClientSync.apply(ads, world, world, 18, 64, 0, 0,
            tag(UYK43Type.ADS)) { requests++ })
        assertEquals(1, requests)
        assertFalse(UYK43ClientSync.apply(ads, world, world, 19, 64, 0, 0,
            tag(UYK43Type.CD)) { requests++ })
        world.correctBlock = false
        assertFalse(UYK43ClientSync.apply(ads, world, world, 18, 64, 0, 0,
            tag(UYK43Type.CD)) { requests++ })
        world.correctBlock = true
        world.loaded = false
        assertFalse(UYK43ClientSync.apply(ads, world, world, 18, 64, 0, 0,
            tag(UYK43Type.CD)) { requests++ })
    }

    @Test fun `legacy base NBT replacement is initialized before one request`() {
        val world = TileWorld()
        val base = TileUYK43().also { it.readFromNBT(tag(UYK43Type.CD)) }
        world.setTileEntity(2, 64, 0, base)
        var requests = 0
        assertTrue(UYK43ClientSync.apply(base, world, world, 2, 64, 0, 0,
            tag(UYK43Type.CD)) { requests++ })
        val cd = world.getTileEntity(2, 64, 0) as TileUYK43_CD
        assertTrue(cd.isInited)
        assertEquals(1, requests)
        assertFalse(base.requestInstalledSnapshot { requests++ })
    }

    @Test fun `uninitialized tile cannot request and explicit None retires typed source`() {
        val world = TileWorld()
        val base = TileUYK43()
        world.setTileEntity(3, 64, 0, base)
        var requests = 0
        assertFalse(base.requestInstalledSnapshot { requests++ })
        assertEquals(0, requests)
        assertTrue(UYK43ClientSync.apply(base, world, world, 3, 64, 0, 0,
            tag(UYK43Type.ADS)) { requests++ })
        val ads = world.getTileEntity(3, 64, 0) as TileUYK43_ADS
        assertEquals(1, requests)
        assertTrue(UYK43ClientSync.apply(ads, world, world, 3, 64, 0, 0,
            tag(UYK43Type.None)) { requests++ })
        val none = world.getTileEntity(3, 64, 0) as TileUYK43
        assertEquals(UYK43Type.None, none.mode)
        assertNotSame(ads, none)
        assertEquals(2, requests)
        assertFalse(UYK43ClientSync.apply(ads, world, world, 3, 64, 0, 0,
            tag(UYK43Type.ADS)) { requests++ })
    }
}
