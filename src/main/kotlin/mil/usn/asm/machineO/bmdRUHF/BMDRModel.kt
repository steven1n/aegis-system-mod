package mil.usn.asm.machineO.bmdRUHF

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class BMDRModel : DirectionModelParallelLoad<TileBMDR>(
    ResourceLocation(DOMAIN, "models/BMD_R_UHF.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileBMDR, model: ObjModel, partialTicks: Float) = model.renderAll()
}
