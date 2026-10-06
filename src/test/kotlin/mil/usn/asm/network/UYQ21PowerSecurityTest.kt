package mil.usn.asm.network

import com.mojang.authlib.GameProfile
import cpw.mods.fml.relauncher.Side
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.TileCable
import mil.usn.asm.gui.UYQ21PowerBudget
import mil.usn.asm.gui.UYQ21PowerContainer
import mil.usn.asm.gui.ASMGuiHandler
import mil.usn.asm.gui.GuiId
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQ21Mode
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.radar.lsd.TileLSD
import mil.usn.asm.network.tileSync.PowerMessage
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.entity.player.PlayerCapabilities
import net.minecraft.util.ChunkCoordinates
import net.minecraft.util.IChatComponent
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.UUID
import sun.misc.Unsafe

class UYQ21PowerSecurityTest {
    @Test fun `live seated NORMAL session binds console ADS CD and fails on replacement or dismount`() {
        TickEventManager.resetCableTickUpdate(false)
        try {
            val world = UYQTestWorld()
            val parts = TickEventManager.SidedParts(Side.SERVER)
            val console = TileUYQ21().also { it.seatSync = { _, _ -> } }
            val ads = TileUYK43_ADS()
            val cd = TileUYK43_CD()
            world.install(0, 64, 0, console)
            world.install(2, 64, 0, ads)
            world.install(4, 64, 0, cd)
            listOf(console, ads, cd).forEach(parts::registerCableTickUpdate)
            for (x in listOf(1, 3)) {
                val cable = TileCable(Vec3I(x, 64, 0), CableKind.Gray)
                world.install(x, 64, 0, cable)
                parts.registerCable(cable)
            }
            parts.updateCable()
            console.mode = UYQ21Mode.Missile
            parts.updateCable()
            TickEventManager.resetCableTickUpdate(false)
            val seat = console.ensureInstalledSeat()!!
            // Vanilla EntityPlayer constructor pulls in the full FML recipe registry;
            // this fixture needs only identity/world/ride/permission fields.
            val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null) as Unsafe
            val player = unsafe.allocateInstance(TestPlayer::class.java) as TestPlayer
            player.worldObj = world
            player.capabilities = PlayerCapabilities().also { it.allowEdit = true }
            player.posX = 0.5; player.posY = 64.0; player.posZ = 0.5
            player.ridingEntity = seat
            seat.riddenByEntity = player
            assertSame(seat, player.ridingEntity)
            val session = UYQ21PowerContainer.open(player, console)
            assertNotNull(session)
            assertTrue(session!!.canInteractWith(player))
            val snapshots = mutableListOf<Pair<EntityPlayer, Boolean>>()
            val sendSnapshot: (EntityPlayer, TileUYQ21) -> Unit = { opener, tile ->
                snapshots += opener to tile.power
            }
            assertNotNull(ASMGuiHandler.openUYQ21(GuiId.UYQ21EntryGui.id, player, world, 0, 64, 0, sendSnapshot))
            assertEquals(listOf(player to false), snapshots)
            assertNull(ASMGuiHandler.openUYQ21(GuiId.Power.id, player, world, 0, 64, 0, sendSnapshot))
            assertEquals(1, snapshots.size)
            console.power = true
            assertNotNull(ASMGuiHandler.openUYQ21(GuiId.Power.id, player, world, 0, 64, 0, sendSnapshot))
            assertEquals(listOf(player to false, player to true), snapshots)
            assertNull(ASMGuiHandler.openUYQ21(GuiId.Power.id, player, world, 100, 64, 0, sendSnapshot))
            val unseated = unsafe.allocateInstance(TestPlayer::class.java) as TestPlayer
            unseated.worldObj = world
            unseated.capabilities = PlayerCapabilities().also { it.allowEdit = true }
            unseated.posX = 0.5; unseated.posY = 64.0; unseated.posZ = 0.5
            assertNull(ASMGuiHandler.openUYQ21(GuiId.UYQ21EntryGui.id, unseated, world, 0, 64, 0, sendSnapshot))
            assertEquals(2, snapshots.size)
            world.allowMine = false
            assertFalse(session.canInteractWith(player))
            assertNull(ASMGuiHandler.openUYQ21(GuiId.UYQ21EntryGui.id, player, world, 0, 64, 0, sendSnapshot))
            assertEquals(2, snapshots.size)
            world.allowMine = true
            player.ridingEntity = null
            seat.riddenByEntity = null
            assertFalse(session.canInteractWith(player))
            player.ridingEntity = seat
            seat.riddenByEntity = player
            world.install(4, 64, 0, TileUYK43_CD())
            assertFalse(session.canInteractWith(player))
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test fun `own PowerOn matches the bound installed console not another UYQ`() {
        val bound = TileUYQ21()
        val forgedOther = TileUYQ21()
        assertTrue(UYQ21PowerContainer.ownsRequestedPowerOn(bound, bound, true))
        assertFalse(UYQ21PowerContainer.ownsRequestedPowerOn(bound, forgedOther, true))
        assertFalse(UYQ21PowerContainer.ownsRequestedPowerOn(bound, bound, false))
    }

    @Test fun `single window enforces one mutation and eight reads per five ticks including own reply`() {
        val budget = UYQ21PowerBudget()
        assertTrue(budget.consume(100, true))
        assertFalse(budget.consume(100, true))
        repeat(8) { assertTrue(budget.consume(102, false)) }
        assertFalse(budget.consume(104, false))
        assertFalse(budget.consume(104, true))
        assertTrue(budget.consume(105, true))
        assertTrue(budget.consume(105, false))
        budget.clear()
        assertTrue(budget.consume(105, true))
        assertTrue(budget.consume(90, false))
    }

    @Test fun `registered policy retains packet 69 and 71 bounds without generic elevation`() {
        val power = ServerPacketPolicies.byDiscriminator(PacketId.POWER)
        val read = ServerPacketPolicies.byDiscriminator(PacketId.R_POWER)
        assertEquals(ServerPacketAccess.TILE_MUTATION, power?.access)
        assertEquals(ServerTileAction.POWER_CHANGE, power?.requiredAction)
        assertEquals(ServerPacketAccess.TILE_READ, read?.access)
        assertEquals(26, power?.maximumPayloadBytes)
        assertEquals(25, read?.maximumPayloadBytes)
        val unrelatedStateOnly = TileLSD()
        assertThrows(IllegalArgumentException::class.java) { PowerMessage(unrelatedStateOnly, true) }
        assertThrows(IllegalArgumentException::class.java) { RPowerMessage(unrelatedStateOnly) }
    }

    private class TestPlayer(world: UYQTestWorld) : EntityPlayer(world, GameProfile(UUID.randomUUID(), "uyq-security")) {
        override fun addChatMessage(message: IChatComponent?) = Unit
        override fun canCommandSenderUseCommand(level: Int, command: String?): Boolean = false
        override fun getPlayerCoordinates() = ChunkCoordinates(0, 64, 0)
    }
}
