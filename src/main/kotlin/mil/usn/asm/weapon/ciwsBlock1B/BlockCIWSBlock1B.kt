package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.ChatComponentText
import net.minecraft.util.MathHelper
import net.minecraft.util.StatCollector
import net.minecraft.world.World

/** Original White platform; the held/inventory/dropped item keeps its flat icon. */
object BlockCIWSBlock1B : BlockContainer(Material.rock), ICableConnectableBlock {
    init {
        setCreativeTab(AegisSystemMod.ASMTabs)
        setBlockName("CIWSBlock1B")
        setBlockTextureName("asm:ciws_block1b")
    }

    override fun getConnectableInfo(pos: Vec3I) = CableConnectableInfo(setOf(SignalKind.White))

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, placer: EntityLivingBase?, stack: ItemStack?) {
        val facing = MathHelper.floor_double((placer!!.rotationYaw * 4.0f / 360.0f).toDouble() + 2.5) and 3
        world.setBlockMetadataWithNotify(x, y, z, facing, 2)
        world.scheduleBlockUpdate(x, y, z, this, tickRate(world))
        TickEventManager.setUpdate()
    }

    override fun onBlockActivated(world: World, x: Int, y: Int, z: Int, player: EntityPlayer,
                                  side: Int, hitX: Float, hitY: Float, hitZ: Float): Boolean {
        val tile = world.getTileEntity(x, y, z) as? TileCIWSBlock1B ?: return false
        var accepted = false
        if (!world.isRemote) {
            accepted = player.heldItem?.let(tile::addBullet) ?: false
            player.addChatMessage(ChatComponentText("${StatCollector.translateToLocal("CIWS remaining bullet")} : ${tile.bulletStack}"))
        }
        return accepted
    }

    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileCIWSBlock1B()
    override fun isOpaqueCube(): Boolean = false
    override fun renderAsNormalBlock(): Boolean = false
    override fun getRenderType(): Int = -1
}
