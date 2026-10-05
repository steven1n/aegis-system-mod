package mil.usn.asm.modelLoader

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.client.renderer.OpenGlHelper
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11

/** Client-only fixed-light screen pass with exception-safe GL restoration. */
@SideOnly(Side.CLIENT)
internal object FixedLightPass {
    private const val STATE_BITS = GL11.GL_LIGHTING_BIT or GL11.GL_CURRENT_BIT or GL11.GL_TEXTURE_BIT or
        GL11.GL_ENABLE_BIT or GL11.GL_COLOR_BUFFER_BIT or GL11.GL_TRANSFORM_BIT

    fun render(emission: Float, packedLight: Int = 200, renderGroup: () -> Unit) {
        val previousBrightnessX = OpenGlHelper.lastBrightnessX
        val previousBrightnessY = OpenGlHelper.lastBrightnessY
        GL11.glPushAttrib(STATE_BITS)
        try {
            GL11.glMaterial(GL11.GL_FRONT_AND_BACK, GL11.GL_EMISSION, emissionRgba(emission))
            val (lightmapX, lightmapY) = lightmapCoordinates(packedLight)
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightmapX, lightmapY)
            renderGroup()
        } finally {
            OpenGlHelper.setLightmapTextureCoords(
                OpenGlHelper.lightmapTexUnit,
                previousBrightnessX,
                previousBrightnessY,
            )
            GL11.glPopAttrib()
        }
    }

    internal fun lightmapCoordinates(packedLight: Int): Pair<Float, Float> =
        (packedLight and 0xffff).toFloat() to (packedLight ushr 16).toFloat()

    private fun emissionRgba(emission: Float) = BufferUtils.createFloatBuffer(4).apply {
        put(emission).put(emission).put(emission).put(1f)
        flip()
    }
}
