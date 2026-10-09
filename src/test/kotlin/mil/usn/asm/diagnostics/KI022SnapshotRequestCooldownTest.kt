package mil.usn.asm.diagnostics

import com.mojang.authlib.GameProfile
import cpw.mods.fml.common.gameevent.TickEvent
import cpw.mods.fml.relauncher.Side
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.serializer.CableStateCodec
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQ21Mode
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.network.ServerPacketRateLimits
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.server.MinecraftServer
import net.minecraft.server.management.ItemInWorldManager
import net.minecraft.util.ChunkCoordinates
import net.minecraft.util.IChatComponent
import net.minecraft.world.WorldServer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import sun.misc.Unsafe
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

/** Diagnostic only: exercises the installed limiter and graph codec, not native packet delivery. */
class KI022SnapshotRequestCooldownTest {
    companion object {
        private val nextEntityId = AtomicInteger(1_000_000)
    }

    private class TestMP : EntityPlayerMP(
        null as MinecraftServer?, null as WorldServer?, GameProfile(UUID.randomUUID(), "ki022-rate"),
        null as ItemInWorldManager?,
    ) {
        override fun addChatMessage(message: IChatComponent?) = Unit
        override fun closeScreen() = Unit
        override fun canCommandSenderUseCommand(level: Int, command: String?): Boolean = false
        override fun getPlayerCoordinates() = ChunkCoordinates(0, 64, 0)
    }

    private fun player(world: UYQTestWorld): TestMP {
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }
            .get(null) as Unsafe
        return (unsafe.allocateInstance(TestMP::class.java) as TestMP).also {
            it.worldObj = world
            it.entityId = nextEntityId.incrementAndGet()
        }
    }

    private fun setServerTick(world: UYQTestWorld, tick: Long) {
        world.func_82738_a(tick)
    }

    @Test
    fun `world-load request consumes real per-player window before installed UYK retry`() {
        val serverWorld = UYQTestWorld(remote = false)
        val serverConsole = TileUYQ21().apply { mode = UYQ21Mode.Missile }
        val serverAds = TileUYK43_ADS()
        val serverCd = TileUYK43_CD()
        serverWorld.installLogical(0, 64, 0, serverConsole)
        serverWorld.installLogical(2, 64, 0, serverAds)
        serverWorld.installLogical(4, 64, 0, serverCd)
        Connection(serverConsole.adsPort, serverAds.uyq21Ports.availablePort(), SignalKind.Gray)
        Connection(serverCd.adsPort, serverAds.cdPort, SignalKind.Gray)
        assertSame(serverCd, serverConsole.tileCD, "positive control: server graph is intact")
        val snapshot = CableStateCodec.encode(listOf<CableDevice>(serverConsole, serverAds, serverCd))

        val clientWorld = UYQTestWorld(remote = true)
        val clientConsole = TileUYQ21().apply { mode = UYQ21Mode.Missile }
        val clientAdsBase = TileUYK43().apply {
            readFromNBT(net.minecraft.nbt.NBTTagCompound().also { it.setInteger("mode", UYK43Type.ADS.ordinal) })
        }
        val clientCdBase = TileUYK43().apply {
            readFromNBT(net.minecraft.nbt.NBTTagCompound().also { it.setInteger("mode", UYK43Type.CD.ordinal) })
        }
        clientWorld.installLogical(0, 64, 0, clientConsole)
        clientWorld.installLogical(2, 64, 0, clientAdsBase)
        clientWorld.installLogical(4, 64, 0, clientCdBase)
        val player = player(serverWorld)

        fun applySnapshot() {
            val devices = listOfNotNull(
                clientWorld.getTileEntity(0, 64, 0) as? CableDevice,
                clientWorld.getTileEntity(2, 64, 0) as? CableDevice,
                clientWorld.getTileEntity(4, 64, 0) as? CableDevice,
            )
            CableStateCodec.apply(snapshot, devices) { pos ->
                clientWorld.getTileEntity(pos.x, pos.y, pos.z) as? CableDevice
            }
        }

        try {
            setServerTick(serverWorld, 0L)
            assertTrue(ServerPacketRateLimits.allowCableSnapshot(player), "world-load Packet 99 at t=0")
            applySnapshot()
            assertNull(clientConsole.tileCD, "early Packet 96 cannot resolve base UYK tiles")

            clientAdsBase.onUpdate()
            clientCdBase.onUpdate()
            val installedAds = clientWorld.getTileEntity(2, 64, 0)
            val installedCd = clientWorld.getTileEntity(4, 64, 0)
            assertTrue(installedAds is TileUYK43_ADS)
            assertTrue(installedCd is TileUYK43_CD)
            assertNull(clientConsole.tileCD, "typed replacement does not replay the missed snapshot")

            for (tick in 1L..39L) {
                setServerTick(serverWorld, tick)
                assertFalse(
                    ServerPacketRateLimits.allowCableSnapshot(player),
                    "installed-mode Packet 99 at t=$tick is denied by the actual 40-tick limiter",
                )
                assertNull(clientConsole.tileCD, "no fresh snapshot has arrived at t=$tick")
            }

            setServerTick(serverWorld, 40L)
            assertTrue(ServerPacketRateLimits.allowCableSnapshot(player), "next Packet 99 at t=40")
            applySnapshot()
            assertSame(installedCd, clientConsole.tileCD,
                "positive control: the exact server snapshot now resolves the restored typed graph")
            assertEquals(UYK43Type.ADS, (installedAds as TileUYK43_ADS).mode)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
            TickEventManager.resetCableTickUpdate(true)
        }
    }

    @Test
    fun `accepted request action observes cache before this tick cable rebuild`() {
        val world = UYQTestWorld(remote = false)
        val player = player(world)
        var publishedVersion = 0
        var versionSentByQueuedRequest: Int? = null
        val parts = TickEventManager.SidedParts(Side.SERVER, afterUpdate = { publishedVersion++ })

        setServerTick(world, 100L)
        parts.onTick {
            if (ServerPacketRateLimits.allowCableSnapshot(player)) {
                // RequestCableConnectionDataMessage calls sendTo here, while drainActions is running.
                versionSentByQueuedRequest = publishedVersion
            }
        }
        parts.setUpdate()
        parts.onSidedTick(TickEvent.Phase.END)

        assertEquals(0, versionSentByQueuedRequest, "queued direct reply sees prior cached snapshot")
        assertEquals(1, publishedVersion, "server topology publish follows queued actions")
    }
}
