package mil.usn.asm.gui

import com.mojang.authlib.GameProfile
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.TickEventManager
import mil.usn.asm.datalink.Link11
import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.radar.RadarDataNewMessage
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.entity.player.InventoryPlayer
import net.minecraft.entity.player.PlayerCapabilities
import net.minecraft.server.MinecraftServer
import net.minecraft.server.management.ItemInWorldManager
import net.minecraft.util.ChunkCoordinates
import net.minecraft.util.IChatComponent
import net.minecraft.world.WorldServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import sun.misc.Unsafe
import java.util.UUID

class Link11SubscriberBindingTest {
    private class TestMP : EntityPlayerMP(null as MinecraftServer?, null as WorldServer?,
        GameProfile(UUID.randomUUID(), "link11-viewer"), null as ItemInWorldManager?) {
        override fun addChatMessage(message: IChatComponent?) = Unit
        override fun closeScreen() = Unit
        override fun canCommandSenderUseCommand(level: Int, command: String?): Boolean = false
        override fun getPlayerCoordinates() = ChunkCoordinates(0, 64, 0)
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = System.identityHashCode(this)
    }

    private fun viewer(world: UYQTestWorld, x: Int): TestMP {
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }
            .get(null) as Unsafe
        return (unsafe.allocateInstance(TestMP::class.java) as TestMP).also {
            it.worldObj = world
            it.capabilities = PlayerCapabilities().also { cap -> cap.allowEdit = true }
            it.inventory = InventoryPlayer(it)
            it.posX = x + 0.5; it.posY = 64.0; it.posZ = 0.5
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
    }

    @Test fun `two containers migrate snapshots and deltas then unrequest exact captured accesses`() {
        val world = UYQTestWorld()
        val master = chain(world, 0)
        val follower = chain(world, 20)
        TickEventManager.resetCableTickUpdate(false)
        val masterViewer = viewer(world, 0)
        val followerViewer = viewer(world, 20)
        val snapshots = mutableListOf<Pair<RadarDataNewMessage, EntityPlayerMP>>()
        val deltas = mutableListOf<EntityPlayerMP>()
        PacketHandlerASM.sendToPlayerForTests = { message, player ->
            if (message is RadarDataNewMessage) snapshots += message to player
            else if (message is mil.usn.asm.network.radar.RadarDataUpdateMessage) deltas += player
        }

        val masterContainer = TileModeContainer(world, Vec3I(0, 64, 0), TileUYK43::class.java, masterViewer)
        masterViewer.openContainer = masterContainer
        val followerContainer = TileModeContainer(world, Vec3I(20, 64, 0), TileUYK43::class.java, followerViewer)
        followerViewer.openContainer = followerContainer
        val masterLocal = master.cd.erAccess
        val followerLocal = follower.cd.erAccess
        assertTrue(masterLocal.shareRequestedPlayers.contains(masterViewer))
        assertTrue(followerLocal.shareRequestedPlayers.contains(followerViewer))

        assertEquals(Link11.Result.APPLIED, Link11.process(master.cd, Link11Mode.Open, 404))
        assertEquals(Link11.Result.APPLIED, Link11.process(follower.cd, Link11Mode.Join, 404))
        val shared = master.cd.erAccess
        assertSame(shared, follower.cd.erAccess)
        assertTrue(shared.shareRequestedPlayers.containsAll(listOf(masterViewer, followerViewer)))
        assertFalse(followerLocal.shareRequestedPlayers.contains(followerViewer), "old exact handle was released")
        assertTrue(snapshots.any { it.second === followerViewer }, "new-access full snapshot is sent on rebind")

        val delta = mil.usn.asm.network.radar.RadarDataUpdateMessage(
            emptyList(), emptyList(), emptyList(), emptyMap())
        mil.usn.asm.radar.EntityRadar.dispatchRadarUpdate<EntityPlayerMP, Any>(
            shared.shareRequestedEDP, emptyList(), sendPlayer = { PacketHandlerASM.sendPacketEPM(delta, it) }, record = {})
        assertEquals(listOf(masterViewer, followerViewer).toSet(), deltas.toSet())
        assertEquals(2, deltas.size, "one shared delta dispatch reaches each exact viewer once")

        assertEquals(Link11.Result.APPLIED, Link11.process(follower.cd, Link11Mode.Single, 0))
        val followerFresh = follower.cd.erAccess
        assertNotSame(shared, followerFresh)
        assertFalse(shared.shareRequestedPlayers.contains(followerViewer), "withdrawal releases captured shared handle")
        assertTrue(followerFresh.shareRequestedPlayers.contains(followerViewer), "withdrawal subscribes to fresh local access")
        assertTrue(shared.shareRequestedPlayers.contains(masterViewer), "follower withdrawal does not disturb master")

        followerContainer.onContainerClosed(followerViewer)
        assertFalse(followerFresh.shareRequestedPlayers.contains(followerViewer), "close releases exact current handle")
        assertTrue(shared.shareRequestedPlayers.contains(masterViewer))
        masterContainer.onContainerClosed(masterViewer)
        assertFalse(shared.shareRequestedPlayers.contains(masterViewer))
    }
}
