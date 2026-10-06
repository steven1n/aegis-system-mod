package mil.usn.asm.machineO.bmdRUHF

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.toolStruct.capability.IParallelModelLoad
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

@SideOnly(Side.CLIENT)
class BMDRRenderer : TileEntitySpecialRenderer(), IParallelModelLoad {
    private val model = BMDRModel()
    override fun loadModel() = model.loadModel()
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileBMDR) model.render(tile, x, y, z, partialTicks)
    }
}
