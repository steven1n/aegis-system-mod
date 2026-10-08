package mil.usn.asm.gui

import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK

/** Stable IDs stay in the existing GuiButton input path; geometry is child-local. */
internal object Link11ButtonIds {
    const val ACTION_START = 1000
    const val OPEN = 1000
    const val JOIN = 1001
    const val CLOSE = 1002
    const val DEFECT = 1003
    const val GENERATE = 1004
    const val ENTER = 1005
    const val DIGIT_BASE = 1010
    const val CLEAR = 1020

    fun owns(id: Int): Boolean = id in ACTION_START..CLEAR
}

internal enum class Link11ButtonKind { WCSB, STANDARD }

internal data class Link11ButtonLayout(
    val id: Int,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val label: String,
    val kind: Link11ButtonKind,
    val pushed: Boolean = false,
)

/** Renderer-used geometry for the 200x160 LINK child hosted at (170,30). */
internal object Link11GuiLayout {
    const val childWidth = 200
    const val childHeight = 160
    const val hostWidth = 400
    const val hostHeight = 220
    const val childHostX = 170
    const val childHostY = 30

    fun buttons(form: Link11ModePanel.Form): List<Link11ButtonLayout> {
        fun wcsb(id: Int, x: Int, y: Int, label: String, pushed: Boolean = false) =
            Link11ButtonLayout(id, x, y, 60, 20, label, Link11ButtonKind.WCSB, pushed)
        fun standard(id: Int, x: Int, y: Int, width: Int, label: String) =
            Link11ButtonLayout(id, x, y, width, 20, label, Link11ButtonKind.STANDARD)

        return when (form) {
            Link11ModePanel.Form.START -> listOf(
                wcsb(Link11ButtonIds.OPEN, 10, 80, "Channel Open"),
                wcsb(Link11ButtonIds.JOIN, 110, 80, "Join Channel"),
            )
            Link11ModePanel.Form.OPENING -> listOf(
                wcsb(Link11ButtonIds.CLOSE, 10, 80, "Channel Close", true),
                wcsb(Link11ButtonIds.JOIN, 110, 80, "Join Channel"),
                wcsb(Link11ButtonIds.GENERATE, 60, 120, "Generate & Open"),
            )
            Link11ModePanel.Form.JOINING -> buildList {
                add(wcsb(Link11ButtonIds.OPEN, 10, 70, "Channel Open"))
                add(wcsb(Link11ButtonIds.DEFECT, 10, 95, "Defect Channel", true))
                add(wcsb(Link11ButtonIds.ENTER, 80, 130, "Enter").copy(width = 40))
                listOf(
                    Triple(7, 125, 70), Triple(8, 145, 70), Triple(9, 165, 70),
                    Triple(4, 125, 90), Triple(5, 145, 90), Triple(6, 165, 90),
                    Triple(1, 125, 110), Triple(2, 145, 110), Triple(3, 165, 110),
                    Triple(0, 125, 130),
                ).forEach { (digit, x, y) ->
                    add(standard(Link11ButtonIds.DIGIT_BASE + digit, x, y, 20, "$digit"))
                }
                // Original no-plus/minus constructor places C at offsetForM=(20,60), width 40.
                add(standard(Link11ButtonIds.CLEAR, 145, 130, 40, "C"))
            }
        }
    }

    fun hostX(childX: Int): Int = childHostX + childX
    fun hostY(childY: Int): Int = childHostY + childY
}

/** Per-open LINK form and notice; only qualified packet 80 establishes a displayed state. */
internal class Link11ModePanel {
    enum class Form { START, OPENING, JOINING }
    private var link: TileUYK43_LINK? = null
    private var cd: TileUYK43_CD? = null
    private var selectedForm: Form? = null
    private var lastShownReceipt: Pair<Link11Mode, Int>? = null
    val keypad = NumericKeypadGuiElement()
    var notice: String? = null
        private set
    private var noticeUntil: Long = 0

    fun enter(nextLink: TileUYK43_LINK?, nextCD: TileUYK43_CD?): Boolean {
        if (nextLink == null || nextCD == null) {
            clear()
            return false
        }
        if (link === nextLink && cd === nextCD) return false
        link = nextLink
        cd = nextCD
        selectedForm = null
        lastShownReceipt = null
        keypad.clear()
        notice = null
        return true
    }

    fun form(): Form {
        val receipt = cd?.lastLink11Observation
        val state = receipt?.let { it.mode to it.channel }
        if (state != lastShownReceipt) {
            selectedForm = null
            lastShownReceipt = state
        }
        return selectedForm ?: when (receipt?.mode) {
        Link11Mode.Open -> Form.OPENING
        Link11Mode.Join -> Form.JOINING
        else -> Form.START
        }
    }

    fun choose(form: Form) { selectedForm = form }
    fun currentCD(): TileUYK43_CD? = cd
    fun currentLink(): TileUYK43_LINK? = link

    fun observed(now: Long): String {
        val receipt = cd?.lastLink11Observation ?: return "Channel: Unknown"
        val age = radarObservationAge(receipt.appliedClientTick, now) ?: return "Channel: Unknown"
        return when (receipt.mode) {
            Link11Mode.Open -> "Open (Owner) ${receipt.channel}; last received $age ticks ago"
            Link11Mode.Join -> "Joined ${receipt.channel}; last received $age ticks ago"
            Link11Mode.Single -> "Single; last received $age ticks ago"
        }
    }

    fun showNotice(text: String, now: Long) {
        if (link == null || cd == null) return
        notice = text.take(120)
        noticeUntil = if (now <= Long.MAX_VALUE - 120L) now + 120L else Long.MAX_VALUE
    }

    fun visibleNotice(now: Long): String? = notice?.takeIf { now >= 0 && now <= noticeUntil }

    fun clear() {
        link = null
        cd = null
        selectedForm = null
        lastShownReceipt = null
        keypad.clear()
        notice = null
    }
}
