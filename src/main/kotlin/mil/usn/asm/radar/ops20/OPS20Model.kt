package mil.usn.asm.radar.ops20

import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation

class OPS20Model : DirectionModelParallelLoad<TileOPS20>(
    ResourceLocation(DOMAIN, "models/OPS_20.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileOPS20, model: ObjModel, partialTicks: Float) = model.renderAll()
}
