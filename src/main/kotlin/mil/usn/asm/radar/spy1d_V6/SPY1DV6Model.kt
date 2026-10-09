package mil.usn.asm.radar.spy1d_V6

import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation

class SPY1DV6Model : DirectionModelParallelLoad<TileSPY1DV6>(
    ResourceLocation(DOMAIN, "models/SPY_1D_V6.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileSPY1DV6, model: ObjModel, partialTicks: Float) = model.renderAll()
}
