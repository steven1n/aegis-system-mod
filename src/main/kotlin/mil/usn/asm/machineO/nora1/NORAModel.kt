package mil.usn.asm.machineO.nora1

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.util.ResourceLocation

@SideOnly(Side.CLIENT)
class NORAModel : DirectionModelParallelLoad<TileNORA>(
    ResourceLocation(DOMAIN, "models/nora_1.mqo"),
    ResourceLocation(DOMAIN, "textures/models/wgb.png"),
) {
    override fun renderModel(tile: TileNORA, model: MetasequoiaObject, partialTicks: Float) = model.renderAll()
}
