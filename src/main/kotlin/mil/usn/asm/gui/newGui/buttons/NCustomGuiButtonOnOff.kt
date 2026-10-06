package mil.usn.asm.gui.newGui.buttons

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.client.Minecraft
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11
import kotlin.math.ceil
import kotlin.math.floor

/** Original on/off label semantics; authoritative state refresh is owned by the page tick. */
@SideOnly(Side.CLIENT)
class NCustomGuiButtonOnOff(id: Int, x: Int, y: Int, width: Int, text: String) :
    NGuiButton(id, x, y, width, text) {
    var pushed: Boolean = false
    var clip: IntArray? = null
    override val texture = ResourceLocation("asm", "textures/gui/widgets2.png")
    override fun state(hover: Boolean): Int = if (!enabled) 0 else (if (hover) 2 else 1) + if (pushed) 2 else 0
    override fun textureTop(hover: Boolean): Int = state(hover) * 20
    override fun textColor(hover: Boolean): Int =
        if (!enabled) 10526880 else if (pushed) 0xFF5A5AFF.toInt() else 14737632

    override fun drawButton(mc: Minecraft, mouseX: Int, mouseY: Int) {
        val bounds = clip ?: return super.drawButton(mc, mouseX, mouseY)
        val screen = mc.currentScreen ?: return
        val scaleX = mc.displayWidth.toDouble() / screen.width
        val scaleY = mc.displayHeight.toDouble() / screen.height
        val left = floor(bounds[0] * scaleX).toInt()
        val bottom = floor((screen.height - bounds[3]) * scaleY).toInt()
        val width = ceil((bounds[2] - bounds[0]) * scaleX).toInt()
        val height = ceil((bounds[3] - bounds[1]) * scaleY).toInt()
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT)
        GL11.glEnable(GL11.GL_SCISSOR_TEST)
        GL11.glScissor(left, bottom, width, height)
        try { super.drawButton(mc, mouseX, mouseY) } finally { GL11.glPopAttrib() }
    }
}
