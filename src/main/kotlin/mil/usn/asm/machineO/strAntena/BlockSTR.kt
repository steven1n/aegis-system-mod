package mil.usn.asm.machineO.strAntena

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.MathHelper
import net.minecraft.world.World

object BlockSTR : BlockContainer(Material.rock), ICableConnectableBlock {
    init {
        setCreativeTab(AegisSystemMod.ASMTabs)
        setBlockName("STR-antenna")
        setBlockTextureName("asm:str_antenna")
    }

    override fun getConnectableInfo(pos: Vec3I) = CableConnectableInfo(setOf(SignalKind.White))

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, placer: EntityLivingBase?, stack: ItemStack?) {
        val facing = MathHelper.floor_double((placer!!.rotationYaw * 4.0f / 360.0f).toDouble() + 2.5) and 3
        world.setBlockMetadataWithNotify(x, y, z, facing, 2)
        world.scheduleBlockUpdate(x, y, z, this, tickRate(world))
        TickEventManager.setUpdate()
    }

    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileSTR()
    override fun isOpaqueCube(): Boolean = false
    override fun renderAsNormalBlock(): Boolean = false
    override fun getRenderType(): Int = -1
}
