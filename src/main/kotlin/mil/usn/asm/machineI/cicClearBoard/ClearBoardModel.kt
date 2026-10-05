package mil.usn.asm.machineI.cicClearBoard

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.AegisSystemMod.DOMAIN
import mil.usn.asm.modelLoader.CustomModelLoader
import mil.usn.asm.modelLoader.DirectionGl
import mil.usn.asm.modelLoader.FixedLightPass
import mil.usn.asm.modelLoader.authoritativeBlockMetadata
import mil.usn.asm.modelLoader.renderDirection
import net.minecraft.client.Minecraft
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11

@SideOnly(Side.CLIENT)
class ClearBoardModel {
    fun loadModels() {
        MODEL_RESOURCES.forEach(CustomModelLoader::load)
    }

    fun render(tile: TileClearBoard, x: Double, y: Double, z: Double) {
        val metadata = authoritativeBlockMetadata(tile)
        val model = CustomModelLoader.load(MODEL_RESOURCES[metadata shr 2])
        renderDirection(CLEAR_BOARD_GL, metadata, x, y, z, TEXTURE) {
            model.renderOnly("obj1")
            FixedLightPass.render(0f, 160) { model.renderOnly("obj3") }
            FixedLightPass.render(0.8f) { model.renderOnly("obj2") }
        }
    }

    companion object {
        internal val MODEL_RESOURCES = (1..3).map { variant ->
            ResourceLocation(DOMAIN, "models/cic_clearboard_0$variant.mqo")
        }
        internal val TEXTURE = ResourceLocation(DOMAIN, "textures/models/uyq_21_on.png")

        private val CLEAR_BOARD_GL = object : DirectionGl {
            override fun pushAttrib(mask: Int) = GL11.glPushAttrib(mask)
            override fun popAttrib() = GL11.glPopAttrib()
            override fun matrixMode(mode: Int) = GL11.glMatrixMode(mode)
            override fun pushMatrix() = GL11.glPushMatrix()
            override fun popMatrix() = GL11.glPopMatrix()
            override fun translated(x: Double, y: Double, z: Double) = GL11.glTranslated(x, y, z)
            override fun rotate(angle: Float, x: Float, y: Float, z: Float) = GL11.glRotatef(angle, x, y, z)
            override fun color(red: Float, green: Float, blue: Float, alpha: Float) = GL11.glColor4f(red, green, blue, alpha)
            override fun enable(capability: Int) = GL11.glEnable(capability)
            override fun bindTexture(texture: ResourceLocation) = Minecraft.getMinecraft().textureManager.bindTexture(texture)
        }
    }
}
