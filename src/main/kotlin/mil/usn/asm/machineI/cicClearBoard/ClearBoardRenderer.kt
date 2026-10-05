package mil.usn.asm.machineI.cicClearBoard

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

@SideOnly(Side.CLIENT)
class ClearBoardRenderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = ClearBoardModel()

    override fun loadModel() = model.loadModels()

    override fun renderTileEntityAt(tile: TileEntity?, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileClearBoard) model.render(tile, x, y, z)
    }
}
