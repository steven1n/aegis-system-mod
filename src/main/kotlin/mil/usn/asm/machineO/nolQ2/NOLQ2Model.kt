package mil.usn.asm.machineO.nolQ2

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class NOLQ2Model : DirectionModelParallelLoad<TileNOLQ2>(
    ResourceLocation(DOMAIN, "models/nolq_2_ecm.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileNOLQ2, model: MetasequoiaObject, partialTicks: Float) = model.renderAll()
}
