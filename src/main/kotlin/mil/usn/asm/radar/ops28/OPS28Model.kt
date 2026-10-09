package mil.usn.asm.radar.ops28

import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11

class OPS28Model : DirectionModelParallelLoad<TileOPS28>(
    ResourceLocation(DOMAIN, "models/OPS_28D.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileOPS28, model: ObjModel, partialTicks: Float) {
        model.renderOnly("obj2")
        GL11.glRotatef(tile.renderAngle(partialTicks), 0f, 1f, 0f)
        model.renderOnly("obj1")
    }
}
