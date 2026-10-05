package mil.usn.asm.machineO.tacan

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

@SideOnly(Side.CLIENT)
class TACANRenderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = TACANModel()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileTACAN) model.render(tile, x, y, z, partialTicks)
    }
}
