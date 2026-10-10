package mil.usn.asm.diagnostics

import cpw.mods.fml.relauncher.Side
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.TileCable
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Characterizes the real-save coordinates/metadata without loading or modifying that World. */
class KI022NativeLoadDiagnosticTest {
    @Test
    fun `loaded default cable reads cached field not saved black metadata`() {
        TickEventManager.resetCableTickUpdate(false)
        val world = UYQTestWorld()
        val console = TileUYQ21()
        val ads = TileUYK43_ADS()
        val cd = TileUYK43_CD()
        val nearCable = TileCable()
        val farCable = TileCable()
        val parts = TickEventManager.SidedParts(Side.SERVER)

        try {
            console.readFromNBT(NBTTagCompound().also {
                it.setInteger("mode", 0)
                it.setBoolean("power", true)
            })
            fun restoreCable(tile: TileCable, x: Int, y: Int, z: Int) {
                tile.readFromNBT(NBTTagCompound().also {
                    it.setInteger("x", x)
                    it.setInteger("y", y)
                    it.setInteger("z", z)
                })
            }
            restoreCable(nearCable, 1160, 56, -174)
            restoreCable(farCable, 1162, 56, -174)

            // Coordinates and metadata match the affected save's Tile_Fire/ADS/C&D route.
            world.installLogical(1160, 57, -174, console)
            world.installLogical(1161, 56, -174, ads)
            world.installLogical(1163, 56, -174, cd)
            world.installLogical(1160, 56, -174, nearCable)
            world.installLogical(1162, 56, -174, farCable)
            world.metadata(1160, 56, -174, CableKind.Black.ordinal)
            world.metadata(1162, 56, -174, CableKind.Black.ordinal)

            assertEquals(-1, nearCable.blockMetadata)
            assertEquals(-1, farCable.blockMetadata)
            assertEquals(CableKind.White, nearCable.kind)
            assertEquals(CableKind.White, farCable.kind)
            assertTrue(SignalKind.Gray !in nearCable.carriedSignals)

            parts.registerCable(nearCable)
            parts.registerCable(farCable)
            parts.registerCableTickUpdate(console)
            parts.registerCableTickUpdate(ads)
            parts.registerCableTickUpdate(cd)
            parts.updateCable()
            assertNull(console.tileCD)
            assertTrue(!console.adsPort.hasConnection)
            assertTrue(!cd.adsPort.hasConnection)

            // Control: Forge's metadata getter populates the same Tile cache.
            assertEquals(CableKind.Black.ordinal, nearCable.getBlockMetadata())
            assertEquals(CableKind.Black.ordinal, farCable.getBlockMetadata())
            assertEquals(CableKind.Black, nearCable.kind)
            assertEquals(CableKind.Black, farCable.kind)
            parts.setUpdate()
            parts.updateCable()
            assertSame(ads, console.adsPort.connection?.slaveTile)
            assertSame(ads, cd.adsPort.connection?.slaveTile)
            assertSame(cd, console.tileCD)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }
}
