package mil.usn.asm.radar.sps49

import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11

class SPS49Model : DirectionModelParallelLoad<TileSPS49>(
    ResourceLocation(DOMAIN, "models/an_sps_49.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileSPS49, model: MetasequoiaObject, partialTicks: Float) {
        GL11.glScalef(0.42f, 0.42f, 0.42f)
        model.renderOnly("obj1")
        GL11.glRotatef(tile.renderAngle(partialTicks), 0f, 1f, 0f)
        model.renderOnly("obj2", "obj3")
    }
}
