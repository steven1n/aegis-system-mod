package mil.usn.asm.gui

import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.vector.Vec3I
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import net.minecraft.client.gui.GuiButton
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File
import java.util.BitSet

class UYKModeSelectionGuiTest {
    @Test
    fun `real button ids use original UYK43 and UYK44 radio layouts and labels`() {
        assertEquals(
            listOf("ADS", "C&D", "SPY-1", "WCS", "LINK", "GunFCS", "BMD", "ACTS"),
            UYKModeSelectionState.uyk43Buttons.map { it.label },
        )
        assertEquals(
            listOf(10, 35, 60, 85, 110, 135, 160, 185).map { 20 to it },
            UYKModeSelectionState.uyk43Buttons.map { it.x to it.y },
        )
        assertEquals(
            listOf("LAMPS", "VLA", "SatelliteTR", "SurfaceRadar", "DataLINK11", "DataLINK4A",
                "HarpoonMissile", "TomahawkMissile", "MissileVLS", "GunFCS", "MissileFCS", "CIWS"),
            UYKModeSelectionState.uyk44Buttons.map { it.label },
        )
        assertEquals(
            (0..11).map { 20 + 70 * (it / 4) to 10 + 30 * (it % 4) },
            UYKModeSelectionState.uyk44Buttons.map { it.x to it.y },
        )
        assertTrue((UYK43Type.values().drop(1).map { it.ordinal }) == UYKModeSelectionState.uyk43Buttons.map { it.mode.ordinal })
        assertTrue((UYK44Type.values().drop(1).map { it.ordinal }) == UYKModeSelectionState.uyk44Buttons.map { it.mode.ordinal })
    }

    @Test
    fun `Forge button callback mapping selects a new mode and selected mode requests None`() {
        fun button(mode: Enum<*>) = GuiButton(mode.ordinal, 0, 0, 60, 20, mode.name)

        val spyButton = button(UYK43Type.SPY1)
        assertEquals(UYK43Type.SPY1, UYKModeSelectionState.requestForButton(
            spyButton, UYKModeSelectionState.uyk43Buttons, UYK43Type.None, UYK43Type.None,
        ))
        assertEquals(UYK43Type.None, UYKModeSelectionState.requestForButton(
            spyButton, UYKModeSelectionState.uyk43Buttons, UYK43Type.SPY1, UYK43Type.None,
        ))

        val radarButton = button(UYK44Type.SurfaceRadar)
        val requests = mutableListOf<UYK44Type>()
        UYKModeSelectionState.dispatchButtonRequest(
            radarButton, UYKModeSelectionState.uyk44Buttons, UYK44Type.None, UYK44Type.None, requests::add,
        )
        UYKModeSelectionState.dispatchButtonRequest(
            radarButton, UYKModeSelectionState.uyk44Buttons, UYK44Type.SurfaceRadar, UYK44Type.None, requests::add,
        )
        assertEquals(listOf(UYK44Type.SurfaceRadar, UYK44Type.None), requests)
        assertTrue(UYKModeSelectionState.isSelected(UYK44Type.SurfaceRadar, UYK44Type.SurfaceRadar))
        assertFalse(UYKModeSelectionState.isSelected(UYK44Type.None, UYK44Type.SurfaceRadar))
        radarButton.enabled = false
        UYKModeSelectionState.dispatchButtonRequest(
            radarButton, UYKModeSelectionState.uyk44Buttons, UYK44Type.None, UYK44Type.None, requests::add,
        )
        assertEquals(2, requests.size)
        assertNull(UYKModeSelectionState.requestForButton(
            GuiButton(10_000, 0, 0, 60, 20, "unknown"),
            UYKModeSelectionState.uyk44Buttons, UYK44Type.None, UYK44Type.None,
        ))
    }

    @Test
    fun `spy display preserves original metadata BitSet deduplicates and filters invalid faces`() {
        assertEquals(BitSet().apply { set(0); set(2); set(3) }, UYKModeSelectionState.facingBits(listOf(0, 2, 3, 2, -1, 4)))
        assertEquals("{0, 2, 3}", UYKModeSelectionState.facingBits(listOf(0, 2, 3, 2, -1, 4)).toString())
        assertEquals("{}", UYKModeSelectionState.facingBits(emptyList()).toString())
    }

    @Test
    fun `spy projection reads only connected accepted same-world installed peers and deduplicates facings`() {
        val world = UYQTestWorld()
        val otherWorld = UYQTestWorld()
        val terminal = TileUYK43_SPY1D()
        world.install(0, 64, 0, terminal)
        val peers = listOf(
            TileSPY1DV5().also { world.install(1, 64, 0, it, facing = 0) },
            TileSPY1DV5().also { world.install(2, 64, 0, it, facing = 2) },
            TileSPY1DV5().also { world.install(3, 64, 0, it, facing = 2) },
        )
        peers.forEach { Connection(it.uykPort, terminal.availableRadarPort(), SignalKind.Gray) }
        val foreign = TileSPY1DV5().also { otherWorld.install(4, 64, 0, it, facing = 3) }
        Connection(foreign.uykPort, terminal.availableRadarPort(), SignalKind.Gray)

        assertEquals("{0, 2}", UYKModeSelectionState.facingBitsForLoadedPeers(world, terminal.spy1dPorts).toString())
        world.remove(1, 64, 0)
        assertEquals("{2}", UYKModeSelectionState.facingBitsForLoadedPeers(world, terminal.spy1dPorts).toString())

        val twoFacingPorts = terminal.spy1dPorts.filter { it.masterTile?.getBlockMetadata() == 2 }
        twoFacingPorts.first().accept = false
        assertEquals("{2}", UYKModeSelectionState.facingBitsForLoadedPeers(world, terminal.spy1dPorts).toString())
        world.chunkLoaded = false
        assertEquals("{}", UYKModeSelectionState.facingBitsForLoadedPeers(world, terminal.spy1dPorts).toString())
        assertEquals(0, world.tileLookupsWhileUnloaded)
    }

    @Test
    fun `installed Tile resolution denies absent unloaded wrong-world wrong-family and invalid candidates`() {
        val world = UYQTestWorld()
        val otherWorld = UYQTestWorld()
        val position = Vec3I(2, 64, 3)
        val base = TileUYK43()
        world.install(position.x, position.y, position.z, base)
        fun resolve(playerWorld: net.minecraft.world.World = world, samePlayer: Boolean = true) =
            UYKModeSelectionState.resolveInstalledTile(playerWorld, world, samePlayer, position, TileUYK43::class.java)

        assertSame(base, resolve())
        assertNull(resolve(otherWorld), "player world boundary")
        assertNull(resolve(samePlayer = false), "replaced local player session")
        world.chunkLoaded = false
        assertNull(resolve(), "unloaded/missing position")
        assertEquals(0, world.tileLookupsWhileUnloaded, "do not lookup a Tile in an unloaded chunk")
        world.chunkLoaded = true

        val replacement = TileUYK43_SPY1D()
        world.install(position.x, position.y, position.z, replacement)
        assertSame(replacement, resolve(), "resolve the installed replacement rather than retaining the original Tile")
        world.install(position.x, position.y, position.z, TileUYK44SurfaceRadar())
        assertNull(resolve(), "wrong Tile family")
        val invalid = TileUYK43().also { world.install(position.x, position.y, position.z, it) }
        invalid.invalidate()
        assertNull(resolve(), "invalid Tile")
        world.remove(position.x, position.y, position.z)
        assertNull(resolve(), "missing Tile")
    }

    @Test
    fun `production input and installed-state guards are wired without refresh sends or local mutation`() {
        val source = File("src/main/kotlin/mil/usn/asm/gui/TileModeSelectionGui.kt").readText()
        val helper = File("src/main/kotlin/mil/usn/asm/gui/UYKModeSelectionState.kt").readText()
        val action = source.substringAfter("override fun actionPerformed(button: GuiButton)")
            .substringBefore("override fun updateScreen()")
        val refresh = source.substringAfter("private fun refreshFromInstalledTile()")
            .substringBefore("protected abstract fun modeOf")

        assertTrue(action.contains("dispatchButtonRequest(button, buttonSpecs, installed, noneMode)"))
        assertTrue(action.contains("sendMode(tile, requested)"))
        assertFalse(refresh.contains("sendMode"))
        assertFalse(Regex("(?<!R)\\bPowerMessage\\b").containsMatchIn(source), "no non-original Power69 control is added")
        assertTrue(source.contains("RPowerMessage(terminal)"), "only the existing read-only 71 is dispatched")
        assertFalse(source.contains("IPowerControlledByUser"))
        assertFalse(Regex("tile\\.mode\\s*=(?!=)").containsMatchIn(source))
        assertTrue(source.contains("player.worldObj, world, mc.thePlayer === player"))
        assertTrue(source.contains("resolveInstalledTile("))
        assertTrue(helper.contains("expectedWorld.getTileEntity(position.x, position.y, position.z)"))
        assertTrue(helper.contains("expectedType.isInstance(it)"))
        assertTrue(helper.contains("peer.worldObj !== world"))
        assertTrue(helper.contains("world.getTileEntity(peer.xCoord, peer.yCoord, peer.zCoord) !== peer"))
        assertTrue(source.contains("Loaded peers only"))
        assertTrue(source.contains("Mode page not restored"))
    }
}
