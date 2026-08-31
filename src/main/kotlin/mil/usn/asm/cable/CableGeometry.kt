package mil.usn.asm.cable

import net.minecraft.block.Block
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.EnumFacing
import net.minecraft.world.IBlockAccess

/**
 * The complete local shape of a cable block.  This deliberately derives only
 * from locally synchronised block and TileEntity state: it is presentation and
 * physical shape data, never CableNetwork or port-connection state.
 */
object CableGeometry {
    val center: AxisAlignedBB = box(0.4, 0.4, 0.4, 0.6, 0.6, 0.6)

    data class Connection(val extensionLength: Double = 0.0)

    data class Shape(private val connections: Map<EnumFacing, Connection>) {
        val connectedFacings: Set<EnumFacing>
            get() = connections.keys

        fun connectionAt(facing: EnumFacing): Connection? = connections[facing]

        /** Separate components preserve the empty corners at junctions. */
        fun localComponents(): List<AxisAlignedBB> = buildList {
            add(copyOf(center))
            connections.forEach { (facing, connection) ->
                add(armFor(facing))
                if (connection.extensionLength > 0.0) add(extensionFor(facing, connection.extensionLength))
            }
        }

        /** The selected outline is the envelope only; it is never collision. */
        fun localSelectionEnvelope(): AxisAlignedBB = union(localComponents())
    }

    /**
     * The single side-neutral connection predicate used by every Cable shape
     * consumer.  Invalid source metadata and invalid aliases fail closed.
     */
    fun shapeAt(world: IBlockAccess, x: Int, y: Int, z: Int): Shape {
        val sourceKind = CableKind.values().getOrNull(world.getBlockMetadata(x, y, z)) ?: return Shape(emptyMap())
        val connections = linkedMapOf<EnumFacing, Connection>()
        EnumFacing.values().forEach { facing ->
            connectionAt(world, x, y, z, sourceKind, facing)?.let { connections[facing] = it }
        }
        return Shape(connections)
    }

    fun connectionAt(
        world: IBlockAccess,
        x: Int,
        y: Int,
        z: Int,
        sourceKind: CableKind,
        facing: EnumFacing,
    ): Connection? {
        val targetX = x + facing.frontOffsetX
        val targetY = y + facing.frontOffsetY
        val targetZ = z + facing.frontOffsetZ
        val targetBlock = world.getBlock(targetX, targetY, targetZ)
        val targetTile = world.getTileEntity(targetX, targetY, targetZ)
        val targetInfo = targetConnectableInfo(world, targetBlock, targetTile, targetX, targetY, targetZ) ?: return null
        if (sourceKind.signals().intersect(targetInfo.connectableSignals).isEmpty()) return null
        val extension = (targetTile as? ICableConnectableTile)
            ?.getCableExtendedLong(facing)
            ?.takeIf { it.isFinite() && it in 0.0..1.0 }
            ?: 0.0
        return Connection(extension)
    }

    /** Test seam for every 6-bit connection mask. */
    fun shapeForMask(mask: Int, extensions: Map<EnumFacing, Double> = emptyMap()): Shape {
        val connections = linkedMapOf<EnumFacing, Connection>()
        EnumFacing.values().forEachIndexed { index, facing ->
            if ((mask and (1 shl index)) != 0) {
                val extension = extensions[facing]?.takeIf { it.isFinite() && it in 0.0..1.0 } ?: 0.0
                connections[facing] = Connection(extension)
            }
        }
        return Shape(connections)
    }

    /** Use Forge's actual offsets instead of assuming enum-name axis signs. */
    fun armFor(facing: EnumFacing): AxisAlignedBB = componentFor(facing, 0.0, 0.4, 0.6, 1.0)

    fun extensionFor(facing: EnumFacing, length: Double): AxisAlignedBB = componentFor(facing, -length, 0.0, 1.0, 1.0 + length)

    /** Same extension expressed in the neighboring endpoint block's local coordinates. */
    fun extensionAtEndpointFor(facing: EnumFacing, length: Double): AxisAlignedBB =
        offset(extensionFor(facing, length), -facing.frontOffsetX, -facing.frontOffsetY, -facing.frontOffsetZ)

    fun worldComponentsAt(world: IBlockAccess, x: Int, y: Int, z: Int): List<AxisAlignedBB> =
        shapeAt(world, x, y, z).localComponents().map { offset(it, x, y, z) }

    fun worldSelectionEnvelopeAt(world: IBlockAccess, x: Int, y: Int, z: Int): AxisAlignedBB =
        offset(shapeAt(world, x, y, z).localSelectionEnvelope(), x, y, z)

    fun offset(box: AxisAlignedBB, x: Int, y: Int, z: Int): AxisAlignedBB =
        box(box.minX + x, box.minY + y, box.minZ + z, box.maxX + x, box.maxY + y, box.maxZ + z)

    fun copyOf(box: AxisAlignedBB): AxisAlignedBB = box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ)

    private fun targetConnectableInfo(
        world: IBlockAccess,
        targetBlock: Block,
        targetTile: TileEntity?,
        x: Int,
        y: Int,
        z: Int,
    ): CableConnectableInfo? {
        return when {
            targetBlock === BlockCable -> CableKind.values().getOrNull(world.getBlockMetadata(x, y, z))
                ?.let { CableConnectableInfo(it.signals()) }
            targetTile is CableDeviceAlias -> {
                val core = targetTile.resolveCableDevice() ?: return null
                val corePos = core.pos
                if (world.getTileEntity(corePos.x, corePos.y, corePos.z) !== core) return null
                (world.getBlock(corePos.x, corePos.y, corePos.z) as? ICableConnectableBlock)?.getConnectableInfo(corePos)
            }
            targetBlock is ICableConnectableBlock -> targetBlock.getConnectableInfo(mil.usn.asm.vector.Vec3I(x, y, z))
            else -> null
        }
    }

    private fun CableKind.signals(): Set<SignalKind> = SignalKind.values().filterTo(linkedSetOf()) { this in it.cables }

    private fun componentFor(facing: EnumFacing, negativeMin: Double, negativeMax: Double, positiveMin: Double, positiveMax: Double): AxisAlignedBB = when {
        facing.frontOffsetX > 0 -> box(positiveMin, 0.4, 0.4, positiveMax, 0.6, 0.6)
        facing.frontOffsetX < 0 -> box(negativeMin, 0.4, 0.4, negativeMax, 0.6, 0.6)
        facing.frontOffsetY > 0 -> box(0.4, positiveMin, 0.4, 0.6, positiveMax, 0.6)
        facing.frontOffsetY < 0 -> box(0.4, negativeMin, 0.4, 0.6, negativeMax, 0.6)
        facing.frontOffsetZ > 0 -> box(0.4, 0.4, positiveMin, 0.6, 0.6, positiveMax)
        facing.frontOffsetZ < 0 -> box(0.4, 0.4, negativeMin, 0.6, 0.6, negativeMax)
        else -> error("Unsupported cable facing: $facing")
    }

    private fun union(boxes: List<AxisAlignedBB>): AxisAlignedBB {
        val minX = boxes.minOf { it.minX }
        val minY = boxes.minOf { it.minY }
        val minZ = boxes.minOf { it.minZ }
        val maxX = boxes.maxOf { it.maxX }
        val maxY = boxes.maxOf { it.maxY }
        val maxZ = boxes.maxOf { it.maxZ }
        return box(minX, minY, minZ, maxX, maxY, maxZ)
    }

    private fun box(minX: Double, minY: Double, minZ: Double, maxX: Double, maxY: Double, maxZ: Double): AxisAlignedBB =
        AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ)
}
