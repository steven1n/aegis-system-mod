package mil.usn.asm.machineI.uyk43

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

@SideOnly(Side.CLIENT)
class UYK43Renderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = UYK43Model()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity?, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileUYK43) model.render(tile, x, y, z, partialTicks)
    }
}
