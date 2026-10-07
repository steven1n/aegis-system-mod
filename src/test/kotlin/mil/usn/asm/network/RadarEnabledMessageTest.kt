package mil.usn.asm.network

import io.netty.buffer.Unpooled
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.enums.ActsMode
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.network.tileSync.RadarEnabledMessage
import mil.usn.asm.network.tileSync.RequestRadarEnabledMessage
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class RadarEnabledMessageTest {
    private fun apply(
        world: UYQTestWorld,
        tile: net.minecraft.tileentity.TileEntity?,
        enabled: Boolean,
        currentWorld: () -> net.minecraft.world.World? = { world },
        normalAddress: Boolean = true,
        tick: Long = 80L,
        markChanged: (TileUYK43_CD) -> Unit = {},
    ): Boolean = RadarEnabledMessage.applyClientReceipt(
        receiptWorld = world,
        currentWorld = currentWorld,
        radarEnabled = enabled,
        normalAddress = normalAddress,
        resolve = { tile },
        clientTick = { tick },
        markChanged = markChanged,
    )

    @Test
    fun `client receipt captures absent or unavailable world safely`() {
        assertNull(RadarEnabledMessage.safeClientWorld { null })
        assertNull(RadarEnabledMessage.safeClientWorld { error("client world unavailable") })
    }

    @Test
    fun `invalid queued context fails closed and unavailable client tick does not fabricate a marker`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        world.install(4, 65, 9, cd)
        assertFalse(apply(world, cd, true, currentWorld = { error("world changed") }))
        assertFalse(cd._radarEnabledCli)
        assertNull(cd.lastRadarObservation)

        assertFalse(RadarEnabledMessage.applyClientReceipt(
            receiptWorld = world,
            currentWorld = { world },
            radarEnabled = true,
            normalAddress = true,
            resolve = { error("resolver unavailable") },
            clientTick = { 80L },
            markChanged = {},
        ))
        assertFalse(cd._radarEnabledCli)

        assertTrue(apply(world, cd, true, tick = 79L))
        assertEquals(TileUYK43_CD.RadarObservation(true, 79L), cd.lastRadarObservation)
        assertTrue(RadarEnabledMessage.applyClientReceipt(
            receiptWorld = world,
            currentWorld = { world },
            radarEnabled = false,
            normalAddress = true,
            resolve = { cd },
            clientTick = { error("client tick unavailable") },
            markChanged = {},
        ))
        assertFalse(cd._radarEnabledCli, "legacy Boolean still applies")
        assertTrue(cd.updateLI)
        assertNull(cd.lastRadarObservation, "an unstamped NORMAL apply clears the stale marker and remains Unknown")
    }

    @Test
    fun `normal framing remains one boolean after the existing tile header`() {
        val tile = TileUYK43_CD().apply { xCoord = 4; yCoord = 65; zCoord = 9 }
        val responseBytes = Unpooled.buffer()
        RadarEnabledMessage(tile, true).toBytes(responseBytes)
        assertEquals(14, responseBytes.readableBytes())
        val decoded = RadarEnabledMessage().apply { fromBytes(responseBytes) }
        assertEquals(tile.pos, decoded.pos)

        val requestBytes = Unpooled.buffer()
        RequestRadarEnabledMessage(tile).toBytes(requestBytes)
        assertEquals(13, requestBytes.readableBytes())
        RequestRadarEnabledMessage().apply { fromBytes(requestBytes) }

        val trailing = Unpooled.buffer().writeInt(4).writeInt(65).writeInt(9).writeBoolean(false)
            .writeBoolean(true).writeByte(1)
        assertThrows(IllegalArgumentException::class.java) { RadarEnabledMessage().fromBytes(trailing) }
    }

    @Test
    fun `real production applier distinguishes received true and false from default false`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        world.install(4, 65, 9, cd)

        assertFalse(cd._radarEnabledCli)
        assertNull(cd.lastRadarObservation, "raw default false is not a receipt")
        val dirty = mutableListOf<TileUYK43_CD>()
        assertTrue(apply(world, cd, true, tick = 81L, markChanged = dirty::add))
        assertTrue(cd._radarEnabledCli)
        assertEquals(TileUYK43_CD.RadarObservation(true, 81L), cd.lastRadarObservation)
        assertTrue(cd.updateLI)
        assertEquals(listOf(cd), dirty, "the production apply seam invokes the unchanged dirty callback")

        cd.updateLI = false
        assertTrue(apply(world, cd, false, tick = 93L, markChanged = dirty::add))
        assertFalse(cd._radarEnabledCli)
        assertEquals(TileUYK43_CD.RadarObservation(false, 93L), cd.lastRadarObservation)
        assertTrue(cd.updateLI, "legacy UI invalidation remains")
    }

    @Test
    fun `production applier denies missing wrong family invalid unloaded server and world switch`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        world.install(4, 65, 9, cd)
        assertFalse(apply(world, null, true))
        assertFalse(apply(world, TileUYK43_SPY1D(), true))
        assertNull(cd.lastRadarObservation)

        cd.invalidate()
        assertFalse(apply(world, cd, true), "invalid target")
        assertNull(cd.lastRadarObservation)

        val unloadedWorld = UYQTestWorld(remote = true)
        val unloadedCD = TileUYK43_CD()
        unloadedWorld.install(1, 64, 1, unloadedCD)
        unloadedWorld.chunkLoaded = false
        assertFalse(apply(unloadedWorld, unloadedCD, true), "unloaded target")
        assertNull(unloadedCD.lastRadarObservation)
        unloadedWorld.tileLookupCount = 0
        assertNull(RadarEnabledMessage.resolveLoadedClientTile(unloadedWorld, mil.usn.asm.vector.Vec3I(1, 64, 1)))
        assertEquals(0, unloadedWorld.tileLookupCount, "the production resolver checks loaded state before world lookup")

        assertFalse(apply(world, TileUYK43_CD(), true, currentWorld = { UYQTestWorld(remote = true) }), "world changed")
        val server = UYQTestWorld(remote = false)
        val serverCd = TileUYK43_CD()
        server.install(4, 65, 9, serverCd)
        assertFalse(apply(server, serverCd, true), "wrong side")
        assertNull(serverCd.lastRadarObservation)
    }

    @Test
    fun `valid ACTS resolution retains legacy boolean effects without NORMAL observation`() {
        val host = UYQTestWorld(remote = true)
        val acts = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        acts.install(4, 65, 9, cd)

        assertTrue(apply(host, cd, true, currentWorld = { host }, normalAddress = false))
        assertTrue(cd._radarEnabledCli)
        assertTrue(cd.updateLI)
        assertNull(cd.lastRadarObservation)

        val actsModeCD = TileUYK43_CD().apply { actsMode = ActsMode.ACTS }
        host.install(6, 64, 6, actsModeCD)
        assertTrue(apply(host, actsModeCD, false, currentWorld = { host }, normalAddress = true))
        assertFalse(actsModeCD._radarEnabledCli)
        assertNull(actsModeCD.lastRadarObservation, "a NORMAL-address reply cannot become a NORMAL observation while ACTS is selected")
    }

    @Test
    fun `an old response resolved after replacement remains explicitly only last observed`() {
        val world = UYQTestWorld(remote = true)
        val replacement = TileUYK43_CD()
        world.install(4, 65, 9, replacement)

        // The unchanged wire has no generation. At the first safe client lookup, this is the
        // installed Tile; the apply is an observation on it, not proof of response correlation.
        assertTrue(apply(world, replacement, false, tick = 100L))
        assertEquals(TileUYK43_CD.RadarObservation(false, 100L), replacement.lastRadarObservation)
    }

    @Test
    fun `replacement after the safe client lookup is rejected before legacy fields change`() {
        val world = UYQTestWorld(remote = true)
        val old = TileUYK43_CD()
        val replacement = TileUYK43_CD()
        world.install(4, 65, 9, old)
        var firstLookup = true
        val applied = RadarEnabledMessage.applyClientReceipt(
            receiptWorld = world,
            currentWorld = { world },
            radarEnabled = true,
            normalAddress = true,
            resolve = {
                if (firstLookup) {
                    firstLookup = false
                    world.install(4, 65, 9, replacement)
                    old
                } else replacement
            },
            clientTick = { 101L },
            markChanged = {},
        )
        assertFalse(applied)
        assertFalse(old._radarEnabledCli)
        assertFalse(replacement._radarEnabledCli)
        assertNull(replacement.lastRadarObservation)
    }
}
