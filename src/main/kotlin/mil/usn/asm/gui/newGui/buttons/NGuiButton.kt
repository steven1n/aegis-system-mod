package mil.usn.asm.gui.newGui.buttons

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.client.gui.GuiButton
import net.minecraft.client.Minecraft
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11

/** Required original width/text/callback button adapted to Forge's existing GuiButton input. */
@SideOnly(Side.CLIENT)
open class NGuiButton(id: Int, x: Int, y: Int, width: Int, text: String) :
    GuiButton(id, x, y, width, 20, text) {
    protected open val texture: ResourceLocation = ResourceLocation("textures/gui/widgets.png")
    protected open fun state(hover: Boolean): Int = if (!enabled) 0 else if (hover) 2 else 1
    protected open fun textureTop(hover: Boolean): Int = 46 + state(hover) * 20
    protected open fun textColor(hover: Boolean): Int =
        if (!enabled) 10526880 else if (hover) 16777120 else 14737632

    override fun drawButton(mc: Minecraft, mouseX: Int, mouseY: Int) {
        if (!visible) return
        val hover = mouseX >= xPosition && mouseY >= yPosition && mouseX < xPosition + width && mouseY < yPosition + height
        mc.textureManager.bindTexture(texture)
        GL11.glColor4f(1f, 1f, 1f, 1f)
        drawEdgeReact(xPosition, yPosition, width, height, textureTop(hover))
        drawCenteredString(mc.fontRenderer, displayString, xPosition + width / 2, yPosition + (height - 8) / 2,
            textColor(hover))
    }

    /** EdgeReactRenderer's forward two-segment case for these ≤80×20 source buttons. */
    protected fun drawEdgeReact(x: Int, y: Int, w: Int, h: Int, v: Int) {
        val left = (w + 1) / 2
        val right = w / 2
        val top = (h + 1) / 2
        val bottom = h / 2
        drawTexturedModalRect(x, y, 0, v, left, top)
        drawTexturedModalRect(x + left, y, 200 - right, v, right, top)
        drawTexturedModalRect(x, y + top, 0, v + 20 - bottom, left, bottom)
        drawTexturedModalRect(x + left, y + top, 200 - right, v + 20 - bottom, right, bottom)
    }
}
