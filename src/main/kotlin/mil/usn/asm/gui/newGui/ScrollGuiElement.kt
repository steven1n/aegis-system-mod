package mil.usn.asm.gui.newGui

import kotlin.math.floor

/** Original 325×155 scroll window, with pixel offset, raw-wheel speed and a 5px bar. */
internal class ScrollGuiElement(val width: Int = 325, val height: Int = 155, val rowHeight: Int = 20) {
    val scrollSpeed = 0.01
    val scrollBarWidth = 5
    var offsetPixels: Double = 0.0
        private set
    private var dragStartRatio = Double.NaN
    val firstRow: Int get() = floor(offsetPixels / rowHeight).toInt()
    val visibleRows: Int get() = (height + rowHeight - 1) / rowHeight + 1
    val barRatio: Double get() = (height.toDouble() / contentHeight.coerceAtLeast(height)).coerceAtMost(1.0)
    val barTopRatio: Double get() = if (maxOffset == 0.0) 0.0 else
        (1.0 - barRatio) * offsetPixels / maxOffset
    private var contentHeight = height
    private val maxOffset: Double get() = (contentHeight - height).coerceAtLeast(0).toDouble()

    fun scroll(rawWheel: Int, rowCount: Int): Boolean {
        updateHeight(rowCount)
        val next = (offsetPixels - rawWheel * scrollSpeed).coerceIn(0.0, maxOffset)
        if (next == offsetPixels) return false
        offsetPixels = next
        return true
    }

    fun beginDrag(x: Int, y: Int, rowCount: Int): Boolean {
        updateHeight(rowCount)
        if (x < width - scrollBarWidth || x >= width || y < 0 || y >= height) return false
        val cursor = y.toDouble() / height
        dragStartRatio = if (cursor in barTopRatio..(barTopRatio + barRatio)) cursor - barTopRatio else barRatio / 2
        drag(y, rowCount)
        return true
    }

    fun drag(y: Int, rowCount: Int): Boolean {
        if (dragStartRatio.isNaN()) return false
        updateHeight(rowCount)
        val progress = if (barRatio >= 1.0) 0.0 else
            ((y.toDouble() / height - dragStartRatio) / (1.0 - barRatio)).coerceIn(0.0, 1.0)
        val next = progress * maxOffset
        val changed = next != offsetPixels
        offsetPixels = next
        return changed
    }

    fun endDrag() { dragStartRatio = Double.NaN }

    fun clamp(rowCount: Int) {
        updateHeight(rowCount)
        offsetPixels = offsetPixels.coerceIn(0.0, maxOffset)
    }

    private fun updateHeight(rowCount: Int) { contentHeight = (rowCount.coerceAtLeast(0) * rowHeight).coerceAtLeast(height) }
}
