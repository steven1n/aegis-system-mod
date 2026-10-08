package mil.usn.asm.machineI.uyk43

import mil.usn.asm.CommonVars
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.Logger
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.datalink.Link11
import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.datalink.RadarSystemInfo
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.radar.RadarDataUpdateMessage
import com.mojang.authlib.GameProfile
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.proxy.ASMCommonProxy
import mil.usn.asm.radar.IRadarAntenna
import net.minecraft.entity.passive.EntityPig
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.entity.player.InventoryPlayer
import net.minecraft.entity.player.PlayerCapabilities
import net.minecraft.server.MinecraftServer
import net.minecraft.server.management.ItemInWorldManager
import net.minecraft.util.ChunkCoordinates
import net.minecraft.util.IChatComponent
import net.minecraft.world.WorldServer
import mil.usn.asm.vector.Vec3D
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import sun.misc.Unsafe
import java.util.UUID

class Link11RadarSharingTest {
    private class TestMP : EntityPlayerMP(null as MinecraftServer?, null as WorldServer?,
        GameProfile(UUID.randomUUID(), "link11-radar-viewer"), null as ItemInWorldManager?) {
        override fun addChatMessage(message: IChatComponent?) = Unit
        override fun closeScreen() = Unit
        override fun canCommandSenderUseCommand(level: Int, command: String?): Boolean = false
        override fun getPlayerCoordinates() = ChunkCoordinates(0, 64, 0)
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = System.identityHashCode(this)
    }

    private fun viewer(world: UYQTestWorld): TestMP {
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }
            .get(null) as Unsafe
        return (unsafe.allocateInstance(TestMP::class.java) as TestMP).also {
            it.worldObj = world
            it.capabilities = PlayerCapabilities()
            it.inventory = InventoryPlayer(it)
        }
    }

    private data class Chain(val cd: TileUYK43_CD, val link: TileUYK43_LINK,
                             val bridge: TileUYK44DataLINK11, val usc: TileUSC42)

    private fun chain(world: UYQTestWorld, x: Int): Chain {
        val cd = TileUYK43_CD(); val link = TileUYK43_LINK()
        val bridge = TileUYK44DataLINK11(); val usc = TileUSC42()
        listOf(cd, link, bridge, usc).forEachIndexed { i, tile ->
            world.install(x + 2 * i, 64, 0, tile)
            if (tile === cd) cd.markLink11Dirty = {}
            if (tile !== bridge) tile.tryInitEntity()
        }
        Connection(cd.linkPort, link.cdPort, SignalKind.Gray)
        Connection(bridge.uyk43Port, link.uyk44Port, SignalKind.Gray)
        Connection(usc.uykPort, bridge.usc42Port, SignalKind.White)
        usc.power = true
        return Chain(cd, link, bridge, usc)
    }

    @AfterEach fun cleanup() {
        PacketHandlerASM.sendToPlayerForTests = null
        Link11.init()
        TickEventManager.resetCableTickUpdate(false)
        TickEventManager.resetCableTickUpdate(true)
    }

    @Test fun `one producer scans once into shared pool when only remote radar is enabled`() {
        val world = UYQTestWorld()
        val master = chain(world, 0)
        val follower = chain(world, 20)
        val spy = TileUYK43_SPY1D()
        val radar = TileSPY1DV5()
        world.install(30, 64, 0, spy)
        world.install(32, 64, 0, radar)
        Connection(follower.cd.spyPort, spy.cdPort, SignalKind.Gray)
        Connection(radar.uykPort, spy.availableRadarPort(), SignalKind.Gray)
        spy.power = true
        // Treat the direct reciprocal-port fixture as a settled installed graph.
        TickEventManager.resetCableTickUpdate(false)
        assertFalse(master.cd.getThisRadarEnabled(), "master local receiver remains off")
        assertTrue(follower.cd.getThisRadarEnabled(), "joined member receiver is on")

        assertEquals(Link11.Result.APPLIED, Link11.process(master.cd, Link11Mode.Open, 707))
        assertEquals(Link11.Result.APPLIED, Link11.process(follower.cd, Link11Mode.Join, 707))
        val shared = master.cd.erAccess
        assertSame(shared, follower.cd.erAccess)

        val target = EntityPig(world)
        target.entityId = 771
        // Radar metadata 0 observes east; keep the target in that original sector.
        target.setPosition(40.0, 64.0, 0.0)
        world.addEntityForTest(target.entityId, target)
        val configClass = Class.forName("mil.usn.asm.ASMConfigCore")
        val configInstance = configClass.getField("INSTANCE").get(null)
        val countGetter = configClass.getDeclaredMethod("getRsUpdateCount").apply { isAccessible = true }
        val uptimeGetter = configClass.getDeclaredMethod("getRsUptime").apply { isAccessible = true }
        val lostGetter = configClass.getDeclaredMethod("getRsLost").apply { isAccessible = true }
        val noneField = configClass.getDeclaredField("noneLookType").apply { isAccessible = true }
        val countSetter = configClass.getDeclaredMethod("setRsUpdateCount", Int::class.javaPrimitiveType).apply { isAccessible = true }
        val uptimeSetter = configClass.getDeclaredMethod("setRsUptime", Int::class.javaPrimitiveType).apply { isAccessible = true }
        val lostSetter = configClass.getDeclaredMethod("setRsLost", Int::class.javaPrimitiveType).apply { isAccessible = true }
        val proxyField = AegisSystemMod::class.java.getDeclaredField("proxy").apply { isAccessible = true }
        val originalProxy = proxyField.get(null)
        val loggerField = Logger::class.java.getDeclaredField("logger").apply { isAccessible = true }
        val originalLogger = loggerField.get(Logger)
        val originalTrackCounter = CommonVars.trNoMax
        val originalRadarInfoAdapter = follower.cd.link11RadarInfoTestAdapter
        val originalNone = noneField.get(null)
        // ASMConfigCore's delegated test values are not initialized until config load.
        // Preserve loaded values; otherwise restore the production defaults after this fixture.
        val originalCount = runCatching { countGetter.invoke(configInstance) as Int }.getOrDefault(1000)
        val originalUptime = runCatching { uptimeGetter.invoke(configInstance) as Int }.getOrDefault(10)
        val originalLost = runCatching { lostGetter.invoke(configInstance) as Int }.getOrDefault(4)
        val packets = mutableListOf<RadarDataUpdateMessage>()
        PacketHandlerASM.sendToPlayerForTests = { message, _ ->
            if (message is RadarDataUpdateMessage) packets += message
        }
        val radarViewer = viewer(world)
        try {
            noneField.set(null, emptySet<String>())
            countSetter.invoke(configInstance, 1000)
            uptimeSetter.invoke(configInstance, 0)
            lostSetter.invoke(configInstance, 4)
            CommonVars.trNoMax = 1
            AegisSystemMod.proxy = ASMCommonProxy()
            loggerField.set(Logger, org.apache.logging.log4j.LogManager.getLogger("Link11RadarSharingTest"))
            follower.cd.link11RadarInfoTestAdapter = { info ->
                info.radarAntennas = listOf(object : IRadarAntenna {
                    override fun canSeeEntityAt(pos: Vec3D, entity: net.minecraft.entity.Entity) = true
                })
                info
            }
            shared.radarDataRequestShare(radarViewer)
            packets.clear() // Ignore the initial full snapshot; count only producer deltas.

            // Call the installed CD's normal production tick. The narrow radar-info seam makes
            // visibility deterministic; gating, membership selection, track allocation and packet
            // dispatch remain production code.
            master.cd.onUpdate()
            assertEquals(1, shared.entityList.size)
            val firstTrack = shared.entityList.single()
            assertEquals(771, (firstTrack as mil.usn.asm.radarEntity.server.SingleServerRadarEntityData).entityID)
            assertEquals(1, firstTrack.visibleSystems.size)
            assertEquals(setOf(follower.cd.pos), firstTrack.visibleSystems,
                "the master did not claim a track with its local receiver disabled")
            assertEquals(1, packets.size, "one actual producer scan emits one shared delta packet")
            follower.cd.onUpdate()
            assertEquals(1, packets.size, "the joined CD does not produce a second radar delta")

            master.cd.onUpdate()
            assertEquals(1, packets.size, "a repeated producer callback in the same server tick is suppressed")
            world.worldInfo.incrementTotalWorldTime(10L)
            assertEquals(10L, world.totalWorldTime, "fixture advances total server time to the original ten-tick dispatch boundary")
            target.setPosition(41.0, 64.0, 0.0)
            master.cd.onUpdate()
            assertEquals(1, shared.entityList.size, "next-tick scheduled scan updates the same shared track, not a duplicate")
            assertEquals(firstTrack.trNo, shared.entityList.single().trNo)
            assertEquals(2, packets.size, "the actual next-tick scan publishes the moved track")
            assertFalse(Link11.claimProducerTick(master.cd, world.totalWorldTime),
                "the production onUpdate claimed and ran this next tick's scan")
            follower.cd.onUpdate()
            assertEquals(2, packets.size, "joined member remains producer-free")
        } finally {
            shared.radarDataUnRequest(radarViewer)
            PacketHandlerASM.sendToPlayerForTests = null
            noneField.set(null, originalNone)
            countSetter.invoke(configInstance, originalCount)
            uptimeSetter.invoke(configInstance, originalUptime)
            lostSetter.invoke(configInstance, originalLost)
            CommonVars.trNoMax = originalTrackCounter
            follower.cd.link11RadarInfoTestAdapter = originalRadarInfoAdapter
            proxyField.set(null, originalProxy)
            loggerField.set(Logger, originalLogger)
        }
    }
}
