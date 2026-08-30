package mil.usn.asm.machineI.uyk43

import net.minecraft.block.Block
import net.minecraft.block.material.Material
import net.minecraft.entity.Entity
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.profiler.Profiler
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World
import net.minecraft.world.WorldProviderSurface
import net.minecraft.world.WorldSettings
import net.minecraft.world.WorldType
import net.minecraft.world.chunk.IChunkProvider
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

class UYK43ModeLifecycleTest {
    @Test
    fun `mode replacement captures the real block before Forge invalidates a cold tile on both sides`() {
        listOf(false, true).forEach { remote ->
            val world = LogicalWorld(remote)
            val old = TileUYK43()
            world.place(7, 64, -3, old)

            assertNull(old.cachedBlockType())
            old.mode = UYK43Type.SPY1

            val replacement = world.tileAt(7, 64, -3)
            assertInstanceOf(TileUYK43_SPY1D::class.java, replacement)
            assertTrue(old.isInvalid)
            assertSame(world, replacement?.worldObj)
            assertEquals(7, replacement?.xCoord)
            assertEquals(64, replacement?.yCoord)
            assertEquals(-3, replacement?.zCoord)
            assertEquals(UYK43Type.SPY1, (replacement as TileUYK43).mode)
            assertSame(world.block, world.scheduledBlock)
            assertTrue(world.events.indexOf("getBlock") < world.events.indexOf("setTileEntity"))
            assertEquals(1, world.markedUpdates)
        }
    }

    @Test
    fun `same mode is a no-op and no-world mode assignment remains property-only`() {
        val detached = TileUYK43()
        detached.mode = UYK43Type.CD
        assertEquals(UYK43Type.CD, detached.mode)

        val world = LogicalWorld(remote = false)
        val installed = TileUYK43()
        world.place(2, 70, 4, installed)
        val replacementsBefore = world.setTileCalls

        installed.mode = UYK43Type.None

        assertSame(installed, world.tileAt(2, 70, 4))
        assertEquals(replacementsBefore, world.setTileCalls)
        assertNull(world.scheduledBlock)
    }

    @Test
    fun `legacy NBT decodes before one Forge-owned installation and stops the old tile update`() {
        val world = LogicalWorld(remote = false)
        val legacy = TileUYK43()
        world.place(11, 66, 9, legacy)
        val saved = NBTTagCompound().apply {
            setInteger("x", 11)
            setInteger("y", 66)
            setInteger("z", 9)
            setInteger("mode", UYK43Type.CD.ordinal)
            setInteger("operatingMode", OperatingMode.FullAuto.ordinal)
            setInteger("NetMode", mil.usn.asm.datalink.Link11Mode.Open.ordinal)
            setInteger("NetChannelNum", 23)
            setInteger("actsMode", mil.usn.asm.enums.ActsMode.ACTS.ordinal)
        }
        legacy.readFromNBT(saved)
        assertEquals(UYK43Type.CD, legacy.mode)
        assertTrue(legacy.hasPendingModeReplacement())

        legacy.onUpdate()

        assertEquals(listOf("getBlock", "setTileEntity"), world.events)
        val replacement = assertInstanceOf(TileUYK43_CD::class.java, world.tileAt(11, 66, 9))
        assertTrue(legacy.isInvalid)
        assertFalse(legacy.isInited, "the replaced Tile must return before continuing its update")
        assertEquals(2, world.setTileCalls, "legacy rehydration installs exactly one replacement")
        assertSame(world, replacement.worldObj)
        assertEquals(UYK43Type.CD, replacement.mode)
        assertEquals(OperatingMode.FullAuto, replacement.operatingMode)
        assertEquals(mil.usn.asm.datalink.Link11Mode.Open, replacement.link11mode)
        assertEquals(23, replacement.link11ChannelNum)
        assertEquals(mil.usn.asm.enums.ActsMode.ACTS, replacement.actsMode)
        assertSame(world.block, world.scheduledBlock)
    }

    @Test
    fun `server broadcasts only after successful re-resolution while client remains apply-only`() {
        val source = File(
            System.getProperty("user.dir"),
            "src/main/kotlin/mil/usn/asm/network/tileSync/UYKModeSetMessage.kt",
        ).readText()
        val server = source.substringAfter("if (ctx.side == Side.SERVER)").substringBefore("} else if")

        assertTrue(server.indexOf("ServerPacketGuard.canMutateTile") < server.indexOf("val tile ="))
        assertTrue(server.indexOf("tile.mode = message.mode") < server.indexOf("val installed ="))
        assertTrue(server.indexOf("val installed =") < server.indexOf("if (installed.mode == message.mode)"))
        assertTrue(server.indexOf("if (installed.mode == message.mode)") < server.indexOf("sendToLoadingPlayers"))
        assertFalse(source.substringAfter("} else if (ctx.side == Side.CLIENT)").contains("sendToLoadingPlayers"))
    }

    private fun TileEntity.cachedBlockType(): Block? = TileEntity::class.java
        .getDeclaredField("blockType")
        .apply { isAccessible = true }
        .get(this) as Block?

    private fun TileUYK43.hasPendingModeReplacement(): Boolean = TileUYK43::class.java
        .getDeclaredField("pendingModeNbt")
        .apply { isAccessible = true }
        .get(this) != null

    private data class Position(val x: Int, val y: Int, val z: Int)

    private class LogicalWorld(remote: Boolean) : World(
        null,
        "uyk43-lifecycle-test",
        WorldProviderSurface(),
        WorldSettings(0L, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT),
        Profiler(),
    ) {
        val block: Block = TestBlock()
        val events = mutableListOf<String>()
        var scheduledBlock: Block? = null
        var markedUpdates: Int = 0
        var setTileCalls: Int = 0
        private val tiles = mutableMapOf<Position, TileEntity>()

        init {
            isRemote = remote
        }

        fun place(x: Int, y: Int, z: Int, tile: TileEntity) {
            setTileEntity(x, y, z, tile)
            scheduledBlock = null
            markedUpdates = 0
            events.clear()
        }

        fun tileAt(x: Int, y: Int, z: Int): TileEntity? = tiles[Position(x, y, z)]

        override fun getBlock(x: Int, y: Int, z: Int): Block {
            events += "getBlock"
            return block
        }

        override fun getTileEntity(x: Int, y: Int, z: Int): TileEntity? = tileAt(x, y, z)

        override fun setTileEntity(x: Int, y: Int, z: Int, tile: TileEntity) {
            events += "setTileEntity"
            tiles.put(Position(x, y, z), tile)?.invalidate()
            tile.setWorldObj(this)
            tile.xCoord = x
            tile.yCoord = y
            tile.zCoord = z
            tile.validate()
            setTileCalls++
        }

        override fun markBlockForUpdate(x: Int, y: Int, z: Int) {
            markedUpdates++
        }

        override fun scheduleBlockUpdate(x: Int, y: Int, z: Int, block: Block, delay: Int) {
            scheduledBlock = block
        }

        override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
        override fun getEntityByID(id: Int): Entity? = null
        override fun func_152379_p(): Int = 0
    }

    private class TestBlock : Block(Material.rock)
}
