package mil.usn.asm.radar.ops20

import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class OPS20Renderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = OPS20Model()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileOPS20) model.render(tile, x, y, z, partialTicks)
    }
}
