package mil.usn.asm.machineI.uyq21

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.ItemBlockCable
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.gui.GuiId
import mil.usn.asm.vector.Vec3I
import net.minecraft.block.Block
import net.minecraft.block.BlockContainer
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.ChatComponentText
import net.minecraft.util.MathHelper
import net.minecraft.world.World

object BlockUYQ21 : BlockContainer(Material.iron), ICableConnectableBlock {
    init {
        setBlockName("fire")
        setBlockTextureName("asm:cic_fire_control")
        setCreativeTab(AegisSystemMod.ASMTabs)
    }

    override fun getConnectableInfo(pos: Vec3I) = CableConnectableInfo(setOf(SignalKind.Gray))

    override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, placer: EntityLivingBase?, stack: ItemStack?) {
        val facing = MathHelper.floor_double((placer!!.rotationYaw * 4.0f / 360.0f).toDouble() + 2.5) and 3
        world.setBlockMetadataWithNotify(x, y, z, facing, 2)
        world.scheduleBlockUpdate(x, y, z, this, tickRate(world))
        TickEventManager.setUpdate()
    }

    override fun onBlockActivated(world: World, x: Int, y: Int, z: Int, player: EntityPlayer,
                                  side: Int, hitX: Float, hitY: Float, hitZ: Float): Boolean {
        if (player.heldItem?.item is ItemBlockCable) return false
        val tile = world.getTileEntity(x, y, z) as? TileUYQ21 ?: return true
        if (tile.tileCD == null) {
            if (world.isRemote) player.addChatMessage(ChatComponentText("Please Connect UYK43 C&D and ADS or WCS by Cable!!"))
            return true
        }
        if (world.isRemote) return true
        val seat = tile.ensureInstalledSeat() ?: return true
        when (seat.riddenByEntity) {
            null -> player.mountEntity(seat)
            player -> {
                tile.setModeWithConnecting()
                if (tile.mode == UYQ21Mode.Missile && tile.adsPort.hasConnection && !tile.wcsPort.hasConnection) {
                    player.openGui(AegisSystemMod, GuiId.UYQ21EntryGui.id, world, x, y, z)
                } else {
                    player.addChatMessage(ChatComponentText("This UYQ21 route is not restored; connect ADS only for Power control."))
                }
            }
        }
        return true
    }

    override fun breakBlock(world: World, x: Int, y: Int, z: Int, oldBlock: Block?, metadata: Int) {
        (world.getTileEntity(x, y, z) as? TileUYQ21)?.retireSeat()
        super.breakBlock(world, x, y, z, oldBlock, metadata)
        TickEventManager.setUpdateAuto(world.isRemote)
    }

    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileUYQ21()
    override fun isOpaqueCube(): Boolean = false
    override fun renderAsNormalBlock(): Boolean = false
    override fun getRenderType(): Int = -1
}
