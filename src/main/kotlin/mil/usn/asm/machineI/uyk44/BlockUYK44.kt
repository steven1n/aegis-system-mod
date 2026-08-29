package mil.usn.asm.machineI.uyk44

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.gui.GuiId
import net.minecraft.block.Block
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.MathHelper
import net.minecraft.world.IBlockAccess
import net.minecraft.world.World

object BlockUYK44 : BlockContainer(Material.iron), ICableConnectableBlock {
    val info = CableConnectableInfo(setOf(SignalKind.Gray, SignalKind.White))

    init {
        setBlockName("UYK-44")
        setCreativeTab(AegisSystemMod.ASMTabs)
        setBlockTextureName("asm:uyk_44")
    }

    override fun getConnectableInfo(pos: mil.usn.asm.vector.Vec3I): CableConnectableInfo {
        return info
    }

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, entitylivingbase: EntityLivingBase?, itemstack: ItemStack?) {
        if (entitylivingbase != null) {
            val l = MathHelper.floor_double((entitylivingbase.rotationYaw * 4.0f / 360.0f).toDouble() + 2.5) and 3
            world.setBlockMetadataWithNotify(x, y, z, l, 2)
            world.scheduleBlockUpdate(x, y, z, this, tickRate(world))
        }
    }

    override fun onBlockActivated(world: World, x: Int, y: Int, z: Int, player: EntityPlayer?, side: Int, hitX: Float, hitY: Float, hitZ: Float): Boolean {
        if (player != null && !player.isSneaking) {
            player.openGui(mil.usn.asm.AegisSystemMod.instance(), GuiId.UYK44.ordinal, world, x, y, z)
            return true
        }
        return false
    }

    override fun createNewTileEntity(world: World, metadata: Int): TileEntity {
        return UYK44Type.None.createTE()
    }

    override fun renderAsNormalBlock(): Boolean = false
    override fun isOpaqueCube(): Boolean = false
    /** Visible textured fallback until the original MQO model loader is restored. */
    override fun getRenderType(): Int = 0
}
