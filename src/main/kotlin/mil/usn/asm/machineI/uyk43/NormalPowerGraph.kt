package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.CableDevice
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.WorldCableConnectionResolver
import mil.usn.asm.enums.ActsMode
import mil.usn.asm.radar.TileSPY1D
import mil.usn.asm.radar.TileSurfaceRadarBase
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import net.minecraft.tileentity.TileEntity
import java.util.ArrayDeque
import java.util.Collections
import java.util.IdentityHashMap

/** Bounded form of original C&D NORMAL portContainer walk/filter, over actual reciprocal ports. */
internal object NormalPowerGraph {
    const val MAX_NODES = 512
    const val MAX_EDGES = 2048
    const val MAX_TARGETS = 128

    fun collect(cd: TileUYK43_CD): List<TileEntity>? {
        val world = cd.worldObj ?: return null
        if (cd.actsMode != ActsMode.Normal || !live(cd, world)) return null
        if (!world.isRemote && !TickEventManager.canBCheck(false)) return null
        val resolver = cd.portContainer.resolver
        if (!world.isRemote && resolver !is WorldCableConnectionResolver) return null

        val visited = Collections.newSetFromMap(IdentityHashMap<CableDevice, Boolean>())
        val queue = ArrayDeque<CableDevice>()
        val targets = ArrayList<TileEntity>()
        val seenConnections = Collections.newSetFromMap(IdentityHashMap<Connection<*, *>, Boolean>())
        visited.add(cd)
        queue.add(cd)
        var edges = 0
        while (!queue.isEmpty()) {
            val current = queue.removeFirst()
            if (!live(current as? TileEntity ?: return null, world)) return null
            if (current !== cd && current is IPowerControlledByUser && allowedTarget(current)) {
                if (targets.size >= MAX_TARGETS) return null
                targets.add(current as TileEntity)
            }
            val ports = current.portContainer ?: return null
            val (masters, slaves, infinity) = ports.allPorts()
            val links = sequenceOf(
                masters.asSequence().mapNotNull { it.connection },
                slaves.asSequence().mapNotNull { it.connection },
                infinity.asSequence().flatMap { it.connected().asSequence().mapNotNull { port -> port.connection } },
            ).flatten()
            for (link in links) {
                if (++edges > MAX_EDGES) return null
                if (link.from.connection !== link || link.to.connection !== link) return null
                val from = link.masterTile as? TileEntity ?: return null
                val to = link.slaveTile as? TileEntity ?: return null
                if (!live(from, world) || !live(to, world)) return null
                if (!world.isRemote && !link.isValid(resolver)) return null
                seenConnections.add(link)
                val next = if (current === link.masterTile) link.slaveTile else if (current === link.slaveTile) link.masterTile else return null
                if (visited.add(next)) {
                    if (visited.size > MAX_NODES) return null
                    queue.add(next)
                }
            }
        }
        // A link can be invalidated during a snapshot by another topology phase; fail closed.
        if (seenConnections.any { it.from.connection !== it || it.to.connection !== it } ||
            (!world.isRemote && !TickEventManager.canBCheck(false))) return null
        return targets
    }

    fun allowedTarget(target: IPowerControlledByUser): Boolean =
        target is TileUYK43_SPY1D || target is TileSPY1D || target is TileSurfaceRadarBase || target is TileUSC42 || target is TileCIWSBlock1B

    private fun live(tile: TileEntity, world: net.minecraft.world.World): Boolean =
        !tile.isInvalid && tile.worldObj === world &&
            world.blockExists(tile.xCoord, tile.yCoord, tile.zCoord) &&
            world.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) === tile
}
