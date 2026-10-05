package mil.usn.asm.machineO.nolQ2

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

@SideOnly(Side.CLIENT)
class NOLQ2Renderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = NOLQ2Model()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileNOLQ2) model.render(tile, x, y, z, partialTicks)
    }
}
