package mil.usn.asm.modelLoader

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.IReloadableResourceManager
import net.minecraft.client.resources.IResourceManager
import net.minecraft.client.resources.IResourceManagerReloadListener
import net.minecraft.util.ResourceLocation
import net.minecraftforge.client.model.AdvancedModelLoader
import java.util.LinkedHashMap

/** Client model cache with an explicit resource-reload lifecycle. */
@SideOnly(Side.CLIENT)
object CustomModelLoader : IResourceManagerReloadListener {
    private val cache = LinkedHashMap<ResourceLocation, MetasequoiaObject>()
    private var initialized = false

    fun init() {
        if (initialized) return
        initialized = true
        AdvancedModelLoader.registerModelHandler(MqoModelLoader())
        (Minecraft.getMinecraft().resourceManager as? IReloadableResourceManager)
            ?.registerReloadListener(this)
    }

    @Synchronized
    fun load(resource: ResourceLocation): MetasequoiaObject {
        require(resource.resourcePath.lowercase().endsWith(".mqo")) {
            "Only Metasequoia .mqo models are supported: $resource"
        }
        return cache[resource] ?: MetasequoiaObject.load(resource).also { cache[resource] = it }
    }

    @Synchronized
    override fun onResourceManagerReload(resourceManager: IResourceManager) {
        cache.values.forEach(MetasequoiaObject::dispose)
        cache.clear()
    }

    @Synchronized
    internal fun cachedModelCount(): Int = cache.size
}
