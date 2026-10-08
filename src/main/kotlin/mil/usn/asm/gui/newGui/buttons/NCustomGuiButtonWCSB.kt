package mil.usn.asm.gui.newGui.buttons

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.CommonVars
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiButton

/** Source-shaped colored outline control hosted by the existing Forge button list. */
@SideOnly(Side.CLIENT)
class NCustomGuiButtonWCSB(id: Int, x: Int, y: Int, width: Int, text: String) :
    GuiButton(id, x, y, width, 20, text) {
    var pushed: Boolean = false

    companion object {
        private val ORIGINAL_RGB = intArrayOf(8421504, 13395528, 16744538, 11586560, 14483200)
        internal fun paletteIndex(enabled: Boolean, hovered: Boolean, pushed: Boolean): Int =
            if (!enabled) 0 else (if (hovered) 2 else 1) + if (pushed) 2 else 0
        internal fun paletteColor(enabled: Boolean, hovered: Boolean, pushed: Boolean): Int =
            0xFF000000.toInt() or ORIGINAL_RGB[paletteIndex(enabled, hovered, pushed)]
    }

    override fun drawButton(mc: Minecraft, mouseX: Int, mouseY: Int) {
        if (!visible) return
        val hover = enabled && mouseX in xPosition until xPosition + width &&
            mouseY in yPosition until yPosition + height
        val color = paletteColor(enabled, hover, pushed)
        drawRect(xPosition, yPosition, xPosition + width, yPosition + 1, color)
        drawRect(xPosition, yPosition + height - 1, xPosition + width, yPosition + height, color)
        drawRect(xPosition, yPosition, xPosition + 1, yPosition + height, color)
        drawRect(xPosition + width - 1, yPosition, xPosition + width, yPosition + height, color)
        val font = CommonVars.unicodeFontRenderer
        font.drawString(displayString, xPosition + (width - font.getStringWidth(displayString)) / 2,
            yPosition + (height - 8) / 2, color)
    }
}
