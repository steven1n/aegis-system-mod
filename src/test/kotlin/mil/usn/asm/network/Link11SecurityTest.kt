package mil.usn.asm.network

import com.mojang.authlib.GameProfile
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.TileCable
import mil.usn.asm.datalink.Link11
import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.gui.TileModeContainer
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineO.usc42.TileUSC42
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

class Link11SecurityTest {
    @AfterEach fun cleanup() {
        Link11.init()
        TickEventManager.resetCableTickUpdate(false)
    }

    private class TestMP : EntityPlayerMP(null as MinecraftServer?, null as WorldServer?,
        GameProfile(UUID.randomUUID(), "link11-mp"), null as ItemInWorldManager?) {
        override fun addChatMessage(message: IChatComponent?) = Unit
        override fun closeScreen() = Unit
        override fun canCommandSenderUseCommand(level: Int, command: String?): Boolean = false
        override fun getPlayerCoordinates() = ChunkCoordinates(0, 64, 0)
    }

    private fun player(world: UYQTestWorld, link: TileUYK43_LINK): TestMP {
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null) as Unsafe
        return (unsafe.allocateInstance(TestMP::class.java) as TestMP).also {
            it.worldObj = world
            it.capabilities = PlayerCapabilities().also { cap -> cap.allowEdit = true }
            it.inventory = InventoryPlayer(it)
            it.posX = link.xCoord + 0.5
            it.posY = link.yCoord.toDouble()
            it.posZ = link.zCoord + 0.5
        }
    }

    private data class Route(val world: UYQTestWorld, val cd: TileUYK43_CD, val link: TileUYK43_LINK,
                             val bridge: TileUYK44DataLINK11, val usc: TileUSC42)

    private fun route(): Route {
        val world = UYQTestWorld()
        val cd = TileUYK43_CD()
        val link = TileUYK43_LINK()
        val bridge = TileUYK44DataLINK11()
        val usc = TileUSC42()
        world.install(40, 64, 0, cd)
        world.install(2, 64, 0, link)
        world.install(4, 64, 0, bridge)
        world.install(6, 64, 0, usc)
        cd.markLink11Dirty = {}
        Connection(cd.linkPort, link.cdPort, SignalKind.Gray)
        Connection(bridge.uyk43Port, link.uyk44Port, SignalKind.Gray)
        Connection(usc.uykPort, bridge.usc42Port, SignalKind.White)
        usc.power = true
        return Route(world, cd, link, bridge, usc)
    }

    @Test fun `only first authorized 83 enrolls distant exact CD in LINK window and rates are separate`() {
        val f = route()
        val player = player(f.world, f.link)
        val session = TileModeContainer(f.world, Vec3I(2, 64, 0), TileUYK43::class.java)
        player.openContainer = session
        val receipt = Link11ServerReceipt(player)
        assertTrue(ServerPacketGuard.distanceSquaredToBlockCenter(player.posX, player.posY, player.posZ,
            Vec3I(40, 64, 0)) > 64.0)
        assertFalse(receipt.authorize(player, f.cd, true, Link11Mode.Open), "80 cannot enroll")
        assertTrue(receipt.authorize(player, f.cd, false), "83 captures the installed chain")
        assertFalse(receipt.authorize(player, f.cd, false), "one read per five ticks")
        assertTrue(receipt.authorize(player, f.cd, true, Link11Mode.Open))
        assertFalse(receipt.authorize(player, f.cd, true, Link11Mode.Open))
        assertTrue(session.authorizeLink11AtTick(player, f.cd, false, null, 5L))
        assertTrue(session.authorizeLink11AtTick(player, f.cd, true, Link11Mode.Open, 5L))
        f.world.deniedMineAt = f.cd.pos
        assertFalse(session.authorizeLink11AtTick(player, f.cd, false, null, 10L), "addressed CD edit is separate from LINK edit")
        f.world.deniedMineAt = null
        f.usc.power = false
        assertFalse(session.authorizeLink11AtTick(player, f.cd, true, Link11Mode.Open, 10L))
        assertTrue(session.authorizeLink11AtTick(player, f.cd, true, Link11Mode.Single, 10L),
            "captured exact CD may clean up after downstream power loss")
        session.onContainerClosed(player)
        assertFalse(receipt.authorize(player, f.cd, false))
    }

    @Test fun `same window may select LINK before first 83 but replacement never rebinds`() {
        val f = route()
        val player = player(f.world, f.link)
        val originalLink = f.link
        f.world.install(2, 64, 0, TileUYK43())
        val session = TileModeContainer(f.world, Vec3I(2, 64, 0), TileUYK43::class.java)
        player.openContainer = session
        assertFalse(session.authorizeLink11(player, f.cd, false))
        val selectedLink = TileUYK43_LINK()
        f.world.install(2, 64, 0, selectedLink)
        Connection(f.cd.linkPort, selectedLink.cdPort, SignalKind.Gray)
        Connection(f.bridge.uyk43Port, selectedLink.uyk44Port, SignalKind.Gray)
        assertTrue(session.authorizeLink11(player, f.cd, false), "None→LINK in same window")
        selectedLink.invalidate()
        val replacement = TileUYK43_LINK()
        f.world.install(2, 64, 0, replacement)
        Connection(f.cd.linkPort, replacement.cdPort, SignalKind.Gray)
        Connection(f.bridge.uyk43Port, replacement.uyk44Port, SignalKind.Gray)
        assertFalse(session.authorizeLink11(player, f.cd, false), "enrolled identity cannot rebind")
        assertFalse(session.authorizeLink11(player, f.cd, true, Link11Mode.Single))
        assertNotSame(originalLink, replacement)
    }

    @Test fun `receipt rejects replaced window and world before Tile lookup and clock reversal retires`() {
        val f = route()
        val player = player(f.world, f.link)
        val first = TileModeContainer(f.world, Vec3I(2, 64, 0), TileUYK43::class.java)
        player.openContainer = first
        val receipt = Link11ServerReceipt(player)
        val second = TileModeContainer(f.world, Vec3I(2, 64, 0), TileUYK43::class.java)
        player.openContainer = second
        val before = f.world.tileLookupCount
        assertFalse(receipt.permitsExecution(player))
        assertEquals(before, f.world.tileLookupCount)
        val secondReceipt = Link11ServerReceipt(player)
        assertTrue(secondReceipt.authorize(player, f.cd, false))
        assertTrue(second.authorizeLink11AtTick(player, f.cd, false, null, 5L))
        assertFalse(second.authorizeLink11AtTick(player, f.cd, false, null, 4L))
        assertFalse(second.authorizeLink11AtTick(player, f.cd, false, null, 10L), "clock reversal retires enrollment")
        player.worldObj = UYQTestWorld()
        assertFalse(secondReceipt.permitsExecution(player))
    }

    @Test fun `container construction and interaction skip unloaded bound Tile lookup`() {
        val f = route()
        val player = player(f.world, f.link)
        f.world.chunkLoaded = false
        val before = f.world.tileLookupCount

        val session = TileModeContainer(f.world, Vec3I(f.link.xCoord, f.link.yCoord, f.link.zCoord),
            TileUYK43::class.java, player)
        player.openContainer = session
        assertEquals(before, f.world.tileLookupCount, "constructor does not inspect an unloaded LINK")
        assertFalse(session.canInteractWith(player))
        assertEquals(before, f.world.tileLookupCount, "interaction guard does not inspect an unloaded LINK")
    }

    @Test fun `unrelated cable edit defers sharing but preserves enrolled window and channel`() {
        val f = route()
        val player = player(f.world, f.link)
        val session = TileModeContainer(f.world, Vec3I(2, 64, 0), TileUYK43::class.java)
        player.openContainer = session
        assertTrue(session.authorizeLink11AtTick(player, f.cd, false, null, 5L))
        assertEquals(Link11.Result.APPLIED, Link11.process(f.cd, Link11Mode.Open, 88))
        val access = f.cd.erAccess

        val unrelated = TileCable(Vec3I(20, 64, 0), CableKind.Gray)
        f.world.install(20, 64, 0, unrelated)
        TickEventManager.registerCable(unrelated)
        assertFalse(TickEventManager.canBCheck(false))
        Link11.reconcile(f.cd)
        assertNull(Link11.participantsForProducer(f.cd), "sharing waits for the ordered Cable cycle")
        assertEquals(Link11Mode.Open to 88, Link11.effective(f.cd))
        assertSame(access, f.cd.erAccess)
        assertTrue(session.authorizeLink11AtTick(player, f.cd, false, null, 10L),
            "an unrelated dirty Cable edit is not captured-identity loss")

        TickEventManager.resetCableTickUpdate(false)
        Link11.reconcile(f.cd)
        assertEquals(Link11Mode.Open to 88, Link11.effective(f.cd))
        assertSame(access, f.cd.erAccess)
    }
}
