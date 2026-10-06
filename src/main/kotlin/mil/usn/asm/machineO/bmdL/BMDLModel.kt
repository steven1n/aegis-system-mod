package mil.usn.asm.machineO.bmdL

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class BMDLModel : DirectionModelParallelLoad<TileBMDL>(
    ResourceLocation(DOMAIN, "models/bmd_antenna_left.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileBMDL, model: MetasequoiaObject, partialTicks: Float) = model.renderAll()
}
