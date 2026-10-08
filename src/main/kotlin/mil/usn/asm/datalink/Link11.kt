package mil.usn.asm.datalink

import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.enums.ActsMode
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.machineO.usc42.TileUSC42
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World
import java.util.IdentityHashMap

/** Original shared-access channel, scoped to one installed server World by [Link11]. */
internal class Link11Channel(val masterCD: TileUYK43_CD) {
    val participated = mutableListOf(masterCD)
    val participatedSize: Int get() = participated.size
    var lastProducerTick: Long? = null
}

/** The exact three reciprocal legs, not a cached port count or an arbitrary nearby CD. */
internal data class Link11Route(
    val cd: TileUYK43_CD,
    val link: TileUYK43_LINK,
    val bridge: TileUYK44DataLINK11,
    val usc: TileUSC42,
)

internal fun installedLink11Route(cd: TileUYK43_CD, requirePower: Boolean): Link11Route? {
    val world = cd.worldObj ?: return null
    if (world.isRemote || cd.mode != UYK43Type.CD || cd.actsMode != ActsMode.Normal || !installed(world, cd)) return null
    val first = cd.linkPort.connection ?: return null
    if (!cd.linkPort.accept || first.from !== cd.linkPort || first.signalKind != SignalKind.Gray ||
        !first.to.accept || first.to.connection !== first) return null
    val link = first.to.owner
    if (link.mode != UYK43Type.LINK || link.cdPort.connection !== first || !installed(world, link)) return null

    val second = link.uyk44Port.connection ?: return null
    if (!link.uyk44Port.accept || second.to !== link.uyk44Port || second.signalKind != SignalKind.Gray ||
        !second.from.accept || second.from.connection !== second) return null
    val bridge = second.from.owner
    if (bridge.mode != UYK44Type.DataLINK11 || bridge.uyk43Port.connection !== second || !installed(world, bridge)) return null

    val third = bridge.usc42Port.connection ?: return null
    if (!bridge.usc42Port.accept || third.to !== bridge.usc42Port || third.signalKind != SignalKind.White ||
        !third.from.accept || third.from.connection !== third) return null
    val usc = third.from.owner
    if (usc.uykPort.connection !== third || !installed(world, usc) || requirePower && !usc.power) return null
    return Link11Route(cd, link, bridge, usc)
}

internal fun installed(world: World, tile: TileEntity): Boolean =
    !tile.isInvalid && tile.worldObj === world &&
        world.blockExists(tile.xCoord, tile.yCoord, tile.zCoord) &&
        world.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) === tile

/** Server-thread owner. Identity-keyed worlds cannot exchange entity IDs or radar access. */
internal object Link11 {
    private const val MAX_CHANNELS = 128
    private const val MAX_MEMBERS = 64
    private const val MAX_WAITING = 256
    private const val JOIN_DISTANCE_SQUARED = 2.209E9

    private class WorldState {
        val channels = HashMap<Int, Link11Channel>()
        val waiting = HashMap<Int, MutableList<TileUYK43_CD>>()
        fun waitingCount(): Int = waiting.values.sumOf { it.size }
    }

    private val worlds = IdentityHashMap<World, WorldState>()

    enum class Result { APPLIED, NOTHING, TOO_FAR, DENIED }

    /** At server start/stop retire access bindings before releasing world references. */
    fun init() {
        worlds.values.toList().forEach { state ->
            state.channels.values.toList().forEach { channel ->
                channel.participated.toList().forEach { member -> member.resetLink11Membership() }
            }
            state.waiting.values.flatten().forEach {
                it.discardLink11Restore()
                it.setLink11SettingForcibly(Link11Mode.Single, 0)
            }
        }
        worlds.clear()
    }

    fun clearWorld(world: World) {
        val state = worlds.remove(world) ?: return
        state.channels.values.toList().forEach { channel ->
            channel.participated.toList().forEach { it.resetLink11Membership() }
        }
        state.waiting.values.flatten().forEach {
            it.discardLink11Restore()
            it.setLink11SettingForcibly(Link11Mode.Single, 0)
        }
    }

    /** Effective state only. A saved Join waiting for its master remains effective Single. */
    fun effective(cd: TileUYK43_CD): Pair<Link11Mode, Int> {
        val state = worlds[cd.worldObj] ?: return Link11Mode.Single to 0
        for ((number, channel) in state.channels) {
            if (channel.masterCD === cd) return Link11Mode.Open to number
            if (channel.participated.any { it === cd }) return Link11Mode.Join to number
        }
        return Link11Mode.Single to 0
    }

    fun channel(cd: TileUYK43_CD): Link11Channel? {
        val (mode, number) = effective(cd)
        if (mode != Link11Mode.Open) return null
        return worlds[cd.worldObj]?.channels?.get(number)?.takeIf { it.masterCD === cd }
    }

    /** Recheck every contributor immediately before the one shared radar update. */
    fun participantsForProducer(master: TileUYK43_CD): List<TileUYK43_CD>? {
        val channel = channel(master) ?: return null
        val world = master.worldObj ?: return null
        // A dirty topology is not proof that a captured route disappeared. Suppress the
        // producer until the ordered Cable cycle settles, then reconcile exact identities.
        if (!TickEventManager.canBCheck(false)) return null
        channel.participated.toList().forEach { member ->
            if (!installed(world, member) || installedLink11Route(member, true) == null ||
                !member.isLink11Quiescent()) retire(member)
        }
        return channel(master)?.participated?.toList()
    }

    /** One shared radar scan per effective channel per server tick, even if a tile callback repeats. */
    fun claimProducerTick(master: TileUYK43_CD, tick: Long): Boolean {
        val channel = channel(master) ?: return false
        if (channel.lastProducerTick == tick) return false
        channel.lastProducerTick = tick
        return true
    }

    /** Validate the desired operation first; failures do not release an existing channel. */
    fun process(cd: TileUYK43_CD, mode: Link11Mode, number: Int): Result {
        val world = cd.worldObj ?: return Result.DENIED
        if (world.isRemote || !installed(world, cd)) return Result.DENIED
        if (mode == Link11Mode.Single) {
            if (number != 0) return Result.DENIED
            retire(cd)
            return Result.APPLIED
        }
        if (!TickEventManager.canBCheck(false) ||
            number !in (if (mode == Link11Mode.Join) 0..999999 else 1..999999) ||
            installedLink11Route(cd, true) == null || !cd.isLink11Quiescent()) return Result.DENIED
        val state = worlds[world]
        val old = effective(cd)
        if (old == (mode to number)) return Result.APPLIED
        if (mode == Link11Mode.Open) {
            if (state?.channels?.get(number) != null) return Result.DENIED
            if ((state?.channels?.size ?: 0) >= MAX_CHANNELS) return Result.DENIED
            retire(cd)
            val destination = worlds.getOrPut(world) { WorldState() }
            val channel = Link11Channel(cd)
            destination.channels[number] = channel
            cd.setLink11SettingForcibly(Link11Mode.Open, number)
            promoteWaiting(world, destination, number, channel)
            return Result.APPLIED
        }
        val channel = state?.channels?.get(number) ?: return Result.NOTHING
        if (channel.masterCD === cd) return Result.DENIED
        if (!validMaster(world, channel)) return Result.NOTHING
        if (!inOriginalJoinRange(channel.masterCD, cd)) return Result.TOO_FAR
        if (channel.participated.size >= MAX_MEMBERS) return Result.DENIED
        retire(cd)
        channel.participated.add(cd)
        cd.changeLink11Access(channel.masterCD.erAccess)
        cd.setLink11SettingForcibly(Link11Mode.Join, number)
        return Result.APPLIED
    }

    /** Called only from the installed CD server update, never from readFromNBT. */
    fun reconcile(cd: TileUYK43_CD) {
        val world = cd.worldObj ?: return
        if (world.isRemote || !installed(world, cd)) {
            retire(cd)
            return
        }
        // Keep effective membership and pending NBT restore intent until the ordered topology
        // phases settle. The next installed server update validates the actual required route.
        if (!TickEventManager.canBCheck(false)) return
        val effective = effective(cd)
        if (effective.first != Link11Mode.Single) {
            val state = worlds[world]
            val channel = state?.channels?.get(effective.second)
            if (channel == null || !validMaster(world, channel) || installedLink11Route(cd, true) == null ||
                !cd.isLink11Quiescent()) retire(cd)
        }
        val intent = cd.pendingLink11Restore ?: return
        if (installedLink11Route(cd, true) == null) {
            if (worlds[world]?.waiting?.values?.any { list -> list.any { it === cd } } == true) retire(cd)
            return
        }
        if (!cd.isLink11Quiescent()) {
            // retire also removes an already-enqueued waiter; clearing only its
            // intent would leave a stale reference that could be promoted later.
            retire(cd)
            return
        }
        val (mode, number) = intent
        if (mode == Link11Mode.Join && worlds[world]?.channels?.get(number) == null) {
            if (number !in 1..999999 || !waitForJoin(cd, number)) {
                cd.discardLink11Restore()
                cd.setLink11SettingForcibly(Link11Mode.Single, 0)
            }
            return
        }
        cd.discardLink11Restore()
        if (process(cd, mode, number) != Result.APPLIED) cd.setLink11SettingForcibly(Link11Mode.Single, 0)
    }

    private fun waitForJoin(cd: TileUYK43_CD, number: Int): Boolean {
        val world = cd.worldObj ?: return false
        val state = worlds.getOrPut(world) { WorldState() }
        if (state.waiting.values.any { list -> list.any { it === cd } }) return true
        if (state.waitingCount() >= MAX_WAITING) return false
        state.waiting.getOrPut(number) { ArrayList() }.add(cd)
        return true
    }

    private fun promoteWaiting(world: World, state: WorldState, number: Int, channel: Link11Channel) {
        val pending = state.waiting.remove(number) ?: return
        pending.forEach { cd ->
            if (cd.pendingLink11Restore != (Link11Mode.Join to number)) return@forEach
            cd.discardLink11Restore()
            if (installed(world, cd) && installedLink11Route(cd, true) != null && cd.isLink11Quiescent() &&
                validMaster(world, channel) && inOriginalJoinRange(channel.masterCD, cd) &&
                channel.participated.size < MAX_MEMBERS) {
                channel.participated.add(cd)
                cd.changeLink11Access(channel.masterCD.erAccess)
                cd.setLink11SettingForcibly(Link11Mode.Join, number)
            } else cd.setLink11SettingForcibly(Link11Mode.Single, 0)
        }
    }

    private fun validMaster(world: World, channel: Link11Channel): Boolean =
        installed(world, channel.masterCD) && installedLink11Route(channel.masterCD, true) != null &&
            channel.masterCD.isLink11Quiescent()

    private fun inOriginalJoinRange(master: TileUYK43_CD, join: TileUYK43_CD): Boolean {
        val dx = master.xCoord + 0.5 - join.xCoord
        val dy = master.yCoord + 0.5 - join.yCoord
        val dz = master.zCoord + 0.5 - join.zCoord
        return dx * dx + dy * dy + dz * dz < JOIN_DISTANCE_SQUARED
    }

    fun retire(cd: TileUYK43_CD) {
        val world = cd.worldObj ?: run {
            cd.discardLink11Restore()
            cd.setLink11SettingForcibly(Link11Mode.Single, 0)
            return
        }
        val state = worlds[world] ?: run {
            if (cd.link11mode == Link11Mode.Single && cd.pendingLink11Restore == null) return
            cd.discardLink11Restore()
            cd.setLink11SettingForcibly(Link11Mode.Single, 0)
            return
        }
        state.waiting.values.forEach { list -> list.removeAll { it === cd } }
        state.waiting.entries.removeAll { it.value.isEmpty() }
        val owned = state.channels.entries.firstOrNull { it.value.masterCD === cd }
        if (owned != null) {
            state.channels.remove(owned.key)
            owned.value.participated.toList().forEach { member -> member.resetLink11Membership() }
        } else {
            state.channels.values.forEach { channel ->
                if (channel.participated.removeAll { it === cd }) cd.resetLink11Membership()
            }
        }
        val hadPendingRestore = cd.pendingLink11Restore != null
        cd.discardLink11Restore()
        if (effective(cd).first == Link11Mode.Single && cd.link11mode != Link11Mode.Single) {
            if (hadPendingRestore) cd.setLink11SettingForcibly(Link11Mode.Single, 0)
            else cd.resetLink11Membership()
        }
        if (state.channels.isEmpty() && state.waiting.isEmpty()) worlds.remove(world)
    }
}
