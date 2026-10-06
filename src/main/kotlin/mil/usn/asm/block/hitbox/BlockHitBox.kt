package mil.usn.asm.block.hitbox

import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.Block
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.Entity
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.MovingObjectPosition
import net.minecraft.world.World

object BlockHitBox : BlockContainer(Material.rock), ICableConnectableBlock {
    val INSTANCE: BlockHitBox get() = this
    init {
        setBlockName("HitBoxBlock")
        // Invisible proxies still enter Forge's block-icon registration pass.
        // Use a shipped vanilla atlas entry instead of requesting a synthetic
        // MISSING_ICON_BLOCK_* resource for this inert internal block.
        setBlockTextureName("minecraft:iron_block")
    }

    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileHitBox()
    override fun hasTileEntity(metadata: Int) = true
    override fun isOpaqueCube() = false
    override fun renderAsNormalBlock() = false
    override fun getRenderType() = -1
    fun func_149745_a(metadata: Int) = 0
    override fun getItemDropped(metadata: Int, random: java.util.Random, fortune: Int) = null
    override fun getConnectableInfo(pos: Vec3I): CableConnectableInfo = CableConnectableInfo(emptySet())

    private fun tile(world: World, x: Int, y: Int, z: Int) = world.getTileEntity(x, y, z) as? TileHitBox

    override fun addCollisionBoxesToList(world: World, x: Int, y: Int, z: Int, search: AxisAlignedBB, boxes: MutableList<Any?>, entity: Entity?) {
        tile(world, x, y, z)?.linkedCore()?.let { core ->
            core.first.geometry.boxesAt(core.second, world.getBlockMetadata(core.second.x, core.second.y, core.second.z)).filter(search::intersectsWith).forEach(boxes::add)
        }
    }

    override fun getSelectedBoundingBoxFromPool(world: World, x: Int, y: Int, z: Int): AxisAlignedBB =
        tile(world, x, y, z)?.linkedCore()?.let { (block, pos) -> block.geometry.selectionAt(pos, world.getBlockMetadata(pos.x, pos.y, pos.z)) }
            ?: AxisAlignedBB.getBoundingBox(x.toDouble(), y.toDouble(), z.toDouble(), x + 1.0, y + 1.0, z + 1.0)

    override fun getCollisionBoundingBoxFromPool(world: World, x: Int, y: Int, z: Int): AxisAlignedBB? = null

    override fun removedByPlayer(world: World, player: EntityPlayer, x: Int, y: Int, z: Int, willHarvest: Boolean): Boolean {
        val target = tile(world, x, y, z)?.linkedCore()
        if (!world.isRemote && target != null) {
            world.func_147480_a(target.second.x, target.second.y, target.second.z, !player.capabilities.isCreativeMode)
            return true
        }
        return super.removedByPlayer(world, player, x, y, z, willHarvest)
    }

    override fun onBlockActivated(world: World, x: Int, y: Int, z: Int, player: EntityPlayer?, side: Int, hitX: Float, hitY: Float, hitZ: Float): Boolean {
        val target = tile(world, x, y, z)?.linkedCore() ?: return false
        return target.first.onBlockActivated(world, target.second.x, target.second.y, target.second.z, player, side, hitX, hitY, hitZ)
    }

    override fun getPickBlock(hit: MovingObjectPosition, world: World, x: Int, y: Int, z: Int, player: EntityPlayer): ItemStack? =
        tile(world, x, y, z)?.linkedCore()?.let { ItemStack(it.first) }

    override fun breakBlock(world: World, x: Int, y: Int, z: Int, old: Block, metadata: Int) {
        val target = tile(world, x, y, z)?.linkedCore()
        if (target != null && !BigBlockPlacement.isRemoving(world, target.second)) world.setBlockToAir(target.second.x, target.second.y, target.second.z)
        super.breakBlock(world, x, y, z, old, metadata)
    }
}
