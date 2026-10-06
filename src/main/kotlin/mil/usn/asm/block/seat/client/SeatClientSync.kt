package mil.usn.asm.block.seat.client

import cpw.mods.fml.common.eventhandler.SubscribeEvent
import cpw.mods.fml.common.gameevent.TickEvent
import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.block.seat.EntitySeat
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.vector.Vec3I
import net.minecraft.client.Minecraft
import net.minecraft.world.World
import net.minecraftforge.event.world.WorldEvent

/** Bounded client-world pending associations for entity/Tile arrival ordering. */
@SideOnly(Side.CLIENT)
object SeatClientSync {
    private const val MAX_PENDING = 256
    private const val MAX_AGE_TICKS = 100L
    private data class Pending(val world: World, val pos: Vec3I, val entityId: Int,
                               val firstTick: Long, val tileAtReceipt: TileUYQ21?)
    private val pending = LinkedHashMap<Pair<Vec3I, Int>, Pending>()
    private var currentWorld: World? = null
    private var tick = 0L

    fun receive(receiptWorld: World, pos: Vec3I, entityId: Int) {
        receiveInWorld(receiptWorld, Minecraft.getMinecraft().theWorld, pos, entityId)
    }

    internal fun receiveInWorld(receiptWorld: World, world: World?, pos: Vec3I, entityId: Int) {
        world ?: return
        if (receiptWorld !== world) return
        if (currentWorld !== world) reset(world)
        val key = pos to entityId
        pending[key]?.let { existing ->
            if (tryApply(existing)) pending.remove(key)
            return
        }
        val tile = if (world.blockExists(pos.x, pos.y, pos.z)) world.getTileEntity(pos.x, pos.y, pos.z) else null
        if (tile != null && tile !is TileUYQ21) return
        val entry = Pending(world, pos, entityId, tick, tile as? TileUYQ21)
        if (tryApply(entry)) return
        if (pending.size >= MAX_PENDING) return
        pending[key] = entry
    }

    @SubscribeEvent
    fun onClientTick(event: TickEvent.ClientTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        tickInWorld(Minecraft.getMinecraft().theWorld)
    }

    internal fun tickInWorld(world: World?) {
        if (currentWorld !== world) reset(world)
        tick++
        val iterator = pending.values.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.world !== world || tick - entry.firstTick > MAX_AGE_TICKS ||
                tryApply(entry)) iterator.remove()
        }
    }

    @SubscribeEvent
    fun onWorldUnload(event: WorldEvent.Unload) {
        if (event.world === currentWorld) reset(null)
    }

    fun reset(world: World? = null) {
        pending.clear()
        currentWorld = world
        tick = 0L
    }

    internal val pendingCount: Int get() = pending.size

    private fun tryApply(entry: Pending): Boolean {
        val world = entry.world
        if (!world.blockExists(entry.pos.x, entry.pos.y, entry.pos.z)) return false
        val tile = world.getTileEntity(entry.pos.x, entry.pos.y, entry.pos.z)
        if (tile != null && tile !is TileUYQ21) return true
        if (entry.tileAtReceipt != null && tile !== entry.tileAtReceipt) return true
        val seat = world.getEntityByID(entry.entityId)
        if (seat != null && seat !is EntitySeat) return true
        val console = tile as? TileUYQ21 ?: return false
        val entitySeat = seat as? EntitySeat ?: return false
        if (console.isInvalid || console.worldObj !== world || entitySeat.worldObj !== world ||
            entitySeat.isDead || !console.seatAtExpectedPosition(entitySeat) ||
            (entitySeat.owner != null && entitySeat.owner !== console)) return true
        console.setSeat(-1, entitySeat)
        return true
    }
}
