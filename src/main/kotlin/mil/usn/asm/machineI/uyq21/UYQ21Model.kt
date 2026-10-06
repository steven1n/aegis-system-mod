package mil.usn.asm.machineI.uyq21

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.DirectionModelParallelLoad
import mil.usn.asm.modelLoader.MetasequoiaObject
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.OpenGlHelper
import net.minecraft.util.ResourceLocation
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11

@SideOnly(Side.CLIENT)
class UYQ21Model : DirectionModelParallelLoad<TileUYQ21>(
    ResourceLocation(DOMAIN, "models/uyq_21.mqo"),
    ResourceLocation(DOMAIN, "textures/models/uyq_21_off.png"),
) {
    override fun renderModel(tile: TileUYQ21, model: MetasequoiaObject, partialTicks: Float) {
        if (tile.power) Minecraft.getMinecraft().textureManager.bindTexture(
            ResourceLocation(DOMAIN, "textures/models/uyq_21_on.png"),
        )
        // Original asks for obj1 too, but both original and current MQO lack that group.
        model.renderPart("obj2")
        val brightnessX = OpenGlHelper.lastBrightnessX
        val brightnessY = OpenGlHelper.lastBrightnessY
        GL11.glPushAttrib(GL11.GL_LIGHTING_BIT or GL11.GL_CURRENT_BIT or GL11.GL_TEXTURE_BIT or
            GL11.GL_ENABLE_BIT or GL11.GL_COLOR_BUFFER_BIT or GL11.GL_TRANSFORM_BIT)
        try {
            val emission = BufferUtils.createFloatBuffer(4)
            emission.put(0f).put(0.6f).put(0.9f).put(1f).flip()
            GL11.glMaterial(GL11.GL_FRONT_AND_BACK, GL11.GL_EMISSION, emission)
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 200f, 0f)
            model.renderPart("obj3")
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, brightnessX, brightnessY)
            GL11.glPopAttrib()
        }
    }
}
