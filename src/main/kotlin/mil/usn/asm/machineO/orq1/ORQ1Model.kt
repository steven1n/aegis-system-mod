package mil.usn.asm.machineO.orq1

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class ORQ1Model : DirectionModelParallelLoad<TileORQ1>(
    ResourceLocation(DOMAIN, "models/orq_1.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileORQ1, model: MetasequoiaObject, partialTicks: Float) = model.renderAll()
}
