package mil.usn.asm.machineI.uyk43

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

@SideOnly(Side.CLIENT)
class UYK43Renderer : TileEntitySpecialRenderer() {
    // The block uses render type 0 as a visible fallback until MQO loading returns.
    private val model = UYK43Model()

    override fun renderTileEntityAt(tile: TileEntity?, x: Double, y: Double, z: Double, partialTicks: Float) {
        if (tile is TileUYK43) {
            model.render(tile, x, y, z)
        }
    }
}
