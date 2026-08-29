package mil.usn.asm.radar.spy1d_V6

import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

class SPY1DV6Model : DirectionModelParallelLoad<TileSPY1DV6>(
    ResourceLocation(DOMAIN, "models/spy_1d_v_6block.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileSPY1DV6, model: MetasequoiaObject, partialTicks: Float) = model.renderAll()
}
