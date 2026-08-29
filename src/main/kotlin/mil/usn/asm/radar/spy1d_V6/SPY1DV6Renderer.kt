package mil.usn.asm.radar.spy1d_V6

import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class SPY1DV6Renderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = SPY1DV6Model()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileSPY1DV6) model.render(tile, x, y, z, partialTicks)
    }
}
