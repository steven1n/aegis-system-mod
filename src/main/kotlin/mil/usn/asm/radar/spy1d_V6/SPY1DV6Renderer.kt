package mil.usn.asm.radar.spy1d_V6

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class SPY1DV6Renderer : TileEntitySpecialRenderer() {
    private val model = SPY1DV6Model()
    
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, f: Float) {
        // BlockSPY1DV6 currently provides the visible textured fallback.
    }
}
