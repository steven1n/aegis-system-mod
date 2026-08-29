package mil.usn.asm.radar.spy1d_V5

import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

class SPY1DV5Model : DirectionModelParallelLoad<TileSPY1DV5>(
    ResourceLocation(DOMAIN, "models/spy_1d_v_5block.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileSPY1DV5, model: MetasequoiaObject, partialTicks: Float) = model.renderAll()
}
