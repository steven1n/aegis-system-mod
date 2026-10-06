package mil.usn.asm.gui.newGui.buttons

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.client.Minecraft

/** Entry's original Power On affordance, keeping the standard Forge input boundary. */
@SideOnly(Side.CLIENT)
class NCustomGuiButtonPower(id: Int, x: Int, y: Int, width: Int, text: String) :
    NGuiButton(id, x, y, width, text) {
    init { height = 18 }

    override fun drawButton(mc: Minecraft, mouseX: Int, mouseY: Int) {
        if (!visible) return
        val hover = mouseX >= xPosition && mouseY >= yPosition && mouseX < xPosition + width && mouseY < yPosition + height
        val state = if (!enabled) 0 else if (hover) 2 else 1
        val fill = intArrayOf(0xFF000000.toInt(), 0xFFF3F3F3.toInt(), 0xFFFFFFFF.toInt())[state]
        val edge = intArrayOf(0xFF808080.toInt(), 0xFF6680FF.toInt(), 0xFF80A6E6.toInt())[state]
        drawRect(xPosition, yPosition, xPosition + width, yPosition + height, fill)
        drawRect(xPosition, yPosition, xPosition + width, yPosition + 1, edge)
        drawRect(xPosition, yPosition + height - 1, xPosition + width, yPosition + height, edge)
        drawRect(xPosition, yPosition, xPosition + 1, yPosition + height, edge)
        drawRect(xPosition + width - 1, yPosition, xPosition + width, yPosition + height, edge)
        mc.fontRenderer.drawString(displayString,
            xPosition + width / 2 - mc.fontRenderer.getStringWidth(displayString) / 2,
            yPosition + (height - 8) / 2, 0xFF648CFF.toInt())
    }
}
