package mil.usn.asm.gui

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyk44.TileUYK44
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.UYK44ModeSetMessage
import mil.usn.asm.network.tileSync.UYKModeSetMessage
import mil.usn.asm.network.tileSync.PowerMessage
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import mil.usn.asm.vector.Vec3I
import net.minecraft.client.gui.GuiButton
import net.minecraft.client.gui.inventory.GuiContainer
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World

/** Minimal, dependency-free mode UI used until the original custom GUI DSL is migrated. */
@SideOnly(Side.CLIENT)
abstract class TileModeSelectionGui<M : Enum<M>>(
    private val world: World,
    private val pos: Vec3I,
    @Suppress("UNUSED_PARAMETER") player: EntityPlayer,
    expectedTileType: Class<out TileEntity>,
    private val title: String,
    private val modes: List<M>,
    private val label: (M) -> String,
) : GuiContainer(TileModeContainer(world, pos, expectedTileType)) {
    private var powerButton: GuiButton? = null

    init {
        xSize = 248
        ySize = 210
    }

    override fun initGui() {
        super.initGui()
        buttonList.clear()
        modes.forEachIndexed { index, mode ->
            val column = index / 6
            val row = index % 6
            buttonList.add(
                GuiButton(
                    mode.ordinal,
                    guiLeft + 12 + column * 114,
                    guiTop + 30 + row * 22,
                    108,
                    20,
                    label(mode),
                ),
            )
        }
        val power = currentTile() as? IPowerControlledByUser
        powerButton = if (power != null) {
            GuiButton(POWER_BUTTON_ID, guiLeft + 12, guiTop + 174, 222, 20, powerLabel(power)).also(buttonList::add)
        } else {
            null
        }
    }

    override fun actionPerformed(button: GuiButton) {
        if (button.id == POWER_BUTTON_ID) {
            val tile = currentTile() ?: return
            val power = tile as? IPowerControlledByUser ?: return
            if (power.canChangePower()) PacketHandlerASM.sendPacketServer(PowerMessage(tile, !power.power))
            return
        }
        val mode = modes.firstOrNull { it.ordinal == button.id } ?: return
        val tile = currentTile() ?: return
        sendMode(tile, mode)
    }

    override fun updateScreen() {
        super.updateScreen()
        val power = currentTile() as? IPowerControlledByUser
        powerButton?.let { button ->
            button.enabled = power?.canChangePower() == true
            if (power != null) button.displayString = powerLabel(power)
        }
    }

    protected abstract fun sendMode(tile: TileEntity, mode: M)

    override fun drawGuiContainerForegroundLayer(mouseX: Int, mouseY: Int) {
        fontRendererObj.drawString(title, 12, 10, 0xFFFFFF)
    }

    override fun drawGuiContainerBackgroundLayer(partialTicks: Float, mouseX: Int, mouseY: Int) {
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xE0101820.toInt())
        drawRect(guiLeft + 5, guiTop + 5, guiLeft + xSize - 5, guiTop + ySize - 5, 0x703A566E)
    }

    override fun doesGuiPauseGame(): Boolean = false

    private fun currentTile(): TileEntity? = world.getTileEntity(pos.x, pos.y, pos.z)

    private fun powerLabel(power: IPowerControlledByUser): String =
        "${power.powerName}: ${if (power.power) "ON" else "OFF"}"

    private companion object {
        const val POWER_BUTTON_ID = 10_000
    }
}

@SideOnly(Side.CLIENT)
class UYK43ModeSelectionGui(player: EntityPlayer, world: World, tile: TileUYK43) :
    TileModeSelectionGui<UYK43Type>(
        world,
        Vec3I(tile.xCoord, tile.yCoord, tile.zCoord),
        player,
        TileUYK43::class.java,
        "UYK-43 mode",
        UYK43Type.values().filterNot { it == UYK43Type.None },
        UYK43Type::viewName,
    ) {
    override fun sendMode(tile: TileEntity, mode: UYK43Type) {
        if (tile is TileUYK43) PacketHandlerASM.sendPacketServer(UYKModeSetMessage(tile, mode))
    }
}

@SideOnly(Side.CLIENT)
class UYK44ModeSelectionGui(player: EntityPlayer, world: World, tile: TileUYK44) :
    TileModeSelectionGui<UYK44Type>(
        world,
        Vec3I(tile.xCoord, tile.yCoord, tile.zCoord),
        player,
        TileUYK44::class.java,
        "UYK-44 mode",
        UYK44Type.values().filterNot { it == UYK44Type.None },
        UYK44Type::viewName,
    ) {
    override fun sendMode(tile: TileEntity, mode: UYK44Type) {
        if (tile is TileUYK44) PacketHandlerASM.sendPacketServer(UYK44ModeSetMessage(tile, mode))
    }
}
