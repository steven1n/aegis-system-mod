package mil.usn.asm.gui

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.gui.newGui.ScrollGuiElement
import mil.usn.asm.gui.newGui.buttons.NCustomGuiButtonOnOff
import mil.usn.asm.gui.newGui.buttons.NCustomGuiButtonPower
import mil.usn.asm.gui.newGui.buttons.NGuiButton
import mil.usn.asm.block.seat.EntitySeat
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.PowerMessage
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import net.minecraft.client.gui.GuiButton
import net.minecraft.client.gui.inventory.GuiContainer
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.tileentity.TileEntity
import net.minecraft.world.World
import org.lwjgl.input.Mouse
import kotlin.math.floor

@SideOnly(Side.CLIENT)
internal fun qualifiedUSCPower(world: World, usc: TileUSC42): Boolean? {
    if (usc.isInvalid || usc.worldObj !== world ||
        !world.blockExists(usc.xCoord, usc.yCoord, usc.zCoord) ||
        world.getTileEntity(usc.xCoord, usc.yCoord, usc.zCoord) !== usc) return null
    return usc42ObservationView(usc) { world.totalWorldTime }?.power
}

@SideOnly(Side.CLIENT)
internal fun qualifiedCIWSPower(world: World, ciws: TileCIWSBlock1B): Boolean? =
    ciws.takeIf { mil.usn.asm.weapon.ciwsBlock1B.CIWSClientState.installed(it, world) }
        ?.clientState?.observed(ciws, world)

/** The Power page uses this exact guarded callback before constructing a C2S 69. */
@SideOnly(Side.CLIENT)
internal fun dispatchQualifiedPowerToggle(world: World, target: TileEntity, send: (Boolean) -> Unit): Boolean {
    val state = target as? IPowerControlledByUser ?: return false
    val uscPower = if (target is TileUSC42) qualifiedUSCPower(world, target) ?: return false else null
    val ciwsPower = if (target is TileCIWSBlock1B) qualifiedCIWSPower(world, target) ?: return false else null
    if (!runCatching(state::canChangePower).getOrDefault(false)) return false
    send(when (target) { is TileUSC42 -> !uscPower!!; is TileCIWSBlock1B -> !ciwsPower!!; else -> !state.power })
    return true
}

/** Original UYQ21 Power page values, hosted as a view of the single seated Forge window. */
@SideOnly(Side.CLIENT)
open class UYQ21PowerGui(
    private val player: EntityPlayer,
    private val world: World,
    private val tile: TileUYQ21,
    initialPowerView: Boolean = true,
) : GuiContainer(UYQ21PowerContainer.client(player, tile)) {
    private var powerView = initialPowerView
    private val scroll = ScrollGuiElement()
    private var powers: List<TileEntity> = emptyList()
    private var capturedClientTargets: List<TileEntity>? = null
    private var rows: List<List<Int>> = emptyList()
    private var graphUnavailable = false
    private var requestCursor = 0
    private var updateTicks = 0
    private var sawBoundRide = false

    init {
        xSize = 400
        ySize = 216
    }

    override fun initGui() {
        super.initGui()
        if (powerView) refreshGraph()
        rebuildButtons()
    }

    override fun actionPerformed(button: GuiButton) {
        when (button.id) {
            POWER_ON -> if (!tile.power) PacketHandlerASM.sendPacketServer(PowerMessage(tile, true))
            SHOW_POWER -> if (tile.power) {
                powerView = true
                refreshGraph()
                rebuildButtons()
            }
            BACK -> {
                powerView = false
                rebuildButtons()
            }
            else -> {
                if (!powerView || button.id < TARGET_BASE) return
                val selected = powers.getOrNull(button.id - TARGET_BASE) ?: return
                val current = currentGraph()?.firstOrNull { it === selected } ?: return
                dispatchQualifiedPowerToggle(world, current) { requested ->
                    PacketHandlerASM.sendPacketServer(PowerMessage(current, requested))
                }
            }
        }
    }

    override fun updateScreen() {
        super.updateScreen()
        val rider = player.ridingEntity
        if (rider != null && tile.seat === rider) sawBoundRide = true
        if (!world.blockExists(tile.xCoord, tile.yCoord, tile.zCoord) ||
            world.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) !== tile || tile.isInvalid ||
            player.worldObj !== world ||
            (rider != null && (rider !is EntitySeat || tile.seat != null && tile.seat !== rider)) ||
            (rider == null && (sawBoundRide || updateTicks > 100))) {
            player.closeScreen()
            return
        }
        updateTicks++
        if (powerView) {
            val previous = powers
            refreshGraph()
            if (previous.size != powers.size || previous.indices.any { previous[it] !== powers[it] }) rebuildButtons()
            if (tile.power && updateTicks % 5 == 0 && powers.isNotEmpty()) {
                repeat(minOf(8, powers.size)) {
                    val target = powers[requestCursor % powers.size]
                    requestCursor++
                    PacketHandlerASM.sendPacketServer(RPowerMessage(target))
                }
            }
        } else {
            val visibleButtons = buttonList.filterIsInstance<GuiButton>()
            if (tile.power && visibleButtons.none { it.id == SHOW_POWER && it.visible }) rebuildButtons()
            if (!tile.power && visibleButtons.none { it.id == POWER_ON }) rebuildButtons()
        }
        for (button in buttonList.filterIsInstance<NCustomGuiButtonOnOff>()) {
            val entity = powers.getOrNull(button.id - TARGET_BASE)
            val target = entity as? IPowerControlledByUser
            val uscPower = (entity as? TileUSC42)?.let { qualifiedUSCPower(world, it) }
            val ciwsPower = (entity as? TileCIWSBlock1B)?.let { qualifiedCIWSPower(world, it) }
            button.enabled = tile.power && target != null && (entity !is TileUSC42 || uscPower != null) &&
                (entity !is TileCIWSBlock1B || ciwsPower != null)
            if (target != null) {
                button.pushed = !runCatching(target::canChangePower).getOrDefault(false)
                button.displayString = powerLabel(target, uscPower)
            }
        }
    }

    override fun handleMouseInput() {
        super.handleMouseInput()
        if (!powerView) return
        val wheel = Mouse.getEventDWheel()
        val mouseX = Mouse.getEventX() * width / mc.displayWidth
        val mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1
        if (wheel != 0 && inScroll(mouseX, mouseY) && scroll.scroll(wheel, rows.size)) rebuildButtons()
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (powerView && mouseButton == 0 && inScroll(mouseX, mouseY) &&
            mouseX >= guiLeft + 40 + scroll.width - scroll.scrollBarWidth) {
            scroll.beginDrag(mouseX - guiLeft - 40, mouseY - guiTop - 36, rows.size)
            rebuildButtons()
            return
        }
        if (powerView && !inScroll(mouseX, mouseY) &&
            !(mouseX in (guiLeft + 365) until (guiLeft + 385) && mouseY in (guiTop + 6) until (guiTop + 26))) return
        super.mouseClicked(mouseX, mouseY, mouseButton)
    }

    override fun mouseClickMove(mouseX: Int, mouseY: Int, clickedMouseButton: Int, timeSinceLastClick: Long) {
        if (powerView && clickedMouseButton == 0 && scroll.drag(mouseY - guiTop - 36, rows.size)) rebuildButtons()
        else super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick)
    }

    override fun mouseMovedOrUp(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (mouseButton == 0) scroll.endDrag()
        super.mouseMovedOrUp(mouseX, mouseY, mouseButton)
    }

    private fun inScroll(x: Int, y: Int): Boolean =
        x in (guiLeft + 40) until (guiLeft + 365) && y in (guiTop + 36) until (guiTop + 191)

    private fun currentGraph(): List<TileEntity>? = tile.tileCD?.getNormalPowerTiles()

    private fun refreshGraph() {
        val graph = currentGraph()
        graphUnavailable = graph == null
        if (graph != null && capturedClientTargets == null) capturedClientTargets = graph.toList()
        powers = if (graph == null) emptyList() else capturedClientTargets.orEmpty().filter { captured ->
            graph.any { it === captured }
        }
        rows = UYQ21PowerLayout.rows(powers.mapNotNull { it as? IPowerControlledByUser })
        scroll.clamp(rows.size)
    }

    private fun rebuildButtons() {
        buttonList.clear()
        if (!powerView) {
            if (!tile.power) buttonList.add(NGuiButton(POWER_ON, guiLeft + 170, guiTop + 106, 40, "Power On"))
            if (tile.power) buttonList.add(NCustomGuiButtonPower(SHOW_POWER, guiLeft + 90, guiTop + 9, 78, "Weapon System"))
            return
        }
        buttonList.add(NGuiButton(BACK, guiLeft + 365, guiTop + 6, 20, "×"))
        val first = scroll.firstRow
        val last = minOf(rows.size, first + scroll.visibleRows)
        for (rowIndex in first until last) {
            for ((column, powerIndex) in rows[rowIndex].withIndex()) {
                val target = powers.getOrNull(powerIndex) as? IPowerControlledByUser ?: continue
                val y = guiTop + 36 + floor(rowIndex * 20 - scroll.offsetPixels).toInt()
                buttonList.add(NCustomGuiButtonOnOff(TARGET_BASE + powerIndex,
                    guiLeft + 40 + column * 80, y, 80,
                    powerLabel(target, (target as? TileUSC42)?.let { qualifiedUSCPower(world, it) })).also {
                        it.clip = intArrayOf(guiLeft + 40, guiTop + 36, guiLeft + 365, guiTop + 191)
                        if (target is TileUSC42 && qualifiedUSCPower(world, target) == null ||
                            target is TileCIWSBlock1B && qualifiedCIWSPower(world, target) == null) it.enabled = false
                    })
            }
        }
    }

    override fun drawGuiContainerForegroundLayer(mouseX: Int, mouseY: Int) {
        if (powerView) {
            fontRendererObj.drawString("NORMAL Power", 40, 9, 0xFFFFFF)
            fontRendererObj.drawString("Loaded targets only; launch and ACTS controls unavailable", 40, 25, 0xC0C0C0)
            if (graphUnavailable) fontRendererObj.drawString("Power network unavailable or over limit", 40, 195, 0xFF9999)
            else if (powers.isEmpty()) fontRendererObj.drawString("No loaded connected power targets", 40, 195, 0xC0C0C0)
        } else {
            fontRendererObj.drawString("UYQ21 · Missile", 40, 30, 0xFFFFFF)
            fontRendererObj.drawString("Launch functions are not restored", 40, 118, 0xC0C0C0)
            fontRendererObj.drawString("ADS → C&D NORMAL", 40, 139, 0xC0C0C0)
        }
    }

    override fun drawGuiContainerBackgroundLayer(partialTicks: Float, mouseX: Int, mouseY: Int) {
        // Original SimpleContainerGuiElement background integer 0 is opaque RGB black.
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xFF000000.toInt())
        if (powerView) {
            val barTop = guiTop + 36 + (scroll.barTopRatio * scroll.height).toInt()
            val barHeight = (scroll.barRatio * scroll.height).toInt()
            drawRect(guiLeft + 360, guiTop + 36, guiLeft + 361, guiTop + 191, 0xFFCCCCCC.toInt())
            drawRect(guiLeft + 361, barTop, guiLeft + 365, minOf(guiTop + 191, barTop + barHeight), 0xFF888888.toInt())
        }
    }

    override fun doesGuiPauseGame(): Boolean = false

    private fun powerLabel(target: IPowerControlledByUser, uscPower: Boolean?): String =
        "${target.powerName}:${when { target is TileUSC42 && uscPower == null -> "Unknown"; target is TileUSC42 -> if (uscPower == true) "ON" else "OFF"; target is TileCIWSBlock1B && qualifiedCIWSPower(world, target) == null -> "Unknown"; target is TileCIWSBlock1B -> if (qualifiedCIWSPower(world, target) == true) "ON" else "OFF"; target.power -> "ON"; else -> "OFF" }}"

    private companion object {
        const val POWER_ON = 10_000
        const val SHOW_POWER = 10_001
        const val BACK = 10_002
        const val TARGET_BASE = 20_000
    }
}
