package mil.usn.asm.radar.spy1d_V5

import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation

class SPY1DV5Model : DirectionModelParallelLoad<TileSPY1DV5>(
    ResourceLocation(DOMAIN, "models/SPY_1D_V5.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileSPY1DV5, model: ObjModel, partialTicks: Float) = model.renderAll()
}
