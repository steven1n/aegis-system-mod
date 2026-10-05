package mil.usn.asm.machineO.norq1

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class NORQ1Model : DirectionModelParallelLoad<TileNORQ1>(
    ResourceLocation(DOMAIN, "models/norq_1.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileNORQ1, model: MetasequoiaObject, partialTicks: Float) = model.renderAll()
}
