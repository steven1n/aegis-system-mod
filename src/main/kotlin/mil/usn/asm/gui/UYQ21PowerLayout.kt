package mil.usn.asm.gui

import mil.usn.asm.enums.PowerCategory
import mil.usn.asm.toolStruct.power.IPowerControlledByUser

/** Original EnumMap category order and chunks of four, including empty category rows. */
internal object UYQ21PowerLayout {
    fun rows(powers: List<IPowerControlledByUser>): List<List<Int>> {
        val rows = ArrayList<List<Int>>()
        for (category in PowerCategory.values()) {
            val indices = powers.indices.filter { powers[it].powerCategory == category }
            if (indices.isEmpty()) rows.add(emptyList()) else rows.addAll(indices.chunked(4))
        }
        return rows
    }
}
