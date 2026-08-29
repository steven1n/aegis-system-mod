package mil.usn.asm.radar.spy1d_V6

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.SignalKind
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.MathHelper
import net.minecraft.world.IBlockAccess
import mil.usn.asm.vector.Vec3I
import net.minecraft.world.World
import mil.usn.asm.radar.RadarPowerInteraction

class BlockSPY1DV6 : BlockContainer(Material.iron), ICableConnectableBlock {
    init {
        this.setCreativeTab(AegisSystemMod.ASMTabs)
        this.setBlockName("SPY1DV6")
        this.setBlockTextureName("asm:spy")
    }

    override fun getConnectableInfo(pos: Vec3I): CableConnectableInfo = CableConnectableInfo(setOf(SignalKind.White))

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, entitylivingbase: EntityLivingBase?, itemstack: ItemStack?) {
        if (entitylivingbase == null) return
        val l = MathHelper.floor_double((entitylivingbase.rotationYaw * 4.0f / 360.0f).toDouble() + 2.5) and 3
        world.setBlockMetadataWithNotify(x, y, z, l, 2)
    }

    override fun hasTileEntity(metadata: Int): Boolean = true
    override fun onBlockActivated(world: World, x: Int, y: Int, z: Int, player: EntityPlayer?, side: Int, hitX: Float, hitY: Float, hitZ: Float): Boolean =
        RadarPowerInteraction.activate(world, x, y, z, player)
    override fun isOpaqueCube(): Boolean = false
    override fun renderAsNormalBlock(): Boolean = false
    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileSPY1DV6()
    override fun getRenderType(): Int = -1

    companion object { val INSTANCE = BlockSPY1DV6() }
}
