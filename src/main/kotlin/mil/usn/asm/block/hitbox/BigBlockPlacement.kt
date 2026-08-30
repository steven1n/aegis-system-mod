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

    fun place(itemBlock: BigBlockContainer, stack: ItemStack, player: EntityPlayer, world: World, x: Int, y: Int, z: Int, side: Int): Boolean {
        if (stack.stackSize <= 0 || side !in 0..5) return false
        if (world.isRemote) return true
        val base = adjustedPosition(world, x, y, z, side) ?: return false
        val meta = itemBlock.placementMeta(player)
        val offset = itemBlock.geometry.offsetFor(meta)
        val core = BigBlockPos(base.x + offset.x, base.y + offset.y, base.z + offset.z)
        val proxies = itemBlock.geometry.proxyCellsAt(core, meta)
        val cells = linkedSetOf(core).apply { addAll(proxies) }
        if (!preflight(itemBlock, player, world, cells, itemBlock.geometry.boxesAt(core, meta))) return false
        val snapshots = cells.map { Snapshot(it, world.getBlock(it.x, it.y, it.z), world.getBlockMetadata(it.x, it.y, it.z), world.getTileEntity(it.x, it.y, it.z)) }
        try {
            check(world.setBlock(core.x, core.y, core.z, itemBlock, meta, 3))
            proxies.forEach { pos ->
                check(world.setBlock(pos.x, pos.y, pos.z, BlockHitBox.INSTANCE, 0, 3))
                val proxy = world.getTileEntity(pos.x, pos.y, pos.z) as? TileHitBox
                    ?: TileHitBox().also { world.setTileEntity(pos.x, pos.y, pos.z, it) }
                proxy.linkTo(core)
            }
        } catch (_: Throwable) {
            rollback(world, cells, snapshots)
            TickEventManager.setUpdateAuto(world.isRemote)
            return false
        }
        itemBlock.onBlockPlacedBy(world, core.x, core.y, core.z, player, stack)
        world.playSoundEffect(core.x + .5, core.y + .5, core.z + .5, itemBlock.stepSound.func_150496_b(), (itemBlock.stepSound.getVolume() + 1.0f) / 2.0f, itemBlock.stepSound.getPitch() * .8f)
        if (!player.capabilities.isCreativeMode) stack.stackSize--
        TickEventManager.setUpdateAuto(world.isRemote)
        return true
    }

    private fun adjustedPosition(world: World, x: Int, y: Int, z: Int, side: Int): BigBlockPos? {
        val existing = world.getBlock(x, y, z)
        if (existing === Blocks.snow_layer && (world.getBlockMetadata(x, y, z) and 7) < 1) return BigBlockPos(x, y, z)
        if (existing.isReplaceable(world, x, y, z)) return BigBlockPos(x, y, z)
        return when (side) {
            0 -> BigBlockPos(x, y - 1, z); 1 -> BigBlockPos(x, y + 1, z); 2 -> BigBlockPos(x, y, z - 1)
            3 -> BigBlockPos(x, y, z + 1); 4 -> BigBlockPos(x - 1, y, z); 5 -> BigBlockPos(x + 1, y, z)
            else -> null
        }
    }

    private fun preflight(block: BigBlockContainer, player: EntityPlayer, world: World, cells: Set<BigBlockPos>, boxes: List<AxisAlignedBB>): Boolean =
        cells.all { pos ->
            pos.y in 0..255 && world.blockExists(pos.x, pos.y, pos.z) && player.canPlayerEdit(pos.x, pos.y, pos.z, 1, ItemStack(block)) &&
                world.getBlock(pos.x, pos.y, pos.z).isReplaceable(world, pos.x, pos.y, pos.z) &&
                world.canPlaceEntityOnSide(block, pos.x, pos.y, pos.z, false, 1, player, ItemStack(block))
        } && boxes.all { world.checkNoEntityCollision(it) }

    private fun rollback(world: World, cells: Set<BigBlockPos>, snapshots: List<Snapshot>) {
        removing.get().addAll(cells.map { world to it })
        try {
            cells.forEach { world.setBlockToAir(it.x, it.y, it.z) }
            snapshots.forEach { snap ->
                world.setBlock(snap.pos.x, snap.pos.y, snap.pos.z, snap.block, snap.meta, 3)
                snap.tile?.let { world.setTileEntity(snap.pos.x, snap.pos.y, snap.pos.z, it) }
            }
        } finally { removing.get().removeAll(cells.map { world to it }.toSet()) }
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
