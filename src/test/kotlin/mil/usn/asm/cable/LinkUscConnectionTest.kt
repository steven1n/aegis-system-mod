package mil.usn.asm.cable

import cpw.mods.fml.relauncher.Side
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.serializer.CableStateCodec
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.vector.Vec3I
import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class LinkUscConnectionTest {
    @AfterEach fun cleanup() {
        TickEventManager.resetCableTickUpdate(false)
        TickEventManager.resetCableTickUpdate(true)
    }

    private class Fixture(
        cdLinkCableKind: CableKind = CableKind.Gray,
        linkBridgeCableKind: CableKind = CableKind.Gray,
        bridgeUscCableKind: CableKind = CableKind.White,
    ) {
        val world = UYQTestWorld()
        val parts = TickEventManager.SidedParts(Side.SERVER)
        val cd = TileUYK43_CD()
        val link = TileUYK43_LINK()
        val bridge = TileUYK44DataLINK11()
        val usc = TileUSC42()
        val devices: List<CableDevice> = listOf(cd, link, bridge, usc)

        init {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
            devices.forEachIndexed { index, tile ->
                val installed = tile as CustomTileEntity
                world.install(index * 2, 64, 0, installed)
                if (installed is TileUYK44DataLINK11) TickEventManager.serverParts.registerCableTickUpdate(installed)
                else installed.tryInitEntity()
                parts.registerCableTickUpdate(tile)
            }
            cable(1, cdLinkCableKind)
            cable(3, linkBridgeCableKind)
            cable(5, bridgeUscCableKind)
        }

        fun cable(x: Int, kind: CableKind) {
            val cable = TileCable(Vec3I(x, 64, 0), kind)
            world.install(x, 64, 0, cable)
            parts.registerCable(cable)
        }

        fun reconcile() {
            parts.setUpdate()
            parts.updateCable()
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test fun `installed server route connects exact three reciprocal legs and powers NORMAL graph`() {
        val f = Fixture()
        assertEquals(4, TickEventManager.serverParts.cableTickUpdateListSize)
        f.reconcile()
        assertSame(f.link, f.cd.linkPort.connection?.slaveTile)
        assertSame(f.bridge, f.link.uyk44Port.masterTile)
        assertSame(f.usc, f.bridge.usc42Port.masterTile)
        assertSame(f.bridge, f.usc.uykPort.connection?.slaveTile)
        assertSame(f.usc, f.link.tileUSC42)
        assertFalse(f.link.usc42Enabled)
        assertEquals(listOf(f.usc), f.cd.getNormalPowerTiles())
        f.usc.power = true
        assertTrue(f.link.usc42Enabled)
        assertEquals(setOf(SignalKind.White), f.usc.info.connectableSignals)
        assertEquals(setOf(SignalKind.Gray, SignalKind.White), f.bridge.info.connectableSignals)
    }

    @Test fun `installed Black cable on all three legs preserves reciprocal USC power route`() {
        val f = Fixture(CableKind.Black, CableKind.Black, CableKind.Black)
        f.reconcile()

        assertSame(f.link, f.cd.linkPort.connection?.slaveTile)
        assertSame(f.cd, f.link.cdPort.masterTile)
        assertSame(f.link, f.bridge.uyk43Port.connection?.slaveTile)
        assertSame(f.bridge, f.link.uyk44Port.masterTile)
        assertSame(f.bridge, f.usc.uykPort.connection?.slaveTile)
        assertSame(f.usc, f.bridge.usc42Port.masterTile)
        assertEquals(SignalKind.Gray, f.cd.linkPort.connection?.signalKind)
        assertEquals(SignalKind.Gray, f.bridge.uyk43Port.connection?.signalKind)
        assertEquals(SignalKind.White, f.usc.uykPort.connection?.signalKind)
        assertSame(f.usc, f.link.tileUSC42)
        assertEquals(listOf(f.usc), f.cd.getNormalPowerTiles())
        f.usc.power = true
        assertTrue(f.link.usc42Enabled)
    }

    @Test fun `wrong physical kind never creates the White leg and restoration follows new two-slot shape`() {
        val f = Fixture()
        f.world.remove(5, 64, 0)
        f.cable(5, CableKind.Gray)
        f.reconcile()
        assertNull(f.bridge.usc42Port.masterTile)
        assertEquals(emptyList<net.minecraft.tileentity.TileEntity>(), f.cd.getNormalPowerTiles())

        f.world.remove(5, 64, 0)
        f.cable(5, CableKind.White)
        f.reconcile()
        val bytes = CableStateCodec.encode(f.devices)
        val clientWorld = UYQTestWorld(remote = true)
        val mirrored: List<CableDevice> = listOf(TileUYK43_CD(), TileUYK43_LINK(), TileUYK44DataLINK11(), TileUSC42())
        mirrored.forEachIndexed { index, tile -> clientWorld.installLogical(index * 2, 64, 0, tile as net.minecraft.tileentity.TileEntity) }
        CableStateCodec.apply(bytes, mirrored) { pos -> clientWorld.getTileEntity(pos.x, pos.y, pos.z) as? CableDevice }
        assertSame(mirrored[3], (mirrored[1] as TileUYK43_LINK).tileUSC42)
        CableStateCodec.apply(CableStateCodec.encode(emptyList<CableDevice>()), mirrored) { pos ->
            clientWorld.getTileEntity(pos.x, pos.y, pos.z) as? CableDevice
        }
        assertNull((mirrored[1] as TileUYK43_LINK).tileUSC42)
    }

    @Test fun `mode replacement and chunk retirement clear only old owned connections`() {
        val f = Fixture()
        f.reconcile()
        f.link.mode = UYK43Type.None
        assertTrue(f.link.isInvalid)
        assertNull(f.cd.linkPort.connection)
        assertNull(f.bridge.uyk43Port.connection)
        val replacement = TileUYK43_LINK()
        f.world.install(2, 64, 0, replacement)
        replacement.tryInitEntity()
        f.parts.registerCableTickUpdate(replacement)
        f.reconcile()
        assertSame(replacement, f.cd.linkPort.connection?.slaveTile)
        assertSame(replacement, f.bridge.uyk43Port.connection?.slaveTile)
        f.link.onChunkUnload()
        assertSame(replacement, f.cd.linkPort.connection?.slaveTile, "old retirement cannot remove replacement")
        f.bridge.mode = UYK44Type.None
        assertNull(f.usc.uykPort.connection)
        assertNull(replacement.uyk44Port.connection)
    }

    @Test fun `both relay subclasses delegate pending NBT mode replacement to installed parent lifecycle`() {
        val world = UYQTestWorld()
        val oldBridge = TileUYK44DataLINK11()
        oldBridge.readFromNBT(NBTTagCompound().apply { setInteger("mode", UYK44Type.None.ordinal) })
        world.install(0, 64, 0, oldBridge)
        oldBridge.tryInitEntity()
        assertTrue(oldBridge.isInvalid)
        assertEquals(UYK44Type.None, (world.getTileEntity(0, 64, 0) as mil.usn.asm.machineI.uyk44.TileUYK44).mode)
        assertFalse(world.getTileEntity(0, 64, 0) is TileUYK44DataLINK11)

        val oldLink = TileUYK43_LINK()
        oldLink.readFromNBT(NBTTagCompound().apply { setInteger("mode", UYK43Type.None.ordinal) })
        world.install(2, 64, 0, oldLink)
        oldLink.tryInitEntity()
        oldLink.onUpdate()
        assertTrue(oldLink.isInvalid)
        assertEquals(UYK43Type.None, (world.getTileEntity(2, 64, 0) as mil.usn.asm.machineI.uyk43.TileUYK43).mode)
        assertFalse(world.getTileEntity(2, 64, 0) is TileUYK43_LINK)
        assertNull(oldLink.cdPort.connection)
        assertNull(oldLink.uyk44Port.connection)
    }

    @Test fun `initialized LINK and USC chunk retirement unregisters and detaches without touching replacement`() {
        val f = Fixture()
        assertTrue(f.link.isInited)
        assertTrue(f.usc.isInited)
        assertFalse(f.bridge.isInited, "headless fixture registers DataLINK11 without its Forge packet init")
        assertEquals(4, TickEventManager.serverParts.cableTickUpdateListSize)

        Connection(f.cd.linkPort, f.link.cdPort, SignalKind.Gray)
        Connection(f.usc.uykPort, f.bridge.usc42Port, SignalKind.White)
        f.link.onChunkUnload()
        f.usc.onChunkUnload()
        assertNull(f.cd.linkPort.connection)
        assertNull(f.bridge.usc42Port.connection)
        assertEquals(2, TickEventManager.serverParts.cableTickUpdateListSize)

        val replacement = TileUSC42()
        f.world.install(6, 64, 0, replacement)
        replacement.tryInitEntity()
        assertTrue(replacement.isInited)
        assertEquals(3, TickEventManager.serverParts.cableTickUpdateListSize)
        f.usc.onChunkUnload()
        assertEquals(3, TickEventManager.serverParts.cableTickUpdateListSize)
    }
}
