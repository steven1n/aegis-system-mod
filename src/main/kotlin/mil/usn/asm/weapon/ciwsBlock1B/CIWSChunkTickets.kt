package mil.usn.asm.weapon.ciwsBlock1B

import cpw.mods.fml.common.eventhandler.EventPriority
import cpw.mods.fml.common.eventhandler.SubscribeEvent
import com.google.common.collect.Multimap
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS
import net.minecraft.world.ChunkCoordIntPair
import net.minecraft.world.World
import net.minecraft.world.WorldServer
import net.minecraftforge.common.ForgeChunkManager
import net.minecraftforge.common.ForgeChunkManager.Ticket
import net.minecraftforge.common.ForgeChunkManager.Type
import net.minecraftforge.event.world.WorldEvent
import java.util.IdentityHashMap

/** CIWS-owned ENTITY tickets. All methods run on the owning server thread. */
object CIWSChunkTickets : ForgeChunkManager.OrderedLoadingCallback {
    const val PER_BULLET_PAIRS = 25
    const val WORLD_TICKETS = 128
    const val WORLD_PAIRS = 512
    const val SERVER_TICKETS = 256
    const val SERVER_PAIRS = 1024

    private data class Held(val ticket: Ticket, val chunks: MutableSet<ChunkCoordIntPair>,
                            var reservedPairs: Int,
                            var mutating: Boolean = false,
                            var retirePending: Boolean = false) {
        val accountedPairs get() = maxOf(chunks.size, reservedPairs)
    }
    private val byWorld = IdentityHashMap<World, IdentityHashMap<EntityBulletCIWS, Held>>()
    // Forge 1.7.10 exposes forced membership but not ticket-table membership.
    // Read its exact private table without mutation; reflection failure denies admission.
    private val ticketTableField by lazy {
        ForgeChunkManager::class.java.getDeclaredField("tickets").apply { isAccessible = true }
    }
    private var registered = false

    fun register() {
        if (registered) return
        ForgeChunkManager.setForcedChunkLoadingCallback(AegisSystemMod, this)
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(this)
        registered = true
    }

    /** All three positioned entities and first-update covers are admitted as one volley. */
    fun reserveVolley(shots: List<EntityBulletCIWS>): Boolean {
        if (shots.size != 3) return false
        val world = shots[0].worldObj as? WorldServer ?: return false
        if (shots.any { it.worldObj !== world || it.isDead }) return false
        val covers = shots.indices.map {
            CIWSSweepAdmission.movement(shots[it], EntityBulletCIWS.firstStepFactor(3 - it)) ?: return false
        }
        val count = byWorld[world]?.size ?: 0
        val total = byWorld.values.sumOf { it.size }
        val pairs = byWorld[world]?.values?.sumOf { it.accountedPairs } ?: 0
        val totalPairs = byWorld.values.sumOf { map -> map.values.sumOf { it.accountedPairs } }
        val needed = covers.sumOf { it.size }
        if (covers.any { it.size > PER_BULLET_PAIRS } || count + 3 > WORLD_TICKETS ||
            total + 3 > SERVER_TICKETS || pairs + needed > WORLD_PAIRS ||
            totalPairs + needed > SERVER_PAIRS) return false
        if (ForgeChunkManager.ticketCountAvailableFor(AegisSystemMod, world) < 3) return false
        val configuredDepth = ForgeChunkManager.getMaxChunkDepthFor(AegisSystemMod.DOMAIN)
        if (configuredDepth > 0 && covers.any { it.size > configuredDepth }) return false
        val acquired = mutableListOf<EntityBulletCIWS>()
        try {
            // Acquire and publish all three pair reservations before any force/load event can reenter.
            for ((index, bullet) in shots.withIndex()) {
                val ticket = ForgeChunkManager.requestTicket(AegisSystemMod, world, Type.ENTITY) ?: return rollback(acquired)
                val held = Held(ticket, linkedSetOf(), covers[index].size)
                byWorld.getOrPut(world) { IdentityHashMap() }[bullet] = held
                acquired.add(bullet)
                if (!ticketIsActive(world, ticket)) return rollback(acquired)
                ticket.bindEntity(bullet)
                if (configuredDepth > 0) ticket.setChunkListDepth(minOf(PER_BULLET_PAIRS, configuredDepth))
            }
            for ((index, bullet) in shots.withIndex()) {
                if (!replace(bullet, covers[index])) return rollback(acquired)
            }
            for (bullet in shots) byWorld[world]?.get(bullet)?.reservedPairs = 0
            return true
        } catch (failure: Exception) {
            mil.usn.asm.Logger.warn("CIWS ticket reservation failed: {}", failure.toString())
            return rollback(acquired)
        }
    }

    private fun rollback(acquired: List<EntityBulletCIWS>): Boolean {
        acquired.forEach { releaseActive(it) }
        return false
    }

    fun admitStep(bullet: EntityBulletCIWS): Boolean =
        CIWSSweepAdmission.movement(bullet)?.let { replace(bullet, it) } ?: false

    fun admitImpact(bullet: EntityBulletCIWS, x: Double, y: Double, z: Double): Boolean {
        val base = CIWSSweepAdmission.impactBase(bullet, x, y, z) ?: return false
        if (!replace(bullet, base)) return false
        val complete = CIWSSweepAdmission.impactCandidates(bullet, x, y, z, base) ?: return false
        return replace(bullet, complete)
    }

    private fun replace(bullet: EntityBulletCIWS, next: Set<ChunkCoordIntPair>): Boolean {
        val world = bullet.worldObj as? WorldServer ?: return false
        val held = byWorld[world]?.get(bullet) ?: return false
        if (bullet.isDead || held.retirePending || held.mutating || !ticketIsActive(world, held.ticket)) return false
        if (next.size > PER_BULLET_PAIRS ||
            held.ticket.getMaxChunkListDepth().let { it > 0 && next.size > it }) return false
        val worldPairs = byWorld[world]!!.values.sumOf { it.accountedPairs }
        val totalPairs = byWorld.values.sumOf { map -> map.values.sumOf { it.accountedPairs } }
        val delta = maxOf(next.size, held.reservedPairs) - held.accountedPairs
        if (worldPairs + delta > WORLD_PAIRS || totalPairs + delta > SERVER_PAIRS) return false
        val provider = world.theChunkProviderServer ?: return false
        try {
            // Do not transiently force old union new beyond this ticket's actual depth.
            for (old in held.chunks.toList()) if (old !in next) {
                held.mutating = true
                try { ForgeChunkManager.unforceChunk(held.ticket, old) }
                finally { held.mutating = false }
                held.chunks.remove(old)
                if (!stillOwned(world, bullet, held)) { releaseActive(bullet); return false }
            }
            for (chunk in next) if (chunk !in held.chunks) {
                held.mutating = true
                try { ForgeChunkManager.forceChunk(held.ticket, chunk) }
                finally { held.mutating = false }
                if (!stillOwned(world, bullet, held)) { releaseActive(bullet); return false }
                if (!ticketIsActive(world, held.ticket) || chunk !in held.ticket.chunkList ||
                    !ForgeChunkManager.getPersistentChunksFor(world).get(chunk).contains(held.ticket)) return false
                held.chunks.add(chunk)
                if (!provider.chunkExists(chunk.chunkXPos, chunk.chunkZPos))
                    provider.loadChunk(chunk.chunkXPos, chunk.chunkZPos) ?: return false
                if (!stillOwned(world, bullet, held) || !ticketIsActive(world, held.ticket) ||
                    !ForgeChunkManager.getPersistentChunksFor(world).get(chunk).contains(held.ticket)) {
                    releaseActive(bullet); return false
                }
            }
            return stillOwned(world, bullet, held) && ticketIsActive(world, held.ticket) && next.all {
                it in held.ticket.chunkList &&
                    ForgeChunkManager.getPersistentChunksFor(world).get(it).contains(held.ticket) &&
                    provider.chunkExists(it.chunkXPos, it.chunkZPos)
            }
        } catch (failure: Exception) {
            mil.usn.asm.Logger.warn("CIWS chunk admission failed: {}", failure.toString())
            return false
        }
    }

    private fun stillOwned(world: WorldServer, bullet: EntityBulletCIWS, held: Held): Boolean =
        !bullet.isDead && !held.retirePending && bullet.worldObj === world &&
            byWorld[world]?.get(bullet) === held && ticketIsActive(world, held.ticket)

    @Suppress("UNCHECKED_CAST")
    private fun ticketIsActive(world: World, ticket: Ticket): Boolean = runCatching {
        val table = ticketTableField.get(null) as? Map<World, Multimap<String, Ticket>> ?: return@runCatching false
        table[world]?.get(AegisSystemMod.DOMAIN)?.any { it === ticket } == true
    }.getOrDefault(false)

    fun releaseActive(bullet: EntityBulletCIWS) {
        val entry = byWorld.entries.firstOrNull { it.value.containsKey(bullet) } ?: return
        val world = entry.key
        val map = entry.value
        val held = map[bullet] ?: return
        if (held.mutating) { held.retirePending = true; return }
        map.remove(bullet)
        if (map.isEmpty()) byWorld.remove(world)
        try {
            // Forge's HIGHEST unload can run before our LOWEST observer. Once its
            // forced map is gone, even releaseTicket may call unsafe unforceChunk.
            val forgeMap = ForgeChunkManager.getPersistentChunksFor(world)
            val ownedChunks = held.ticket.chunkList
            val liveMap = ticketIsActive(world, held.ticket) &&
                ownedChunks.all { forgeMap.get(it).contains(held.ticket) }
            if (liveMap) {
                try {
                    held.chunks.toList().forEach { ForgeChunkManager.unforceChunk(held.ticket, it) }
                    if (ticketIsActive(world, held.ticket)) ForgeChunkManager.releaseTicket(held.ticket)
                } catch (failure: Exception) {
                    mil.usn.asm.Logger.warn("CIWS ticket release raced a World/Forge callback: {}", failure.toString())
                    bullet.localOnlyRetire()
                }
            } else bullet.localOnlyRetire()
            held.chunks.clear()
        } finally {
            bullet.clearOwnerReferences()
        }
    }

    /** Forge HIGHEST has already cleared this World's maps; only retire local references. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun onWorldUnload(event: WorldEvent.Unload) {
        byWorld.remove(event.world)?.keys?.toList()?.forEach { it.localOnlyRetire() }
    }

    fun serverStopped() {
        val remaining = byWorld.values.flatMap { it.keys.toList() }
        byWorld.clear()
        remaining.forEach { it.localOnlyRetire() }
    }

    override fun ticketsLoaded(tickets: MutableList<Ticket>, world: World, maxTicketCount: Int): MutableList<Ticket> {
        val retained = ArrayList<Ticket>(tickets.size)
        for (ticket in tickets) {
            val entity = ticket.entity
            if (ticket.type == Type.ENTITY && entity?.javaClass == EntityBulletCIWS::class.java) {
                (entity as EntityBulletCIWS).localOnlyRetire()
            } else retained.add(ticket)
        }
        return retained
    }

    override fun ticketsLoaded(tickets: MutableList<Ticket>, world: World) = Unit
}
