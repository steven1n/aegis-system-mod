package mil.usn.asm.machineO.tacan

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class TACANModel : DirectionModelParallelLoad<TileTACAN>(
    ResourceLocation(DOMAIN, "models/TACAN.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileTACAN, model: ObjModel, partialTicks: Float) = model.renderAll()
}
