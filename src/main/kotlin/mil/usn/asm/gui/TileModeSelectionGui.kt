package mil.usn.asm.gui

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.CommonVars
import mil.usn.asm.gui.newGui.buttons.NGuiButton
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyk44.TileUYK44
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.UYK44ModeSetMessage
import mil.usn.asm.network.tileSync.UYKModeSetMessage
import mil.usn.asm.vector.Vec3I
import net.minecraft.client.gui.GuiButton
import net.minecraft.client.gui.inventory.GuiContainer
import net.minecraft.client.Minecraft
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.ResourceLocation
import net.minecraft.world.World
import org.lwjgl.opengl.GL11

/** GUI-local original OnOff palette with the original Unicode font; input stays Forge GuiButton. */
@SideOnly(Side.CLIENT)
internal class UYKModeButton(id: Int, x: Int, y: Int, label: String) : NGuiButton(id, x, y, 60, label) {
    var pushed: Boolean = false
    override val texture = ResourceLocation("asm", "textures/gui/widgets2.png")
    override fun state(hover: Boolean): Int = if (!enabled) 0 else (if (hover) 2 else 1) + if (pushed) 2 else 0
    override fun textureTop(hover: Boolean): Int = state(hover) * 20
    override fun textColor(hover: Boolean): Int =
        if (!enabled) 0xFFA0A0A0.toInt() else if (pushed) 0xFF648CFF.toInt() else 0xFFE0E0E0.toInt()

    override fun drawButton(mc: Minecraft, mouseX: Int, mouseY: Int) {
        if (!visible) return
        val hover = mouseX >= xPosition && mouseY >= yPosition &&
            mouseX < xPosition + width && mouseY < yPosition + height
        mc.textureManager.bindTexture(texture)
        GL11.glColor4f(1f, 1f, 1f, 1f)
        drawEdgeReact(xPosition, yPosition, width, height, textureTop(hover))
        val font = CommonVars.unicodeFontRenderer
        font.drawStringWithShadow(displayString,
            xPosition + (width - font.getStringWidth(displayString)) / 2,
            yPosition + (height - 8) / 2, textColor(hover))
    }
}

/** Original UYK selectors adapted to the existing guarded Forge container and mode packets. */
@SideOnly(Side.CLIENT)
abstract class TileModeSelectionGui<M : Enum<M>>(
    private val world: World,
    private val pos: Vec3I,
    private val player: EntityPlayer,
    private val expectedTileType: Class<out TileEntity>,
    private val modes: List<M>,
    private val label: (M) -> String,
    private val noneMode: M,
) : GuiContainer(TileModeContainer(world, pos, expectedTileType)) {
    private val buttonSpecs = UYKModeSelectionState.buttonSpecs(modes, label)

    init {
        xSize = 400
        ySize = 220
    }

    override fun initGui() {
        super.initGui()
        buttonList.clear()
        buttonSpecs.forEach { spec ->
            buttonList.add(UYKModeButton(spec.mode.ordinal, guiLeft + spec.x,
                guiTop + spec.y, spec.label))
        }
        refreshFromInstalledTile()
    }

    override fun actionPerformed(button: GuiButton) {
        val tile = currentTile() ?: return
        val installed = modeOf(tile) ?: return
        UYKModeSelectionState.dispatchButtonRequest(button, buttonSpecs, installed, noneMode) { requested ->
            sendMode(tile, requested)
        }
    }

    override fun updateScreen() {
        super.updateScreen()
        if (currentTile() == null) {
            mc.thePlayer?.closeScreen()
            return
        }
        refreshFromInstalledTile()
    }

    private fun refreshFromInstalledTile() {
        val installed = currentTile()?.let(::modeOf)
        buttonList.forEach { button ->
            if (button is UYKModeButton) {
                button.enabled = installed != null
                val mode = buttonSpecs.firstOrNull { it.mode.ordinal == button.id }?.mode
                button.pushed = mode != null && UYKModeSelectionState.isSelected(installed, mode)
            }
        }
    }

    protected abstract fun modeOf(tile: TileEntity): M?
    protected abstract fun sendMode(tile: TileEntity, mode: M)

    override fun drawGuiContainerForegroundLayer(mouseX: Int, mouseY: Int) {
        val tile = currentTile()
        if (tile is TileUYK43_SPY1D && tile.mode == UYK43Type.SPY1) {
            val facing = UYKModeSelectionState.facingBitsForLoadedPeers(world, tile.spy1dPorts)
            CommonVars.unicodeFontRenderer.drawString("TileUYK_SPY Connected SPY : $facing",
                170, 30, 0xFFFFFF)
            CommonVars.unicodeFontRenderer.drawString("Loaded peers only", 170, 44, 0xA0A0A0)
        } else if (tile is TileUYK43 && tile.mode in setOf(UYK43Type.CD, UYK43Type.LINK, UYK43Type.ACTS)) {
            CommonVars.unicodeFontRenderer.drawString("Mode page not restored", 170, 30, 0xA0A0A0)
        }
        CommonVars.unicodeFontRenderer.drawString("Mode selection only", 170, 202, 0xA0A0A0)
    }

    override fun drawGuiContainerBackgroundLayer(partialTicks: Float, mouseX: Int, mouseY: Int) {
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xFF000000.toInt())
    }

    override fun doesGuiPauseGame(): Boolean = false

    private fun currentTile(): TileEntity? {
        return UYKModeSelectionState.resolveInstalledTile(
            player.worldObj, world, mc.thePlayer === player, pos, expectedTileType,
        )
    }
}

@SideOnly(Side.CLIENT)
class UYK43ModeSelectionGui(player: EntityPlayer, world: World, tile: TileUYK43) :
    TileModeSelectionGui<UYK43Type>(world, Vec3I(tile.xCoord, tile.yCoord, tile.zCoord), player,
        TileUYK43::class.java, UYK43Type.values().drop(1),
        { if (it == UYK43Type.SPY1) "SPY-1" else it.viewName }, UYK43Type.None) {
    override fun modeOf(tile: TileEntity): UYK43Type? = (tile as? TileUYK43)?.mode
    override fun sendMode(tile: TileEntity, mode: UYK43Type) {
        if (tile is TileUYK43) PacketHandlerASM.sendPacketServer(UYKModeSetMessage(tile, mode))
    }
}

@SideOnly(Side.CLIENT)
class UYK44ModeSelectionGui(player: EntityPlayer, world: World, tile: TileUYK44) :
    TileModeSelectionGui<UYK44Type>(world, Vec3I(tile.xCoord, tile.yCoord, tile.zCoord), player,
        TileUYK44::class.java, UYK44Type.values().drop(1), UYK44Type::viewName, UYK44Type.None) {
    override fun modeOf(tile: TileEntity): UYK44Type? = (tile as? TileUYK44)?.mode
    override fun sendMode(tile: TileEntity, mode: UYK44Type) {
        if (tile is TileUYK44) PacketHandlerASM.sendPacketServer(UYK44ModeSetMessage(tile, mode))
    }
}
