package mil.usn.asm.weapon.ciwsBlock1B

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

@SideOnly(Side.CLIENT)
class CIWSBlock1BRenderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = CIWSBlock1BModel()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity?, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileCIWSBlock1B) model.render(tile, x, y, z)
    }
}
