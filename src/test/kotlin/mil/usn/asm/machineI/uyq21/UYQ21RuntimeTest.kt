package mil.usn.asm.machineI.uyq21

import mil.usn.asm.block.seat.EntitySeat
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.Connection
import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_WCS
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.TileCable
import cpw.mods.fml.relauncher.Side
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
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class UYQ21RuntimeTest {
    @Test
    fun `Tile constructor has two ordered masters and original state defaults`() {
        val tile = TileUYQ21()
        assertFalse(tile.power)
        assertNull(tile.mode)
        assertEquals(6000, tile.viewRadarScale)
        val ports = tile.portContainer.allPorts()
        assertEquals(listOf(tile.adsPort, tile.wcsPort), ports.first)
        assertTrue(ports.second.isEmpty())
        assertTrue(ports.third.isEmpty())
        assertEquals(setOf(SignalKind.Gray), BlockUYQ21.getConnectableInfo(tile.pos).connectableSignals)
        assertEquals(listOf(1, 2), UYQ21Mode.values().map { it.id })
    }

    @Test
    fun `auto mode selects only one connected role and never resolves ambiguous dual input`() {
        val console = TileUYQ21()
        val ads = TileUYK43_ADS()
        val wcs = TileUYK43_WCS()
        try {
            assertFalse(console.setModeWithConnecting())
            assertNull(console.mode)
            Connection(console.adsPort, ads.uyq21Ports.availablePort(), SignalKind.Gray)
            assertTrue(console.setModeWithConnecting())
            assertEquals(UYQ21Mode.Missile, console.mode)
            assertFalse(console.wcsPort.accept)
            console.mode = null
            Connection(console.wcsPort, wcs.uyq21Ports.availablePort(), SignalKind.Gray)
            assertFalse(console.setModeWithConnecting())
            assertNull(console.mode)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test
    fun `chunk unload detaches peer and unregisters installed device before dirty scan`() {
        TickEventManager.resetCableTickUpdate(false)
        try {
            val world = UYQTestWorld()
            val console = TileUYQ21()
            val ads = TileUYK43_ADS()
            world.install(0, 64, 0, console)
            world.install(2, 64, 0, ads)
            Connection(console.adsPort, ads.uyq21Ports.availablePort(), SignalKind.Gray)
            console.tryInitEntity()
            assertTrue(TickEventManager.serverParts.snapshotCableDevices().contains(console))
            world.chunkLoaded = false
            console.onChunkUnload()
            console.onChunkUnload()
            assertFalse(console.adsPort.hasConnection)
            assertTrue(ads.uyq21Ports.connected().isEmpty())
            assertFalse(TickEventManager.serverParts.snapshotCableDevices().contains(console))
            TickEventManager.serverParts.snapshotCableDevices()
            assertEquals(0, world.tileLookupsWhileUnloaded)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test
    fun `only power and mode persist and S35 remains mode only action zero`() {
        TileEntity.addMapping(TileUYQ21::class.java, "Tile_Fire")
        val tile = TileUYQ21()
        val missing = NBTTagCompound()
        tile.readFromNBT(missing)
        assertFalse(tile.power)
        assertNull(tile.mode)
        tile.power = true
        tile.mode = UYQ21Mode.Gun
        val saved = NBTTagCompound()
        tile.writeToNBT(saved)
        assertTrue(saved.getBoolean("power"))
        assertEquals(2, saved.getInteger("mode"))
        assertFalse(saved.hasKey("seat"))
        assertFalse(saved.hasKey("viewRadarScale"))
        val packet = tile.descriptionPacket as net.minecraft.network.play.server.S35PacketUpdateTileEntity
        assertEquals(0, packet.func_148853_f())
        assertEquals(2, packet.func_148857_g().getInteger("mode"))
        assertFalse(packet.func_148857_g().hasKey("power"))

        val malformed = NBTTagCompound().also { it.setInteger("mode", 99) }
        tile.readFromNBT(malformed)
        assertNull(tile.mode)
        assertThrows(IllegalArgumentException::class.java) { UYQ21Mode.fromId(99) }
    }

    @Test
    fun `four metadata seat offsets use installed live facing`() {
        val world = UYQTestWorld()
        val tile = TileUYQ21()
        world.install(10, 64, -7, tile, 0)
        val expected = listOf(
            Triple(10.5, 63.75, -5.7),
            Triple(9.7, 63.75, -6.5),
            Triple(10.5, 63.75, -7.3),
            Triple(11.3, 63.75, -6.5),
        )
        for (facing in 0..3) {
            world.metadata(10, 64, -7, facing)
            assertEquals(expected[facing], TileUYQ21.seatPosition(10, 64, -7, facing))
            val seat = EntitySeat(world, tile)
            seat.setPosition(expected[facing].first, expected[facing].second, expected[facing].third)
            assertTrue(tile.seatAtExpectedPosition(seat))
        }
    }

    @Test
    fun `client accepts only exact or Forge32 quantized seat coordinates`() {
        val world = UYQTestWorld(remote = true)
        val tile = TileUYQ21()
        world.install(-10, 64, -7, tile, 0)
        val seat = EntitySeat(world)
        for (facing in 0..3) {
            world.metadata(-10, 64, -7, facing)
            val (x, y, z) = TileUYQ21.seatPosition(-10, 64, -7, facing)
            seat.setPosition(kotlin.math.floor(x * 32.0) / 32.0, y, kotlin.math.floor(z * 32.0) / 32.0)
            assertTrue(tile.seatAtExpectedPosition(seat), "Forge32 facing $facing")
            seat.setPosition(x + 0.03, y, z)
            assertFalse(tile.seatAtExpectedPosition(seat), "forged facing $facing")
        }
    }

    @Test
    fun `lost selected route reconnects available opposite role after normal tick without another edit`() {
        val parts = TickEventManager.serverParts
        val publish = TickEventManager.SidedParts::class.java.getDeclaredField("afterUpdate").apply { isAccessible = true }
        val oldPublish = publish.get(parts)
        // Keep the real singleton update order but omit the FML packet send unavailable in a unit JVM.
        publish.set(parts, { _: List<mil.usn.asm.cable.ICableUpdateTile> -> Unit })
        try {
            for (lostMode in listOf(UYQ21Mode.Gun, UYQ21Mode.Missile)) {
                parts.resetCableTickUpdate()
                val world = UYQTestWorld()
                val console = TileUYQ21().also { it.seatSync = { _, _ -> } }
                val ads = TileUYK43_ADS()
                val wcs = TileUYK43_WCS()
                val cd = TileUYK43_CD()
                val near = if (lostMode == UYQ21Mode.Gun) ads else wcs
                val far = if (lostMode == UYQ21Mode.Gun) wcs else ads
                listOf(0 to console, 2 to near, 4 to cd, 6 to far).forEach { (x, tile) ->
                    world.install(x, 64, 0, tile)
                    parts.registerCableTickUpdate(tile)
                }
                val cables = (0..6).associateWith { x ->
                    TileCable(mil.usn.asm.vector.Vec3I(x, 64, 1), CableKind.Gray).also {
                        world.install(x, 64, 1, it)
                        parts.registerCable(it)
                    }
                }
                console.mode = lostMode
                parts.updateCable()
                assertTrue(if (lostMode == UYQ21Mode.Gun) console.wcsPort.hasConnection else console.adsPort.hasConnection)
                assertTrue(if (lostMode == UYQ21Mode.Gun) cd.adsPort.hasConnection else cd.wcsPort.hasConnection)

                world.remove(6, 64, 1)
                parts.unRegisterCable(cables.getValue(6))
                parts.updateCable()
                assertNull(console.mode, "lost $lostMode route should release selected mode")
                assertFalse(parts.needUpdate, "business-phase dirty notification was swallowed by the barrier")
                console.onUpdate()
                assertTrue(parts.needUpdate, "next valid Tile tick reissues the notification once")
                parts.updateCable()
                assertTrue(if (lostMode == UYQ21Mode.Gun) console.adsPort.hasConnection else console.wcsPort.hasConnection,
                    "available opposite route must reconnect after $lostMode loss without another world edit")
                val reconciliations = parts.bCheck
                console.onUpdate()
                assertFalse(parts.needUpdate, "deferred notification must not recur")
                parts.updateCable()
                assertEquals(reconciliations, parts.bCheck)
            }
        } finally {
            parts.resetCableTickUpdate()
            publish.set(parts, oldPublish)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    @Test
    fun `retired seat and world owner clear a pending mode reconnect`() {
        val world = UYQTestWorld()
        val console = TileUYQ21().also { it.seatSync = { _, _ -> } }
        world.install(0, 64, 0, console)
        try {
            console.mode = UYQ21Mode.Gun
            console.doSomethingPhase()
            assertNull(console.mode)
            TickEventManager.resetCableTickUpdate(false)
            console.retireSeat() // SeatLifecycle uses this on WorldEvent.Unload.
            console.onUpdate()
            assertFalse(TickEventManager.serverParts.needUpdate)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }
}

internal class UYQTestWorld(remote: Boolean = false) : World(null, "uyq21-fixture", WorldProviderSurface(),
    WorldSettings(0L, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT), Profiler()) {
    private data class Pos(val x: Int, val y: Int, val z: Int)
    private val tiles = mutableMapOf<Pos, TileEntity>()
    private val metadata = mutableMapOf<Pos, Int>()
    private val entities = mutableMapOf<Int, Entity>()
    private val otherBlock = object : Block(Material.rock) {}
    var chunkLoaded = true
    var tileLookupCount = 0
    var tileLookupsWhileUnloaded = 0
    var allowMine = true
    var deniedMineAt: mil.usn.asm.vector.Vec3I? = null

    init { isRemote = remote }

    fun install(x: Int, y: Int, z: Int, tile: TileEntity, facing: Int = 0) {
        setTileEntity(x, y, z, tile)
        metadata(x, y, z, facing)
    }
    /** Client-only logical graph fixture: avoid a real FML network send in radar validate(). */
    fun installLogical(x: Int, y: Int, z: Int, tile: TileEntity) {
        tiles[Pos(x, y, z)] = tile
        tile.setWorldObj(this)
        tile.xCoord = x; tile.yCoord = y; tile.zCoord = z
        loadedTileEntityList.add(tile)
    }
    fun metadata(x: Int, y: Int, z: Int, facing: Int) { metadata[Pos(x, y, z)] = facing }
    fun remove(x: Int, y: Int, z: Int) { tiles.remove(Pos(x, y, z))?.invalidate() }
    fun addEntityForTest(id: Int, entity: Entity) { entities[id] = entity; loadedEntityList.add(entity) }
    override fun setTileEntity(x: Int, y: Int, z: Int, tile: TileEntity) {
        tiles.put(Pos(x, y, z), tile)?.invalidate()
        tile.setWorldObj(this)
        tile.xCoord = x; tile.yCoord = y; tile.zCoord = z
        tile.validate()
        loadedTileEntityList.add(tile)
    }
    override fun getTileEntity(x: Int, y: Int, z: Int): TileEntity? {
        tileLookupCount++
        if (!chunkLoaded) tileLookupsWhileUnloaded++
        return tiles[Pos(x, y, z)]
    }
    override fun getBlockMetadata(x: Int, y: Int, z: Int): Int = metadata[Pos(x, y, z)] ?: 0
    override fun getBlock(x: Int, y: Int, z: Int): Block =
        if (tiles[Pos(x, y, z)] is TileUYQ21) BlockUYQ21 else otherBlock
    override fun blockExists(x: Int, y: Int, z: Int): Boolean = chunkLoaded && y in 0..255
    override fun canMineBlock(player: net.minecraft.entity.player.EntityPlayer, x: Int, y: Int, z: Int): Boolean =
        allowMine && deniedMineAt != mil.usn.asm.vector.Vec3I(x, y, z)
    override fun markBlockForUpdate(x: Int, y: Int, z: Int) = Unit
    override fun spawnEntityInWorld(entity: Entity): Boolean {
        entities[entity.entityId] = entity
        loadedEntityList.add(entity)
        return true
    }
    override fun getEntityByID(id: Int): Entity? = entities[id]
    override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
    override fun func_152379_p(): Int = 0
}
