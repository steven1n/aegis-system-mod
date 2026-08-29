package mil.usn.asm.radar.sps49

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class SPS49Renderer : TileEntitySpecialRenderer() {
    private val model = SPS49Model()
    
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, f: Float) {
        // BlockSPS49 currently provides the visible textured fallback.
    }
}
