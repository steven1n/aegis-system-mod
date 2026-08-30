package mil.usn.asm.radar.spy1d_V5

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.block.hitbox.BigBlockContainer
import mil.usn.asm.block.hitbox.BigBlockGeometry
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.ICableConnectableBlock
import mil.usn.asm.cable.SignalKind
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.tileentity.TileEntity
import mil.usn.asm.vector.Vec3I
import net.minecraft.world.World
import mil.usn.asm.radar.RadarPowerInteraction

class BlockSPY1DV5 : BigBlockContainer(BigBlockGeometry.V5), ICableConnectableBlock {
    init {
        this.setCreativeTab(AegisSystemMod.ASMTabs)
        this.setBlockName("SPY1DV5")
        this.setBlockTextureName("asm:spy")
    }

    override fun getConnectableInfo(pos: Vec3I): CableConnectableInfo = CableConnectableInfo(setOf(SignalKind.White))

    override fun onBlockActivated(world: World, x: Int, y: Int, z: Int, player: EntityPlayer?, side: Int, hitX: Float, hitY: Float, hitZ: Float): Boolean =
        RadarPowerInteraction.activate(world, x, y, z, player)
    override fun createNewTileEntity(world: World, metadata: Int): TileEntity = TileSPY1DV5()

    companion object { val INSTANCE = BlockSPY1DV5() }
}
