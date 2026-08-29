package mil.usn.asm.radar.ops20

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class OPS20Renderer : TileEntitySpecialRenderer() {
    private val model = OPS20Model()
    
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, f: Float) {
        // BlockOPS20 currently provides the visible textured fallback.
    }
}
