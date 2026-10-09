package mil.usn.asm.machineO.norq1

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.ObjModel
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class NORQ1Model : DirectionModelParallelLoad<TileNORQ1>(
    ResourceLocation(DOMAIN, "models/NORQ_1.obj"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileNORQ1, model: ObjModel, partialTicks: Float) = model.renderAll()
}
