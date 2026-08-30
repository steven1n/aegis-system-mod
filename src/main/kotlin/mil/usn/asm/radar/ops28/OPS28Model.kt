package mil.usn.asm.radar.ops28

import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11

class OPS28Model : DirectionModelParallelLoad<TileOPS28>(
    ResourceLocation(DOMAIN, "models/ops_28d.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileOPS28, model: MetasequoiaObject, partialTicks: Float) {
        model.renderOnly("obj2")
        GL11.glRotatef(tile.renderAngle(partialTicks), 0f, 1f, 0f)
        model.renderOnly("obj1")
    }
}
