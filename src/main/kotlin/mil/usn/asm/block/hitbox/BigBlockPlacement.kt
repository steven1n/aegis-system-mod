package mil.usn.asm.block.hitbox

import net.minecraft.block.Block
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.init.Blocks
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.AxisAlignedBB
import net.minecraft.world.World
import mil.usn.asm.TickEventManager

object BigBlockPlacement {
    private val removing = ThreadLocal.withInitial { mutableSetOf<Pair<World, BigBlockPos>>() }

    private data class Snapshot(val pos: BigBlockPos, val block: Block, val meta: Int, val tile: TileEntity?)

    /**
     * The transaction is deliberately expressed through this internal adapter.
     * The World adapter below is the only Forge-facing implementation; the seam
     * lets regression tests execute the exact preflight/commit/rollback path
     * without constructing a chunk provider or a live server.
     */
    internal interface Access {
        val remote: Boolean
        fun block(pos: BigBlockPos): Block
        fun metadata(pos: BigBlockPos): Int
        fun tile(pos: BigBlockPos): TileEntity?
        fun exists(pos: BigBlockPos): Boolean
        fun canEdit(pos: BigBlockPos): Boolean
        fun replaceable(pos: BigBlockPos): Boolean
        fun canPlace(block: BigBlockContainer, pos: BigBlockPos): Boolean
        fun noEntityCollision(box: AxisAlignedBB): Boolean
        fun set(pos: BigBlockPos, block: Block, metadata: Int): Boolean
        fun setTile(pos: BigBlockPos, tile: TileEntity)
        fun linkProxy(pos: BigBlockPos, core: BigBlockPos): Boolean
        fun clear(pos: BigBlockPos)
        fun restore(pos: BigBlockPos, block: Block, metadata: Int, tile: TileEntity?)
        fun rollback(cells: Set<BigBlockPos>, action: () -> Unit)
        fun placed(core: BigBlockPos, block: BigBlockContainer)
        fun consume()
        fun topologyChanged()
    }

    fun place(itemBlock: BigBlockContainer, stack: ItemStack, player: EntityPlayer, world: World, x: Int, y: Int, z: Int, side: Int): Boolean =
        place(itemBlock, stack.stackSize, itemBlock.placementMeta(player), side, BigBlockPos(x, y, z), WorldAccess(stack, player, world))

    internal fun place(itemBlock: BigBlockContainer, stackSize: Int, meta: Int, side: Int, clicked: BigBlockPos, access: Access): Boolean {
        if (stackSize <= 0 || side !in 0..5) return false
        if (access.remote) return true
        val base = adjustedPosition(access, clicked, side) ?: return false
        val offset = itemBlock.geometry.offsetFor(meta)
        val core = BigBlockPos(base.x + offset.x, base.y + offset.y, base.z + offset.z)
        val proxies = itemBlock.geometry.proxyCellsAt(core, meta)
        val cells = linkedSetOf(core).apply { addAll(proxies) }
        if (!preflight(itemBlock, access, cells, itemBlock.geometry.boxesAt(core, meta))) return false
        val snapshots = cells.map { Snapshot(it, access.block(it), access.metadata(it), access.tile(it)) }
        try {
            check(access.set(core, itemBlock, meta))
            proxies.forEach { pos ->
                check(access.set(pos, BlockHitBox.INSTANCE, 0))
                check(access.linkProxy(pos, core))
            }
        } catch (_: Throwable) {
            rollback(access, cells, snapshots)
            access.topologyChanged()
            return false
        }
        access.placed(core, itemBlock)
        access.consume()
        access.topologyChanged()
        return true
    }

    private fun adjustedPosition(access: Access, clicked: BigBlockPos, side: Int): BigBlockPos? {
        val existing = access.block(clicked)
        if (existing === Blocks.snow_layer && (access.metadata(clicked) and 7) < 1) return clicked
        if (access.replaceable(clicked)) return clicked
        return when (side) {
            0 -> BigBlockPos(clicked.x, clicked.y - 1, clicked.z); 1 -> BigBlockPos(clicked.x, clicked.y + 1, clicked.z); 2 -> BigBlockPos(clicked.x, clicked.y, clicked.z - 1)
            3 -> BigBlockPos(clicked.x, clicked.y, clicked.z + 1); 4 -> BigBlockPos(clicked.x - 1, clicked.y, clicked.z); 5 -> BigBlockPos(clicked.x + 1, clicked.y, clicked.z)
            else -> null
        }
    }

    private fun preflight(block: BigBlockContainer, access: Access, cells: Set<BigBlockPos>, boxes: List<AxisAlignedBB>): Boolean =
        cells.all { pos ->
            pos.y in 0..255 && access.exists(pos) && access.canEdit(pos) &&
                access.replaceable(pos) && access.canPlace(block, pos)
        } && boxes.all(access::noEntityCollision)

    private fun rollback(access: Access, cells: Set<BigBlockPos>, snapshots: List<Snapshot>) {
        access.rollback(cells) {
            cells.forEach(access::clear)
            snapshots.forEach { snap ->
                access.restore(snap.pos, snap.block, snap.meta, snap.tile)
            }
        }
    }

    private class WorldAccess(
        private val stack: ItemStack, private val player: EntityPlayer, private val world: World,
    ) : Access {
        override val remote get() = world.isRemote
        override fun block(pos: BigBlockPos) = world.getBlock(pos.x, pos.y, pos.z)
        override fun metadata(pos: BigBlockPos) = world.getBlockMetadata(pos.x, pos.y, pos.z)
        override fun tile(pos: BigBlockPos) = world.getTileEntity(pos.x, pos.y, pos.z)
        override fun exists(pos: BigBlockPos) = world.blockExists(pos.x, pos.y, pos.z)
        override fun canEdit(pos: BigBlockPos) = player.canPlayerEdit(pos.x, pos.y, pos.z, 1, stack)
        override fun replaceable(pos: BigBlockPos) = block(pos).isReplaceable(world, pos.x, pos.y, pos.z)
        override fun canPlace(block: BigBlockContainer, pos: BigBlockPos) = world.canPlaceEntityOnSide(block, pos.x, pos.y, pos.z, false, 1, player, stack)
        override fun noEntityCollision(box: AxisAlignedBB) = world.checkNoEntityCollision(box)
        override fun set(pos: BigBlockPos, block: Block, metadata: Int) = world.setBlock(pos.x, pos.y, pos.z, block, metadata, 3)
        override fun setTile(pos: BigBlockPos, tile: TileEntity) = world.setTileEntity(pos.x, pos.y, pos.z, tile)
        override fun linkProxy(pos: BigBlockPos, core: BigBlockPos): Boolean {
            val proxy = tile(pos) as? TileHitBox ?: TileHitBox().also { setTile(pos, it) }
            proxy.linkTo(core)
            return proxy.corePos == core
        }
        override fun clear(pos: BigBlockPos) { world.setBlockToAir(pos.x, pos.y, pos.z) }
        override fun restore(pos: BigBlockPos, block: Block, metadata: Int, tile: TileEntity?) {
            world.setBlock(pos.x, pos.y, pos.z, block, metadata, 3)
            tile?.let { setTile(pos, it) }
        }
        override fun rollback(cells: Set<BigBlockPos>, action: () -> Unit) {
            val guarded = cells.map { world to it }.toSet()
            removing.get().addAll(guarded)
            try {
                action()
            } finally {
                removing.get().removeAll(guarded)
            }
        }
        override fun placed(core: BigBlockPos, block: BigBlockContainer) {
            block.onBlockPlacedBy(world, core.x, core.y, core.z, player, stack)
            world.playSoundEffect(core.x + .5, core.y + .5, core.z + .5, block.stepSound.func_150496_b(), (block.stepSound.getVolume() + 1.0f) / 2.0f, block.stepSound.getPitch() * .8f)
        }
        override fun consume() { if (!player.capabilities.isCreativeMode) stack.stackSize-- }
        override fun topologyChanged() { TickEventManager.setUpdateAuto(world.isRemote) }
    }

    fun isRemoving(world: World, pos: BigBlockPos): Boolean = (world to pos) in removing.get()

    fun removeOwnedProxies(world: World, core: BigBlockPos, geometry: BigBlockGeometry.Structure, meta: Int) {
        if (!removing.get().add(world to core)) return
        try {
            geometry.proxyCellsAt(core, meta).forEach { pos ->
                val proxy = world.getTileEntity(pos.x, pos.y, pos.z) as? TileHitBox
                if (world.getBlock(pos.x, pos.y, pos.z) === BlockHitBox.INSTANCE && proxy?.corePos == core) world.setBlockToAir(pos.x, pos.y, pos.z)
            }
        } finally { removing.get().remove(world to core) }
        TickEventManager.setUpdateAuto(world.isRemote)
    }
}
