package mil.usn.asm.radar.ops24b

import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class OPS24bRenderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = OPS24bModel()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileOPS24b) model.render(tile, x, y, z, partialTicks)
    }
}
