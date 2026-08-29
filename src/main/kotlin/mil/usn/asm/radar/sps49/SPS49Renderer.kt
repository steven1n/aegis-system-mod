package mil.usn.asm.radar.sps49

import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class SPS49Renderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = SPS49Model()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileSPS49) model.render(tile, x, y, z, partialTicks)
    }
}
