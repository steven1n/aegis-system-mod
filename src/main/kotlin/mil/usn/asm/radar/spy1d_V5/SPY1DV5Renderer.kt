package mil.usn.asm.radar.spy1d_V5

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class SPY1DV5Renderer : TileEntitySpecialRenderer() {
    private val model = SPY1DV5Model()
    
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, f: Float) {
        // BlockSPY1DV5 currently provides the visible textured fallback.
    }
}
