package mil.usn.asm.machineI.cicClearBoard

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.ItemBlockCable
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.MathHelper
import net.minecraft.world.World
import java.util.Random

object BlockClearBoard : BlockContainer(Material.iron), ICableConnectableBlock {
    private val random = Random()

    init {
        setBlockName("ClearBoard")
        setCreativeTab(AegisSystemMod.ASMTabs)
        setBlockTextureName("asm:cic_clearboard")
    }

    override fun getConnectableInfo(pos: Vec3I): CableConnectableInfo = CableConnectableInfo(setOf(SignalKind.Gray))

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, placer: EntityLivingBase?, stack: ItemStack?) {
        val facing = MathHelper.floor_double((placer!!.rotationYaw * 4.0f / 360.0f).toDouble() + 2.5) and 3
        val metadata = facing + (random.nextInt(3) shl 2)
        world.setBlockMetadataWithNotify(x, y, z, metadata, 2)
        world.scheduleBlockUpdate(x, y, z, this, tickRate(world))
    }

    override fun onBlockActivated(
        world: World, x: Int, y: Int, z: Int, player: EntityPlayer?,
        side: Int, hitX: Float, hitY: Float, hitZ: Float,
    ): Boolean = canLaunch(player!!.heldItem)

    private fun canLaunch(stack: ItemStack?): Boolean = stack == null || stack.item !is ItemBlockCable

    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileClearBoard()

    override fun isOpaqueCube(): Boolean = false
    override fun renderAsNormalBlock(): Boolean = false
    override fun getRenderType(): Int = -1
}
