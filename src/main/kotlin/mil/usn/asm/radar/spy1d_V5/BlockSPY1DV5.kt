package mil.usn.asm.radar.spy1d_V5

import mil.usn.asm.ModAegisSystem
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.Block
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.MathHelper
import net.minecraft.world.World

object BlockSPY1DV5 : BlockContainer(Material.iron), ICableConnectableBlock {
    init {
        this.setCreativeTab(ModAegisSystem.ASMTabs)
        this.setBlockName("SPY1DV5")
        this.setBlockTextureName("aegissystemmod:spy1d_v5")
    }

    override fun getConnectableInfo(pos: Vec3I): CableConnectableInfo = CableConnectableInfo(setOf(SignalKind.White))

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, entityLiving: EntityLivingBase, itemStack: ItemStack?) {
        val l = MathHelper.floor_double((entityLiving.rotationYaw * 4.0f / 360.0f).toDouble() + 2.5) and 3
        world.setBlockMetadataWithNotify(x, y, z, l, 2)
    }

    override fun breakBlock(world: World, x: Int, y: Int, z: Int, block: Block, meta: Int) {
        super.breakBlock(world, x, y, z, block, meta)
        TickEventManager.setUpdateAuto(world.isRemote)
    }

    override fun createNewTileEntity(world: World, meta: Int): TileEntity = TileSPY1DV5()
    
    override fun getRenderType(): Int = -1
    override fun isOpaqueCube(): Boolean = false
    override fun renderAsNormalBlock(): Boolean = false
}
