package mil.usn.asm.radar.spy1d_V5

import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class SPY1DV5Renderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = SPY1DV5Model()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileSPY1DV5) model.render(tile, x, y, z, partialTicks)
    }
}
