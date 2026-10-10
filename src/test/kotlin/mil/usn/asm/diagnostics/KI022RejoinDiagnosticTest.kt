package mil.usn.asm.diagnostics

import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.serializer.CableStateCodec
import mil.usn.asm.machineI.uyk43.BlockUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQ21Mode
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Diagnostic characterization only; passing tests record mechanisms and are not acceptance. */
class KI022RejoinDiagnosticTest {
    @Test
    fun `matching snapshot before restored UYK modes misses route until fresh snapshot`() {
        val serverWorld = UYQTestWorld(remote = false)
        val serverConsole = TileUYQ21().apply { mode = UYQ21Mode.Missile }
        val serverAds = TileUYK43_ADS()
        val serverCd = TileUYK43_CD()
        serverWorld.installLogical(0, 64, 0, serverConsole)
        serverWorld.installLogical(2, 64, 0, serverAds)
        serverWorld.installLogical(4, 64, 0, serverCd)
        Connection(serverConsole.adsPort, serverAds.uyq21Ports.availablePort(), SignalKind.Gray)
        Connection(serverCd.adsPort, serverAds.cdPort, SignalKind.Gray)
        assertSame(serverCd, serverConsole.tileCD, "control: authoritative server graph resolves C&D")
        val serverDevices: List<CableDevice> = listOf(serverConsole, serverAds, serverCd)
        val snapshot = CableStateCodec.encode(serverDevices)

        val clientWorld = UYQTestWorld(remote = true)
        val clientConsole = TileUYQ21().apply {
            readFromNBT(NBTTagCompound().also { it.setInteger("mode", UYQ21Mode.Missile.id) })
        }
        val clientAdsPlaceholder = TileUYK43()
        val clientCdPlaceholder = TileUYK43()
        clientAdsPlaceholder.readFromNBT(NBTTagCompound().also { it.setInteger("mode", UYK43Type.ADS.ordinal) })
        clientCdPlaceholder.readFromNBT(NBTTagCompound().also { it.setInteger("mode", UYK43Type.CD.ordinal) })
        clientWorld.installLogical(0, 64, 0, clientConsole)
        clientWorld.installLogical(2, 64, 0, clientAdsPlaceholder)
        clientWorld.installLogical(4, 64, 0, clientCdPlaceholder)

        fun applySnapshot() {
            val visibleDevices = listOfNotNull(
                clientWorld.getTileEntity(0, 64, 0) as? CableDevice,
                clientWorld.getTileEntity(2, 64, 0) as? CableDevice,
                clientWorld.getTileEntity(4, 64, 0) as? CableDevice,
            )
            CableStateCodec.apply(snapshot, visibleDevices) { pos ->
                clientWorld.getTileEntity(pos.x, pos.y, pos.z) as? CableDevice
            }
        }

        try {
            // All server/client endpoint coordinates match; failure is the concrete-class check.
            applySnapshot()
            assertNull(clientConsole.tileCD, "a base UYK tile is not a typed snapshot endpoint")

            // First installed client ticks consume saved mode NBT but do not replay Packet 96.
            clientAdsPlaceholder.onUpdate()
            clientCdPlaceholder.onUpdate()
            val restoredAds = clientWorld.getTileEntity(2, 64, 0)
            val restoredCd = clientWorld.getTileEntity(4, 64, 0)
            assertTrue(restoredAds is TileUYK43_ADS)
            assertTrue(restoredCd is TileUYK43_CD)
            assertNull(clientConsole.tileCD, "typed replacements alone cannot recreate the missed graph")

            // Positive control: the exact same server snapshot now resolves against live typed tiles.
            applySnapshot()
            assertSame(restoredCd, clientConsole.tileCD, "fresh matching snapshot restores the route")
        } finally {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    @Test
    fun `normal client block factory makes None tile with mode only description`() {
        val clientWorld = UYQTestWorld(remote = true)
        val tile = BlockUYK43.createNewTileEntity(clientWorld, 0) as TileUYK43

        assertEquals(UYK43Type.None, tile.mode)
        val description = tile.descriptionPacket as net.minecraft.network.play.server.S35PacketUpdateTileEntity
        assertEquals(0, description.func_148853_f())
        assertEquals(setOf("mode"), description.func_148857_g().func_150296_c())
        assertEquals(UYK43Type.None.ordinal, description.func_148857_g().getInteger("mode"))
    }
}
