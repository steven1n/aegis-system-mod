package mil.usn.asm.network

import com.mojang.authlib.GameProfile
import cpw.mods.fml.common.gameevent.TickEvent
import cpw.mods.fml.common.network.simpleimpl.MessageContext
import cpw.mods.fml.relauncher.Side
import io.netty.buffer.Unpooled
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.TileCable
import mil.usn.asm.gui.UYQ21PowerBudget
import mil.usn.asm.gui.UYQ21PowerContainer
import mil.usn.asm.gui.ASMGuiHandler
import mil.usn.asm.gui.GuiId
import mil.usn.asm.machineI.uyk43.TileUYK43_ADS
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQ21Mode
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.radar.lsd.TileLSD
import mil.usn.asm.network.tileSync.PowerMessage
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.network.tileSync.UYQ21PowerReceipt
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.entity.player.InventoryPlayer
import net.minecraft.entity.player.PlayerCapabilities
import net.minecraft.network.NetHandlerPlayServer
import net.minecraft.util.ChunkCoordinates
import net.minecraft.util.IChatComponent
import net.minecraft.server.MinecraftServer
import net.minecraft.server.management.ItemInWorldManager
import net.minecraft.world.WorldServer
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.UUID
import sun.misc.Unsafe

class UYQ21PowerSecurityTest {
    @Test fun `installed seated ADS CD LINK USC route admits exact USC and denies uncaptured replacement`() {
        TickEventManager.resetCableTickUpdate(false)
        try {
            val world = UYQTestWorld()
            val parts = TickEventManager.SidedParts(Side.SERVER)
            val console = TileUYQ21().also { it.seatSync = { _, _ -> } }
            val ads = TileUYK43_ADS()
            val cd = TileUYK43_CD()
            val link = TileUYK43_LINK()
            val bridge = TileUYK44DataLINK11()
            val usc = TileUSC42()
            val devices: List<mil.usn.asm.cable.CableDevice> = listOf(console, ads, cd, link, bridge, usc)
            devices.forEachIndexed { index, tile ->
                world.install(index * 2, 64, 0, tile as net.minecraft.tileentity.TileEntity)
                parts.registerCableTickUpdate(tile)
            }
            for (x in listOf(1, 3, 5, 7, 9)) {
                val cable = TileCable(Vec3I(x, 64, 0), if (x == 9) CableKind.White else CableKind.Gray)
                world.install(x, 64, 0, cable)
                parts.registerCable(cable)
            }
            console.mode = UYQ21Mode.Missile
            parts.updateCable()
            TickEventManager.resetCableTickUpdate(false)
            assertEquals(listOf(usc), cd.getNormalPowerTiles())
            val player = serverPlayer(world, console)
            val session = UYQ21PowerContainer.open(player, console)!!
            player.openContainer = session
            console.power = true
            session.detectAndSendChanges()
            assertTrue(session.allowRemote(player, usc, false), "read admitted by exact target and captured graph")
            assertTrue(session.allowRemote(player, usc, true), "one authenticated mutation admitted")
            assertFalse(session.allowRemote(player, usc, true), "mutation budget remains one")
            val replacement = TileUSC42()
            world.install(10, 64, 0, replacement)
            assertFalse(session.allowRemote(player, usc, false), "old identity no longer installed")
            assertFalse(session.allowRemote(player, replacement, false), "new identity was not captured")
            session.onContainerClosed(player)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test fun `real MP session requires stable capture and permits distant installed target only`() {
        TickEventManager.resetCableTickUpdate(false)
        try {
            val fixture = PhysicalPowerFixture()
            val primary = fixture.chain(0)
            val foreign = fixture.chain(5)
            fixture.reconcile()
            val player = serverPlayer(fixture.world, primary.console)
            val session = UYQ21PowerContainer.open(player, primary.console)!!
            player.openContainer = session
            assertTrue(session.canInteractWith(player))
            assertTrue(ServerPacketGuard.distanceSquaredToBlockCenter(
                player.posX, player.posY, player.posZ, Vec3I(primary.array.xCoord, primary.array.yCoord, primary.array.zCoord),
            ) > ServerPacketGuard.MAX_TILE_DISTANCE_SQUARED)

            // Opening after mode/connect changes cannot capture a dirty graph.
            TickEventManager.setUpdate()
            session.detectAndSendChanges()
            primary.console.power = true
            assertFalse(session.allowRemote(player, primary.array, false))
            assertFalse(session.allowOwnPowerOn(player, primary.console, true))
            TickEventManager.resetCableTickUpdate(false)
            session.detectAndSendChanges()
            assertTrue(session.allowRemote(player, primary.array, true))
            assertFalse(session.allowRemote(player, primary.array, true), "one mutation per window")
            repeat(8) { assertTrue(session.allowRemote(player, primary.array, false)) }
            assertFalse(session.allowRemote(player, primary.array, false), "ninth read in five ticks")
            assertFalse(session.allowOwnPowerOn(player, foreign.console, true), "other installed console")
            assertFalse(session.allowRemote(player, foreign.array, false), "other physical graph")
            fixture.world.deniedMineAt = Vec3I(primary.array.xCoord, primary.array.yCoord, primary.array.zCoord)
            assertTrue(session.canInteractWith(player), "target-only denial must keep console session valid")
            assertFalse(session.allowRemote(player, primary.array, false), "target edit permission")
            fixture.world.deniedMineAt = null
            fixture.world.allowMine = false
            assertFalse(session.allowRemote(player, primary.array, false), "target and console permissions")
            fixture.world.allowMine = true
            fixture.world.install(primary.array.xCoord, 64, 0, TileSPY1DV5())
            assertFalse(session.allowRemote(player, primary.array, false), "replaced target identity")
            assertFalse(session.allowRemote(player, fixture.world.getTileEntity(10, 64, 0)!!, false), "replacement not captured")
            session.onContainerClosed(player)
            assertFalse(session.allowRemote(player, primary.array, false), "closed window")
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test fun `real MP own PowerOn is bound to console and shares remote mutation budget`() {
        TickEventManager.resetCableTickUpdate(false)
        try {
            val fixture = PhysicalPowerFixture()
            val primary = fixture.chain(0)
            val other = fixture.chain(5)
            fixture.reconcile()
            val player = serverPlayer(fixture.world, primary.console)
            val session = UYQ21PowerContainer.open(player, primary.console)!!
            player.openContainer = session
            assertFalse(session.allowOwnPowerOn(player, other.console, true))
            assertFalse(session.allowOwnPowerOn(player, primary.console, false))
            assertTrue(session.allowOwnPowerOn(player, primary.console, true))
            primary.console.power = true
            session.detectAndSendChanges()
            assertFalse(session.allowRemote(player, primary.array, true), "own PowerOn spent mutation")
            primary.console.power = false
            assertFalse(session.allowRemote(player, primary.array, false), "unpowered denies remote")
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test fun `queued 69 and 71 cannot promote legacy receipt or cross reopened UYQ window and world`() {
        TickEventManager.resetCableTickUpdate(false)
        try {
            val fixture = PhysicalPowerFixture()
            val primary = fixture.chain(0)
            fixture.reconcile()
            val player = serverPlayer(fixture.world, primary.console)
            val first = UYQ21PowerContainer.open(player, primary.console)!!
            val second = UYQ21PowerContainer.open(player, primary.console)!!
            val context = serverContext(player)

            player.openContainer = first
            val same = UYQ21PowerReceipt(player)
            assertTrue(same.permitsExecution(player))
            PowerMessage.onMessage(PowerMessage(primary.array, true), context)
            RPowerMessage.onMessage(RPowerMessage(primary.array), context)
            first.onContainerClosed(player)
            player.openContainer = second
            assertFalse(same.permitsExecution(player))
            val beforeReopenDrain = fixture.world.tileLookupCount
            TickEventManager.serverParts.onSidedTick(TickEvent.Phase.END)
            assertEquals(beforeReopenDrain, fixture.world.tileLookupCount, "reject before Tile lookup")
            assertFalse(primary.array.power, "queued stale mutation must not run in replacement window")

            player.openContainer = object : net.minecraft.inventory.Container() {
                override fun canInteractWith(player: EntityPlayer?): Boolean = true
            }
            PowerMessage.onMessage(PowerMessage(primary.array, true), context)
            RPowerMessage.onMessage(RPowerMessage(primary.array), context)
            player.openContainer = second
            val beforeLegacyDrain = fixture.world.tileLookupCount
            TickEventManager.serverParts.onSidedTick(TickEvent.Phase.END)
            assertEquals(beforeLegacyDrain, fixture.world.tileLookupCount)
            assertFalse(primary.array.power, "legacy receipt must not acquire new UYQ capability")

            val worldReceipt = UYQ21PowerReceipt(player)
            PowerMessage.onMessage(PowerMessage(primary.array, true), context)
            RPowerMessage.onMessage(RPowerMessage(primary.array), context)
            val otherWorld = UYQTestWorld()
            player.worldObj = otherWorld
            assertFalse(worldReceipt.permitsExecution(player))
            val beforeDimensionDrain = otherWorld.tileLookupCount
            TickEventManager.serverParts.onSidedTick(TickEvent.Phase.END)
            assertEquals(beforeDimensionDrain, otherWorld.tileLookupCount, "old-world receipt cannot query new world")

            PowerMessage.onMessage(PowerMessage(primary.array, true), context)
            RPowerMessage.onMessage(RPowerMessage(primary.array), context)
            player.worldObj = fixture.world
            // A request received in another world under the same window is likewise stale.
            val beforeWorldDrain = fixture.world.tileLookupCount
            TickEventManager.serverParts.onSidedTick(TickEvent.Phase.END)
            assertEquals(beforeWorldDrain, fixture.world.tileLookupCount)
            assertFalse(primary.array.power)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }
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
        val console = TileUYQ21()
        val mutation = Unpooled.buffer()
        PowerMessage(console, true).toBytes(mutation)
        assertEquals(14, mutation.writerIndex(), "unchanged normal position, ACTS flag, Boolean power")
        assertEquals(0, mutation.getInt(0))
        assertEquals(0, mutation.getInt(4))
        assertEquals(0, mutation.getInt(8))
        assertFalse(mutation.getBoolean(12))
        assertTrue(mutation.getBoolean(13))
        val readRequest = Unpooled.buffer()
        RPowerMessage(console).toBytes(readRequest)
        assertEquals(13, readRequest.writerIndex(), "unchanged state request framing")
        assertFalse(readRequest.getBoolean(12))
    }

    private class TestPlayer(world: UYQTestWorld) : EntityPlayer(world, GameProfile(UUID.randomUUID(), "uyq-security")) {
        override fun addChatMessage(message: IChatComponent?) = Unit
        override fun canCommandSenderUseCommand(level: Int, command: String?): Boolean = false
        override fun getPlayerCoordinates() = ChunkCoordinates(0, 64, 0)
    }

    private class TestMP : EntityPlayerMP(
        null as MinecraftServer?, null as WorldServer?,
        GameProfile(UUID.randomUUID(), "uyq-mp"), null as ItemInWorldManager?,
    ) {
        override fun addChatMessage(message: IChatComponent?) = Unit
        override fun closeScreen() = Unit
        override fun canCommandSenderUseCommand(level: Int, command: String?): Boolean = false
        override fun getPlayerCoordinates() = ChunkCoordinates(0, 64, 0)
    }

    private fun serverPlayer(world: UYQTestWorld, console: TileUYQ21): TestMP {
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null) as Unsafe
        val player = unsafe.allocateInstance(TestMP::class.java) as TestMP
        player.worldObj = world
        player.capabilities = PlayerCapabilities().also { it.allowEdit = true }
        player.inventory = InventoryPlayer(player)
        player.posX = console.xCoord + 0.5
        player.posY = console.yCoord.toDouble()
        player.posZ = console.zCoord + 0.5
        val seat = console.ensureInstalledSeat()!!
        player.ridingEntity = seat
        seat.riddenByEntity = player
        return player
    }

    private fun serverContext(player: TestMP): MessageContext {
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null) as Unsafe
        val handler = unsafe.allocateInstance(NetHandlerPlayServer::class.java) as NetHandlerPlayServer
        handler.playerEntity = player
        val constructor = MessageContext::class.java.getDeclaredConstructor(net.minecraft.network.INetHandler::class.java, Side::class.java)
            .apply { isAccessible = true }
        return constructor.newInstance(handler, Side.SERVER)
    }

    private class PhysicalPowerFixture {
        val world = UYQTestWorld()
        val parts = TickEventManager.SidedParts(Side.SERVER)

        data class Chain(val console: TileUYQ21, val array: TileSPY1DV5)

        fun chain(z: Int): Chain {
            val console = TileUYQ21().also { it.seatSync = { _, _ -> } }
            val ads = TileUYK43_ADS()
            val cd = TileUYK43_CD()
            val terminal = TileUYK43_SPY1D()
            val array = TileSPY1DV5()
            listOf(console, ads, cd, terminal, array).forEachIndexed { index, tile ->
                world.install(listOf(0, 2, 4, 6, 10)[index], 64, z, tile)
                parts.registerCableTickUpdate(tile)
            }
            for (x in listOf(1, 3, 5, 7, 8, 9)) {
                val cable = TileCable(Vec3I(x, 64, z), CableKind.Gray)
                world.install(x, 64, z, cable)
                parts.registerCable(cable)
            }
            console.mode = UYQ21Mode.Missile
            return Chain(console, array)
        }

        fun reconcile() {
            parts.updateCable()
            TickEventManager.resetCableTickUpdate(false)
        }
    }
}
