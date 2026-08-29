package mil.usn.asm.machineI.uyk44

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

@SideOnly(Side.CLIENT)
class UYK44Renderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = UYK44Model()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity?, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileUYK44) model.render(tile, x, y, z, partialTicks)
    }
}
