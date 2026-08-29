package mil.usn.asm.radar.ops24b

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class OPS24bRenderer : TileEntitySpecialRenderer() {
    private val model = OPS24bModel()
    
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, f: Float) {
        // BlockOPS24b currently provides the visible textured fallback.
    }
}
