package mil.usn.asm.machineI.uyk43

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.gui.GuiId
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.MathHelper
import net.minecraft.world.IBlockAccess
import net.minecraft.world.World

object BlockUYK43 : BlockContainer(Material.iron), ICableConnectableBlock {
    val info: CableConnectableInfo = CableConnectableInfo(setOf(SignalKind.Gray))

    init {
        this.setBlockName("UYK-43")
        this.setCreativeTab(AegisSystemMod.ASMTabs)
        this.setBlockTextureName("asm:uyk_43")
    }

    override fun getConnectableInfo(pos: mil.usn.asm.vector.Vec3I): CableConnectableInfo = info

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, entitylivingbase: EntityLivingBase?, itemstack: ItemStack?) {
        val l = (MathHelper.floor_double((entitylivingbase!!.rotationYaw * 4.0f / 360.0f).toDouble() + 2.5) and 3)
        world.setBlockMetadataWithNotify(x, y, z, l, 2)
    }

    override fun onBlockActivated(world: World, x: Int, y: Int, z: Int, player: EntityPlayer?, side: Int, hitX: Float, hitY: Float, hitZ: Float): Boolean {
        player?.let { it.openGui(AegisSystemMod, GuiId.UYK43.ordinal, world, x, y, z) }
        return true
    }

    override fun setBlockBoundsBasedOnState(world: IBlockAccess, x: Int, y: Int, z: Int) {
        val aabb = getBoundingBoxWithMeta(world.getBlockMetadata(x, y, z))
        this.setBlockBounds(aabb.minX.toFloat(), aabb.minY.toFloat(), aabb.minZ.toFloat(), aabb.maxX.toFloat(), aabb.maxY.toFloat(), aabb.maxZ.toFloat())
    }

    override fun getCollisionBoundingBoxFromPool(world: World, x: Int, y: Int, z: Int): AxisAlignedBB? {
        return getBoundingBoxWithMeta(world.getBlockMetadata(x, y, z), x, y, z)
    }

    override fun getSelectedBoundingBoxFromPool(world: World, x: Int, y: Int, z: Int): AxisAlignedBB {
        return getBoundingBoxWithMeta(world.getBlockMetadata(x, y, z), x, y, z)
    }

    fun getBoundingBoxWithMeta(meta: Int, x: Int, y: Int, z: Int): AxisAlignedBB {
        val ret = getBoundingBoxWithMeta(meta)
        ret.offset(x.toDouble(), y.toDouble(), z.toDouble())
        return ret
    }

    fun getBoundingBoxWithMeta(meta: Int): AxisAlignedBB {
        return when (meta) {
            0 -> AxisAlignedBB.getBoundingBox(0.25, 0.0, 0.3, 0.75, 1.8, 0.9)
            1 -> AxisAlignedBB.getBoundingBox(0.1, 0.0, 0.25, 0.7, 1.8, 0.75)
            2 -> AxisAlignedBB.getBoundingBox(0.25, 0.0, 0.1, 0.75, 1.8, 0.7)
            3 -> AxisAlignedBB.getBoundingBox(0.3, 0.0, 0.25, 0.9, 1.8, 0.75)
            else -> AxisAlignedBB.getBoundingBox(0.2, 0.0, 0.2, 0.8, 1.8, 0.8)
        }
    }

    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileUYK43()
    
    override fun renderAsNormalBlock(): Boolean = false
    override fun isOpaqueCube(): Boolean = false
    /** Visible textured fallback until the original MQO model loader is restored. */
    override fun getRenderType(): Int = 0
}
