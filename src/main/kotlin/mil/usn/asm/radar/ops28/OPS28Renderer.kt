package mil.usn.asm.radar.ops28

import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class OPS28Renderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = OPS28Model()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileOPS28) model.render(tile, x, y, z, partialTicks)
    }
}
