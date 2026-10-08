package mil.usn.asm.gui

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import mil.usn.asm.CommonVars
import mil.usn.asm.enums.ActsMode
import mil.usn.asm.gui.newGui.buttons.NGuiButton
import mil.usn.asm.gui.newGui.buttons.NCustomGuiButtonWCSB
import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.network.link11.RequestLink11Setting
import mil.usn.asm.network.link11.SetLink11SettingMessage
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_SPY1D
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyk44.TileUYK44
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.UYK44ModeSetMessage
import mil.usn.asm.network.tileSync.UYKModeSetMessage
import mil.usn.asm.network.tileSync.RequestRadarEnabledMessage
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.vector.Vec3I
import net.minecraft.client.gui.GuiButton
import net.minecraft.client.gui.FontRenderer
import net.minecraft.client.gui.inventory.GuiContainer
import net.minecraft.client.Minecraft
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.ResourceLocation
import net.minecraft.world.World
import org.lwjgl.opengl.GL11
import kotlin.random.Random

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

/** Added C&D support rows in the original 200x160 child; the renderer and tests share this layout. */
internal object CDObservationSupportLayout {
    const val childWidth = 200
    const val lineStep = 10
    const val sampleLimitY = 110
    const val radarAgeY = 130
    const val spyPowerY = 160
    const val spyAgeY = 170

    data class Line(val text: String, val y: Int)

    fun radarAgeText(age: Long): String = "Radar client application age: $age ticks"
    fun spyAgeText(age: Long): String = "SPY client application age: $age ticks"

    fun wrapped(text: String, y: Int, exceedsChildWidth: (String) -> Boolean): List<Line> {
        val lines = mutableListOf<String>()
        var line = ""
        for (word in text.split(' ')) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (line.isNotEmpty() && exceedsChildWidth(candidate)) {
                lines += line
                line = word
            } else {
                line = candidate
            }
        }
        if (line.isNotEmpty()) lines += line
        return lines.mapIndexed { index, value -> Line(value, y + index * lineStep) }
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
    private val cdRadarEntryRequests = CDRadarEntryRequestTracker()
    private val cdSpyPowerRequests = CDSpyPowerRequestTracker()
    private val usc42PowerRequests = USC42EntryRequestTracker()
    private val link11Panel = Link11ModePanel()
    private var shownLinkForm: Link11ModePanel.Form? = null
    private var shownLink: TileUYK43_LINK? = null

    protected fun showLinkNotice(text: String) {
        if (currentTile() === link11Panel.currentLink() && link11Panel.currentCD() != null) {
            link11Panel.showNotice(text, world.totalWorldTime)
        }
    }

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
        refreshLinkButtons()
    }

    override fun actionPerformed(button: GuiButton) {
        if (button.id >= LINK_ACTION_START) {
            performLinkAction(button)
            return
        }
        val tile = currentTile() ?: return
        val installed = modeOf(tile) ?: return
        UYKModeSelectionState.dispatchButtonRequest(button, buttonSpecs, installed, noneMode) { requested ->
            sendMode(tile, requested)
        }
    }

    override fun updateScreen() {
        super.updateScreen()
        val tile = currentTile()
        if (tile == null) {
            mc.thePlayer?.closeScreen()
            return
        }
        val cdChild = (tile as? TileUYK43_CD)?.takeIf { it.mode == UYK43Type.CD }
        dispatchCDSpyPowerReadOnEntry(
            world, cdChild, player.posX, player.posY, player.posZ, cdSpyPowerRequests,
        ) { terminal -> PacketHandlerASM.sendPacketServer(RPowerMessage(terminal)) }
        dispatchCDRadarReadOnEntry(cdChild, cdRadarEntryRequests) {
            PacketHandlerASM.sendPacketServer(RequestRadarEnabledMessage(it))
        }
        val linkChild = (tile as? TileUYK43_LINK)?.takeIf { it.mode == UYK43Type.LINK }
        val linkedCD = linkChild?.let { resolveLoadedLINKCD(world, it) }
        if (link11Panel.enter(linkChild, linkedCD)) {
            linkedCD?.let { PacketHandlerASM.sendPacketServer(RequestLink11Setting(it)) }
        }
        val panel = cdChild ?: linkChild
        val usc = when {
            cdChild != null -> resolveLoadedCDUSC(world, cdChild)
            linkChild != null -> resolveLoadedLINKUSC(world, linkChild)
            else -> null
        }
        usc42PowerRequests.evaluate(panel, usc, player.posX, player.posY, player.posZ) {
            PacketHandlerASM.sendPacketServer(RPowerMessage(it))
        }
        refreshFromInstalledTile()
        refreshLinkButtons()
    }

    override fun onGuiClosed() {
        cdRadarEntryRequests.clear()
        cdSpyPowerRequests.clear()
        usc42PowerRequests.clear()
        link11Panel.clear()
        super.onGuiClosed()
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
        } else if (tile is TileUYK43_CD && tile.mode == UYK43Type.CD) {
            drawCDObservations(tile)
        } else if (tile is TileUYK43_LINK && tile.mode == UYK43Type.LINK) {
            drawLINKObservation(tile)
        } else if (tile is TileUYK43 && tile.mode in setOf(UYK43Type.CD, UYK43Type.LINK, UYK43Type.ACTS)) {
            CommonVars.unicodeFontRenderer.drawString("Mode page not restored", 170, 30, 0xA0A0A0)
        }
        if (tile is TileUYK43_LINK && tile.mode == UYK43Type.LINK) {
            link11Panel.visibleNotice(world.totalWorldTime)?.split('\n')?.take(2)?.forEachIndexed { index, text ->
                CommonVars.unicodeFontRenderer.drawString(text, 170, 195 + index * 10, 0xFFA84A)
            }
        } else CommonVars.unicodeFontRenderer.drawString(
            if (tile is TileUYK43_CD && tile.mode == UYK43Type.CD) "Local status only" else "Mode selection only",
            170, 202, 0xA0A0A0)
    }

    override fun drawGuiContainerBackgroundLayer(partialTicks: Float, mouseX: Int, mouseY: Int) {
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xFF000000.toInt())
    }

    override fun doesGuiPauseGame(): Boolean = false

    private fun drawCDObservations(tile: TileUYK43_CD) {
        val font = CommonVars.unicodeFontRenderer
        if (tile.actsMode != ActsMode.Normal) {
            font.drawString("Connected SPY : Unknown", 170, 40, 0xFFFFFF)
            font.drawString("Normal SPY view unavailable", 170, 50, 0xA0A0A0)
            font.drawString("Normal radar view unavailable", 170, 70, 0xA0A0A0)
            return
        }
        font.drawString("Local view; not full readiness", 170, 30, 0xFFFFFF)
        val spyView = cdSpyObservationView(world, tile, { world.totalWorldTime })
        if (spyView == null) {
            font.drawString("Connected SPY : Unknown", 170, 40, 0xFFFFFF)
            font.drawString("SPY power: Unknown", 170, CDObservationSupportLayout.spyPowerY, 0xA0A0A0)
            font.drawString("Receipt, age, or peers unavailable", 170, CDObservationSupportLayout.spyAgeY, 0xA0A0A0)
        } else {
            font.drawString("Connected SPY : ${spyView.facingBits}", 170, 40, 0xFFFFFF)
            font.drawString("SPY power last received: ${if (spyView.power) "ON" else "OFF"}", 170, CDObservationSupportLayout.spyPowerY, 0xA0A0A0)
            drawCDTextWithinChild(font, CDObservationSupportLayout.spyAgeText(spyView.age), 170, CDObservationSupportLayout.spyAgeY, 0xA0A0A0)
        }

        drawUSC42Observation(usc42ObservationView(resolveLoadedCDUSC(world, tile)) { world.totalWorldTime })
        font.drawString("Loaded-only; no sample correlation", 170, CDObservationSupportLayout.sampleLimitY, 0xA0A0A0)

        val observation = tile.lastRadarObservation
        val age = observation?.let { radarObservationAge(it.appliedClientTick, world.totalWorldTime) }
        if (observation == null || age == null) {
            font.drawString("Radar: Unknown; no usable reply", 170, 120, 0xA0A0A0)
            font.drawString("Radar age unavailable", 170, CDObservationSupportLayout.radarAgeY, 0xA0A0A0)
        } else {
            font.drawString("Radar last received: ${if (observation.enabled) "ON" else "OFF"}", 170, 120, 0xFFFFFF)
            drawCDTextWithinChild(font, CDObservationSupportLayout.radarAgeText(age), 170, CDObservationSupportLayout.radarAgeY, 0xA0A0A0)
        }
        font.drawString(
            when {
                spyView == null -> "Loaded peer projection unavailable"
                spyView.power -> "Loaded-local projection only"
                else -> "OFF gate; arrays not evaluated"
            },
            170, 100, 0xA0A0A0,
        )
        if (observation != null && age != null && !observation.enabled) {
            font.drawString("Please Connect Radar by Cable!!", 170, 90, 16734810)
        }
    }

    private fun drawLINKObservation(tile: TileUYK43_LINK) {
        val font = CommonVars.unicodeFontRenderer
        font.drawString("LINK / USC-42", 170, 10, 0xFFFFFF)
        drawCDTextWithinChild(font, link11Panel.observed(world.totalWorldTime), 170, 20, 0xFFFFFF)
        drawUSC42Observation(usc42ObservationView(resolveLoadedLINKUSC(world, tile)) { world.totalWorldTime })
        font.drawString("Loaded-only; last received", 170, 90, 0xA0A0A0)
        if (link11Panel.form() == Link11ModePanel.Form.JOINING) {
            font.drawString("Channel: ${link11Panel.keypad.value}", 180, 150, 0xFFFFFF)
        }
    }

    private fun performLinkAction(button: GuiButton) {
        if (!button.enabled || currentTile() !== link11Panel.currentLink()) return
        val cd = link11Panel.currentCD() ?: return
        when (button.id) {
            LINK_OPEN -> link11Panel.choose(Link11ModePanel.Form.OPENING)
            LINK_JOIN -> link11Panel.choose(Link11ModePanel.Form.JOINING)
            LINK_CLOSE, LINK_DEFECT -> PacketHandlerASM.sendPacketServer(
                SetLink11SettingMessage(cd, Link11Mode.Single, 0))
            LINK_GENERATE -> PacketHandlerASM.sendPacketServer(
                SetLink11SettingMessage(cd, Link11Mode.Open, Random.nextInt(1, 1_000_000)))
            LINK_ENTER -> PacketHandlerASM.sendPacketServer(
                SetLink11SettingMessage(cd, Link11Mode.Join, link11Panel.keypad.value))
            in LINK_DIGIT_BASE..LINK_DIGIT_BASE + 9 -> link11Panel.keypad.number(button.id - LINK_DIGIT_BASE)
            LINK_CLEAR -> link11Panel.keypad.clear()
        }
        refreshLinkButtons()
    }

    private fun refreshLinkButtons() {
        val link = currentTile() as? TileUYK43_LINK
        val cd = link11Panel.currentCD()
        val form = if (link === link11Panel.currentLink() && cd != null) link11Panel.form() else null
        if (shownLink === link && shownLinkForm == form) {
            val powered = link?.let { resolveLoadedLINKUSC(world, it)?.lastPowerObservation?.value == true } == true
            buttonList.filterIsInstance<NCustomGuiButtonWCSB>().forEach { button ->
                button.enabled = cd != null && (button.id !in setOf(LINK_OPEN, LINK_JOIN, LINK_GENERATE, LINK_ENTER) || powered)
            }
            return
        }
        buttonList.removeAll { it is NCustomGuiButtonWCSB }
        shownLink = link
        shownLinkForm = form
        if (form == null) return
        fun add(id: Int, x: Int, y: Int, width: Int, text: String, pushed: Boolean = false) {
            buttonList.add(NCustomGuiButtonWCSB(id, guiLeft + x, guiTop + y, width, text).also { it.pushed = pushed })
        }
        when (form) {
            Link11ModePanel.Form.START -> {
                add(LINK_OPEN, 180, 110, 80, "Channel Open")
                add(LINK_JOIN, 280, 110, 80, "Join Channel")
            }
            Link11ModePanel.Form.OPENING -> {
                add(LINK_CLOSE, 180, 110, 80, "Channel Close", true)
                add(LINK_JOIN, 280, 110, 80, "Join Channel")
                add(LINK_GENERATE, 220, 150, 100, "Generate & Open")
            }
            Link11ModePanel.Form.JOINING -> {
                add(LINK_OPEN, 180, 100, 80, "Channel Open")
                add(LINK_DEFECT, 180, 125, 80, "Defect Channel", true)
                add(LINK_ENTER, 180, 160, 80, "Enter")
                listOf(7, 8, 9, 4, 5, 6, 1, 2, 3, 0).forEachIndexed { index, digit ->
                    val x = if (index == 9) 280 else 280 + (index % 3) * 20
                    val y = if (index == 9) 160 else 100 + (index / 3) * 20
                    add(LINK_DIGIT_BASE + digit, x, y, 20, "$digit")
                }
                add(LINK_CLEAR, 320, 160, 20, "C")
            }
        }
        refreshLinkButtons()
    }

    private companion object {
        const val LINK_ACTION_START = 1000
        const val LINK_OPEN = 1000
        const val LINK_JOIN = 1001
        const val LINK_CLOSE = 1002
        const val LINK_DEFECT = 1003
        const val LINK_GENERATE = 1004
        const val LINK_ENTER = 1005
        const val LINK_DIGIT_BASE = 1010
        const val LINK_CLEAR = 1020
    }

    private fun drawUSC42Observation(view: USC42ObservationView?) {
        val font = CommonVars.unicodeFontRenderer
        font.drawString("USC42 Connect State :", 170, 50, 0xFFFFFF)
        font.drawString(if (view == null) "Unknown / unavailable" else "Loaded local route", 170, 60, 0xA0A0A0)
        font.drawString("Power last received: ${when (view?.power) { true -> "ON"; false -> "OFF"; null -> "Unknown" }}", 170, 70, 0xA0A0A0)
        font.drawString(if (view?.age == null) "Client age unavailable" else "Client age: ${view.age} ticks", 170, 80, 0xA0A0A0)
    }

    /** Wrap added CD support text to the original child width using the existing Unicode font. */
    private fun drawCDTextWithinChild(font: FontRenderer, text: String, x: Int, y: Int, color: Int) {
        CDObservationSupportLayout.wrapped(text, y) { candidate -> font.getStringWidth(candidate) > 200 }.forEach { line ->
            font.drawString(line.text, x, line.y, color)
        }
    }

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
    fun showLink11Notice(text: String) = showLinkNotice(text)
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
