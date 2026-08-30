package mil.usn.asm.block.hitbox

import mil.usn.asm.AegisSystemMod
import net.minecraft.block.Block
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityLivingBase
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.MathHelper
import net.minecraft.world.World

abstract class BigBlockContainer(val geometry: BigBlockGeometry.Structure) : BlockContainer(Material.iron) {
    init { setCreativeTab(AegisSystemMod.ASMTabs) }

    fun placementMeta(entity: EntityLivingBase): Int =
        MathHelper.floor_double((((entity.rotationYaw + 225.0f) * 4.0f / 360.0f) + 2.5f).toDouble()) and 3

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, entity: EntityLivingBase?, stack: ItemStack?) {
        if (entity != null) world.setBlockMetadataWithNotify(x, y, z, placementMeta(entity), 2)
    }

    fun func_149743_a(world: World, x: Int, y: Int, z: Int, search: AxisAlignedBB, boxes: MutableList<AxisAlignedBB>, entity: Entity?) {
        geometry.boxesAt(BigBlockPos(x, y, z), world.getBlockMetadata(x, y, z)).filter(search::intersectsWith).forEach(boxes::add)
    }

    override fun getSelectedBoundingBoxFromPool(world: World, x: Int, y: Int, z: Int): AxisAlignedBB =
        geometry.selectionAt(BigBlockPos(x, y, z), world.getBlockMetadata(x, y, z))

    override fun getCollisionBoundingBoxFromPool(world: World, x: Int, y: Int, z: Int): AxisAlignedBB =
        getSelectedBoundingBoxFromPool(world, x, y, z)

    override fun breakBlock(world: World, x: Int, y: Int, z: Int, old: Block, metadata: Int) {
        BigBlockPlacement.removeOwnedProxies(world, BigBlockPos(x, y, z), geometry, metadata)
        super.breakBlock(world, x, y, z, old, metadata)
    }

    override fun hasTileEntity(metadata: Int) = true
    override fun isOpaqueCube() = false
    override fun renderAsNormalBlock() = false
    override fun getRenderType() = -1
}
