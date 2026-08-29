package mil.usn.asm.radar.ops28

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
import net.minecraft.tileentity.TileEntity

class OPS28Renderer : TileEntitySpecialRenderer() {
    private val model = OPS28Model()
    
    override fun renderTileEntityAt(tile: TileEntity, x: Double, y: Double, z: Double, f: Float) {
        // Render logic to be done later
    }
}
