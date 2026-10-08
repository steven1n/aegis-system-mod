package mil.usn.asm.gui

/** Original 0..999999 keypad arithmetic, kept separate from authoritative channel state. */
internal class NumericKeypadGuiElement(private val range: IntRange = 0..999999) {
    var value: Int = 0
        private set
    var resetOnInput: Boolean = false

    fun number(digit: Int): Boolean {
        if (digit !in 0..9) return false
        val next = (if (resetOnInput) 0L else value.toLong()) * 10L + digit
        if (next !in range.first.toLong()..range.last.toLong()) return false
        value = next.toInt()
        resetOnInput = false
        return true
    }

    fun clear() { value = 0 }
}
