package mil.usn.asm.network

import io.netty.buffer.Unpooled
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.network.tileSync.PowerMessage
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.vector.Vec3I
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File

class SPYPowerObservationMessageTest {
    @Test
    fun `normal production apply requires loaded live exact SPY and records only after setter`() {
        val world = UYQTestWorld(remote = true)
        val terminal = TileUYK43_SPY1D()
        world.install(4, 65, 9, terminal)
        val pos = Vec3I(4, 65, 9)
        var resolutions = 0
        val changed = mutableListOf<net.minecraft.tileentity.TileEntity>()
        assertTrue(PowerMessage.applyQueuedNormalClientReceipt(
            world, { world }, pos, true,
            { resolutions++; world.getTileEntity(4, 65, 9) },
            { 101L }, changed::add,
        ))
        assertTrue(terminal.power)
        assertEquals(TileUYK43_SPY1D.PowerObservation(true, 101), terminal.lastPowerObservation)
        assertEquals(2, resolutions, "the apply seam rechecks installed identity")
        assertEquals(listOf(terminal), changed)

        world.chunkLoaded = false
        var lookedUp = false
        assertFalse(PowerMessage.applyQueuedNormalClientReceipt(
            world, { world }, pos, false,
            { lookedUp = true; terminal }, { 102L }, changed::add,
        ))
        assertFalse(lookedUp, "loaded gate precedes initial lookup")
        assertTrue(terminal.power)
        assertEquals(TileUYK43_SPY1D.PowerObservation(true, 101), terminal.lastPowerObservation)
        assertEquals(0, world.tileLookupsWhileUnloaded)
    }

    @Test
    fun `normal dispatch rejects replacement and leaves other loaded power consumers on legacy effects`() {
        val world = UYQTestWorld(remote = true)
        val old = TileUYK43_SPY1D()
        val replacement = TileUYK43_SPY1D()
        world.install(4, 65, 9, old)
        var first = true
        val dirty = mutableListOf<net.minecraft.tileentity.TileEntity>()
        assertFalse(PowerMessage.applyQueuedNormalClientReceipt(
            world, { world }, Vec3I(4, 65, 9), true,
            {
                if (first) {
                    first = false
                    world.install(4, 65, 9, replacement)
                    old
                } else replacement
            }, { 103L }, dirty::add,
        ))
        assertFalse(old.power)
        assertFalse(replacement.power)
        assertNull(replacement.lastPowerObservation)

        val radar = TileSPY1DV5()
        world.installLogical(8, 65, 9, radar)
        assertTrue(PowerMessage.applyQueuedNormalClientReceipt(
            world, { world }, Vec3I(8, 65, 9), true,
            { world.getTileEntity(8, 65, 9) }, { 104L }, dirty::add,
        ))
        assertTrue(radar.power)
        assertEquals(1, dirty.count { it === radar })
    }

    @Test
    fun `normal 69 rejects a SPY terminal whose current mode is not SPY1 before mutation`() {
        val world = UYQTestWorld(remote = true)
        val wrongMode = TileUYK43_SPY1D().apply { mode = UYK43Type.None }
        world.installLogical(4, 65, 9, wrongMode)
        var dirtied = false
        assertFalse(PowerMessage.applyQueuedNormalClientReceipt(
            world, { world }, Vec3I(4, 65, 9), true,
            { world.getTileEntity(4, 65, 9) }, { 105L }, { dirtied = true },
        ))
        assertFalse(wrongMode.power)
        assertNull(wrongMode.lastPowerObservation)
        assertFalse(dirtied)
    }

    @Test
    fun `normal 69 preserves valid loaded UYQ21 legacy power application`() {
        val world = UYQTestWorld(remote = true)
        val control = TileUYQ21()
        world.installLogical(6, 65, 9, control)
        var marked = 0
        assertTrue(PowerMessage.applyQueuedNormalClientReceipt(
            world, { world }, Vec3I(6, 65, 9), true,
            { world.getTileEntity(6, 65, 9) }, { 106L }, { assertSame(control, it); marked++ },
        ))
        assertTrue(control.power)
        assertEquals(1, marked)
    }

    @Test
    fun `normal 69 rejects null invalid failed lookup foreign and server contexts`() {
        val world = UYQTestWorld(remote = true)
        val tile = TileUYK43_SPY1D()
        world.installLogical(4, 65, 9, tile)
        val pos = Vec3I(4, 65, 9)
        var marked = 0
        fun apply(
            receipt: net.minecraft.world.World = world,
            current: () -> net.minecraft.world.World? = { world },
            resolve: () -> net.minecraft.tileentity.TileEntity? = { tile },
        ) =
            PowerMessage.applyQueuedNormalClientReceipt(
                receipt, current, pos, true, resolve, { 107L }, { marked++ },
            )

        assertFalse(apply(resolve = { null }), "null target")
        tile.invalidate()
        assertFalse(apply(), "invalid target")
        val valid = TileUYK43_SPY1D().also { world.installLogical(4, 65, 9, it) }
        assertFalse(apply(resolve = { error("lookup failed") }), "failed resolver")

        val foreign = UYQTestWorld(remote = true)
        val foreignTile = TileUYK43_SPY1D().also { foreign.installLogical(4, 65, 9, it) }
        assertFalse(apply(resolve = { foreignTile }), "foreign-world Tile")
        assertFalse(apply(receipt = UYQTestWorld(remote = false), resolve = { valid }), "server receipt world")
        assertFalse(apply(current = { foreign }, resolve = { valid }), "current world changed")
        assertFalse(valid.power)
        assertNull(valid.lastPowerObservation)
        assertEquals(0, marked)
    }

    @Test
    fun `existing handler and GUI call the production request and apply seams`() {
        val packet = File("src/main/kotlin/mil/usn/asm/network/tileSync/PowerMessage.kt").readText()
        val gui = File("src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt").readText()
        val clientDispatch = packet.substringAfter("Side.CLIENT -> {").substringBefore("else -> Unit")
        val updateScreen = gui.substringAfter("override fun updateScreen()")
            .substringBefore("override fun onGuiClosed()")
        assertTrue(clientDispatch.contains("applyQueuedNormalClientReceipt("))
        assertTrue(clientDispatch.contains("resolveLoadedClientPowerTile(receiptWorld, message.pos)"))
        assertTrue(updateScreen.contains("dispatchCDSpyPowerReadOnEntry("))
        assertTrue(updateScreen.contains("RPowerMessage(terminal)"))
        assertTrue(updateScreen.contains("dispatchCDRadarReadOnEntry("), "the existing radar read is retained")
    }

    @Test
    fun `unavailable clock keeps legacy power but clears marker and ACTS never records NORMAL receipt`() {
        val world = UYQTestWorld(remote = true)
        val terminal = TileUYK43_SPY1D()
        world.install(4, 65, 9, terminal)
        terminal.recordPowerObservation(true, 20)
        assertTrue(PowerMessage.applyQueuedNormalClientReceipt(
            world, { world }, Vec3I(4, 65, 9), false,
            { terminal }, { error("clock unavailable") }, {},
        ))
        assertFalse(terminal.power)
        assertNull(terminal.lastPowerObservation)

        terminal.power = true
        terminal.recordPowerObservation(true, 21)
        assertTrue(PowerMessage.applyLegacyClientReceipt(world, { world }, false, { terminal }, {}))
        assertFalse(terminal.power)
        assertNull(terminal.lastPowerObservation, "legacy ACTS setter cannot create a NORMAL marker")
    }

    @Test
    fun `normal receipt records only after changed notification succeeds`() {
        val world = UYQTestWorld(remote = true)
        val terminal = TileUYK43_SPY1D()
        world.install(4, 65, 9, terminal)
        terminal.power = false
        terminal.recordPowerObservation(false, 19)

        val failure = assertThrows(IllegalStateException::class.java) {
            PowerMessage.applyQueuedNormalClientReceipt(
                world, { world }, Vec3I(4, 65, 9), true,
                { terminal }, { 20L },
                {
                    assertNull(terminal.lastPowerObservation, "the setter clears the prior marker")
                    throw IllegalStateException("notification failed")
                },
            )
        }

        assertEquals("notification failed", failure.message)
        assertTrue(terminal.power, "legacy power application precedes its notification")
        assertNull(terminal.lastPowerObservation, "failed notification must not qualify a receipt")
    }

    @Test
    fun `69 and 71 retain existing normal framing`() {
        val tile = TileUYK43_SPY1D().apply { xCoord = 4; yCoord = 65; zCoord = 9 }
        val power = Unpooled.buffer()
        PowerMessage(tile, true).toBytes(power)
        assertEquals(14, power.readableBytes())
        assertTrue(PowerMessage().apply { fromBytes(power) }.power)

        val request = Unpooled.buffer()
        RPowerMessage(tile).toBytes(request)
        assertEquals(13, request.readableBytes())
        RPowerMessage().fromBytes(request)
    }
}
