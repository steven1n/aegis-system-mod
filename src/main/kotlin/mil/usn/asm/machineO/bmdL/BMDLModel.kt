package mil.usn.asm.machineO.bmdL

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class BMDLModel : DirectionModelParallelLoad<TileBMDL>(
    ResourceLocation(DOMAIN, "models/BMD_L.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileBMDL, model: ObjModel, partialTicks: Float) = model.renderAll()
}
