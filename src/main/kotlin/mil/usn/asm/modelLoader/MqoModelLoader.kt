package mil.usn.asm.modelLoader

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.util.ResourceLocation
import net.minecraftforge.client.model.IModelCustom
import net.minecraftforge.client.model.IModelCustomLoader

/** Forge AdvancedModelLoader adapter retained for compatibility with later migrated renderers. */
@SideOnly(Side.CLIENT)
class MqoModelLoader : IModelCustomLoader {
    override fun getType(): String = "Metasequoia model"
    override fun getSuffixes(): Array<String> = arrayOf("mqo")
    override fun loadInstance(resource: ResourceLocation): IModelCustom = CustomModelLoader.load(resource)
}
