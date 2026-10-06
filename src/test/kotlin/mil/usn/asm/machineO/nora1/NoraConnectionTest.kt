package mil.usn.asm.machineO.nora1

import cpw.mods.fml.relauncher.Side
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.TileCable
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk44.TileUYK44SatelliteTR
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.vector.Vec3I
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

class NoraConnectionTest {
    @Test
    fun `installed physical White and Gray links expose the actual NORA peer`() {
        val fixture = NoraPhysicalFixture()
        fixture.reconcile()
        assertSame(fixture.relay, fixture.nora.uykPort.connection?.slaveTile)
        assertSame(fixture.cd, fixture.relay.cdPort.connection?.slaveTile)
        assertSame(fixture.nora, fixture.cd.normalTileNora)
        assertTrue(fixture.cd.normalNoraEnabled)
        assertEquals(1, fixture.nora.portContainer.allPorts().first.size)
        assertEquals(0, fixture.nora.portContainer.allPorts().second.size)
        assertEquals(1, fixture.relay.portContainer.allPorts().first.size)
        assertEquals(1, fixture.relay.portContainer.allPorts().second.size)
        assertSame(fixture.relay.cdPort, fixture.relay.portContainer.allPorts().first.single())
        assertSame(fixture.relay.norPort, fixture.relay.portContainer.allPorts().second.single())
        assertEquals(5, fixture.cd.portContainer.allPorts().first.size)
        assertEquals(2, fixture.cd.portContainer.allPorts().second.size)
    }

    @Test
    fun `wrong signal and either physical break clear normal presence on reconciliation`() {
        val fixture = NoraPhysicalFixture()
        fixture.reconcile()
        fixture.replaceCable(1, CableKind.Gray)
        fixture.reconcile()
        assertNull(fixture.cd.normalTileNora)
        assertFalse(fixture.cd.normalNoraEnabled)
        assertTrue(fixture.relay.cdPort.hasConnection)
        fixture.replaceCable(1, CableKind.White)
        fixture.reconcile()
        assertSame(fixture.nora, fixture.cd.normalTileNora)

        fixture.replaceCable(3, CableKind.White)
        fixture.reconcile()
        assertNull(fixture.cd.normalTileNora)
        assertFalse(fixture.relay.cdPort.hasConnection)
        fixture.replaceCable(3, CableKind.Gray)
        fixture.reconcile()
        assertSame(fixture.nora, fixture.cd.normalTileNora)

        fixture.world.remove(1)
        fixture.reconcile()
        assertNull(fixture.cd.normalTileNora)
        assertFalse(fixture.cd.normalNoraEnabled)
        fixture.replaceCable(1, CableKind.White)
        fixture.reconcile()
        assertSame(fixture.nora, fixture.cd.normalTileNora)

        fixture.world.remove(3)
        fixture.reconcile()
        assertNull(fixture.cd.normalTileNora)
        assertFalse(fixture.cd.normalNoraEnabled)
        fixture.replaceCable(3, CableKind.Gray)
        fixture.reconcile()
        assertSame(fixture.nora, fixture.cd.normalTileNora)
    }

    @Test
    fun `removed invalidated and replaced installed peers do not survive reconciliation`() {
        val fixture = NoraPhysicalFixture()
        fixture.reconcile()
        val oldNora = fixture.nora
        fixture.world.remove(0)
        fixture.reconcile()
        assertTrue(oldNora.isInvalid)
        assertNull(fixture.cd.normalTileNora)
        fixture.nora = TileNORA()
        fixture.world.install(0, fixture.nora)
        fixture.parts.registerCableTickUpdate(fixture.nora)
        fixture.reconcile()
        assertSame(fixture.nora, fixture.cd.normalTileNora)
        assertNotSame(oldNora, fixture.cd.normalTileNora)

        val oldRelay = fixture.relay
        fixture.relay = TileUYK44SatelliteTR()
        fixture.world.install(2, fixture.relay)
        fixture.parts.registerCableTickUpdate(fixture.relay)
        fixture.reconcile()
        assertTrue(oldRelay.isInvalid)
        assertSame(fixture.nora, fixture.cd.normalTileNora)
        assertSame(fixture.relay, fixture.cd.satellitePort.masterTile)
    }

    @Test
    fun `both relay mode replacement paths remove old membership and return normal presence`() {
        TileEntity.addMapping(TileUYK44SatelliteTR::class.java, "TileUYK44SatelliteTR")
        val fixture = NoraPhysicalFixture()
        fixture.reconcile()
        val old = fixture.relay
        old.mode = UYK44Type.None
        fixture.reconcile()
        assertTrue(old.isInvalid)
        assertNull(fixture.cd.normalTileNora)
        assertFalse(fixture.cd.normalNoraEnabled)

        val none = fixture.world.at(2) as mil.usn.asm.machineI.uyk44.TileUYK44
        none.mode = UYK44Type.SatelliteTR
        fixture.relay = fixture.world.at(2) as TileUYK44SatelliteTR
        fixture.parts.registerCableTickUpdate(fixture.relay)
        fixture.reconcile()
        assertSame(fixture.nora, fixture.cd.normalTileNora)

        val pending = NBTTagCompound().also { fixture.relay.writeToNBT(it); it.setInteger("mode", UYK44Type.None.ordinal) }
        fixture.relay.readFromNBT(pending)
        val preReplacement = fixture.relay
        preReplacement.tryInitEntity()
        fixture.reconcile()
        assertTrue(preReplacement.isInvalid)
        assertNull(fixture.cd.normalTileNora)
    }

    @Test
    fun `base init registers NORA once and invalidation unregisters it`() {
        TickEventManager.resetCableTickUpdate(false)
        TickEventManager.resetCableTickUpdate(true)
        try {
            val fixture = NoraPhysicalFixture()
            assertEquals(0, TickEventManager.serverParts.cableTickUpdateListSize)
            fixture.nora.tryInitEntity()
            fixture.nora.tryInitEntity()
            assertEquals(1, TickEventManager.serverParts.cableTickUpdateListSize)
            fixture.nora.invalidate()
            assertEquals(0, TickEventManager.serverParts.cableTickUpdateListSize)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    @Test
    fun `world removal and separate reset clear populated device memberships`() {
        val unloaded = NoraPhysicalFixture()
        unloaded.reconcile()
        assertSame(unloaded.nora, unloaded.cd.normalTileNora)
        assertEquals(3, unloaded.parts.cableTickUpdateListSize)
        assertEquals(3, unloaded.parts.snapshotCableDevices().size)
        unloaded.parts.removeWorld(unloaded.world)
        assertEquals(0, unloaded.parts.cableTickUpdateListSize)
        assertTrue(unloaded.parts.snapshotCableDevices().isEmpty())

        val stopped = NoraPhysicalFixture()
        stopped.reconcile()
        assertEquals(3, stopped.parts.snapshotCableDevices().size)
        stopped.parts.resetCableTickUpdate()
        assertEquals(0, stopped.parts.cableTickUpdateListSize)
        assertTrue(stopped.parts.snapshotCableDevices().isEmpty())
        assertFalse(stopped.parts.needUpdate)
        // A retained old Tile object may still hold its port fields after whole-world clear;
        // the registry and any newly restored client graph no longer publish those objects.
    }
}

internal class NoraPhysicalFixture {
    val world = NoraPhysicalWorld()
    val parts = TickEventManager.SidedParts(Side.SERVER)
    var nora = TileNORA()
    var relay = TileUYK44SatelliteTR()
    val cd = TileUYK43_CD()
    private var white = TileCable(Vec3I(1, 64, 0), CableKind.White)
    private var gray = TileCable(Vec3I(3, 64, 0), CableKind.Gray)

    init {
        world.install(0, nora)
        world.install(1, white)
        world.install(2, relay)
        world.install(3, gray)
        world.install(4, cd)
        parts.registerCableTickUpdate(nora)
        parts.registerCableTickUpdate(relay)
        parts.registerCableTickUpdate(cd)
        parts.registerCable(white)
        parts.registerCable(gray)
    }

    fun reconcile() {
        parts.setUpdate()
        parts.updateCable()
    }

    fun replaceCable(x: Int, kind: CableKind) {
        val replacement = TileCable(Vec3I(x, 64, 0), kind)
        world.install(x, replacement)
        parts.registerCable(replacement)
        if (x == 1) white = replacement else gray = replacement
    }
}

internal class NoraPhysicalWorld : World(null, "nora-physical", WorldProviderSurface(),
    WorldSettings(0L, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT), Profiler()) {
    private val tiles = mutableMapOf<Int, TileEntity>()
    private val block = object : Block(Material.rock) {}
    init { isRemote = false }

    fun at(x: Int): TileEntity? = tiles[x]
    fun install(x: Int, tile: TileEntity) { setTileEntity(x, 64, 0, tile) }
    fun remove(x: Int) { tiles.remove(x)?.invalidate() }

    override fun setTileEntity(x: Int, y: Int, z: Int, tile: TileEntity) {
        tiles.put(x, tile)?.invalidate()
        tile.setWorldObj(this)
        tile.xCoord = x; tile.yCoord = y; tile.zCoord = z
        tile.validate()
    }
    override fun getTileEntity(x: Int, y: Int, z: Int): TileEntity? = if (y == 64 && z == 0) tiles[x] else null
    override fun getBlock(x: Int, y: Int, z: Int): Block = block
    override fun markBlockForUpdate(x: Int, y: Int, z: Int) = Unit
    override fun createChunkProvider(): IChunkProvider = throw UnsupportedOperationException()
    override fun getEntityByID(id: Int): Entity? = null
    override fun func_152379_p(): Int = 0
}
