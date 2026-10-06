package mil.usn.asm.radar.ops24b

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.SignalKind
import net.minecraft.block.Block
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

class BlockOPS24b : BlockContainer(Material.rock), ICableConnectableBlock {
    init {
        this.setCreativeTab(AegisSystemMod.ASMTabs)
        this.setBlockName("OPS24b")
        this.setBlockTextureName("asm:ops_24b")
    }

    override fun getConnectableInfo(pos: Vec3I): CableConnectableInfo {
        return CableConnectableInfo(setOf(SignalKind.White))
    }

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, entitylivingbase: EntityLivingBase?, itemstack: ItemStack?) {
        if (entitylivingbase == null) return
        val l = MathHelper.floor_double((entitylivingbase.rotationYaw * 4.0f / 360.0f).toDouble() + 2.5) and 3
        world.setBlockMetadataWithNotify(x, y, z, l, 2)
        
        val tile = world.getTileEntity(x, y, z)
        if (tile is TileOPS24b) {
            when (l) {
                0 -> tile.angle = 0.0f
                1 -> tile.angle = 270.0f
                2 -> tile.angle = 180.0f
                3 -> tile.angle = 90.0f
            }
        }
    }

    override fun hasTileEntity(metadata: Int): Boolean = true
    override fun onBlockActivated(world: World, x: Int, y: Int, z: Int, player: EntityPlayer?, side: Int, hitX: Float, hitY: Float, hitZ: Float): Boolean =
        RadarPowerInteraction.activate(world, x, y, z, player)
    override fun isOpaqueCube(): Boolean = false
    override fun renderAsNormalBlock(): Boolean = false
    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileOPS24b()
    override fun getRenderType(): Int = -1

    companion object {
        val INSTANCE = BlockOPS24b()
    }
}
