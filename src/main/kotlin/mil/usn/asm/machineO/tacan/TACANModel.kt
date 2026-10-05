package mil.usn.asm.machineO.tacan

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class TACANModel : DirectionModelParallelLoad<TileTACAN>(
    ResourceLocation(DOMAIN, "models/tacan.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileTACAN, model: MetasequoiaObject, partialTicks: Float) = model.renderAll()
}
