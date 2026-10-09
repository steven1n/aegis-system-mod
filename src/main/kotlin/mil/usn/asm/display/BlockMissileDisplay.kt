package mil.usn.asm.display

import mil.usn.asm.AegisSystemMod
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.MathHelper
import net.minecraft.world.World

/** A creative visual exhibit with vanilla unit collision, drop, and flat iron-block icon. */
class BlockMissileDisplay(val displayKind: MissileDisplayKind) : BlockContainer(Material.iron) {
    init {
        setBlockName(displayKind.registryName)
        setCreativeTab(AegisSystemMod.ASMTabs)
        setBlockTextureName("iron_block")
    }

    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileMissileDisplay()

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, placer: EntityLivingBase?, stack: ItemStack?) {
        if (world.isRemote) return
        val yaw = placer?.rotationYaw ?: 0f
        val facing = MathHelper.floor_double((yaw * 4.0f / 360.0f).toDouble() + 2.5) and 3
        world.setBlockMetadataWithNotify(x, y, z, facing, 2)
    }

    override fun isOpaqueCube(): Boolean = false
    override fun renderAsNormalBlock(): Boolean = false
    override fun getRenderType(): Int = -1
}
