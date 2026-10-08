package mil.usn.asm.gui

import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK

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
