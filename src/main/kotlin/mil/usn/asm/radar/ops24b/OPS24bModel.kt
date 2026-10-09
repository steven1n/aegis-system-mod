package mil.usn.asm.radar.ops24b

import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation

class OPS24bModel : DirectionModelParallelLoad<TileOPS24b>(
    ResourceLocation(DOMAIN, "models/OPS_24B.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileOPS24b, model: ObjModel, partialTicks: Float) = model.renderAll()
}
