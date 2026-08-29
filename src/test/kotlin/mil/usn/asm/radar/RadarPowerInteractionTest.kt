package mil.usn.asm.radar

import mil.usn.asm.enums.PowerCategory
import mil.usn.asm.machineI.uyk43.BlockUYK43
import mil.usn.asm.machineI.uyk44.BlockUYK44
import mil.usn.asm.radar.ops20.BlockOPS20
import mil.usn.asm.radar.ops24b.BlockOPS24b
import mil.usn.asm.radar.ops28.BlockOPS28
import mil.usn.asm.radar.sps49.BlockSPS49
import mil.usn.asm.radar.spy1d_V5.BlockSPY1DV5
import mil.usn.asm.radar.spy1d_V6.BlockSPY1DV6
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RadarPowerInteractionTest {
    private class FakePower(private val allowed: Boolean) : IPowerControlledByUser {
        override var power: Boolean = false
        override val powerCategory: PowerCategory = PowerCategory.Radar
        override val powerName: String = "test radar"
        override fun canChangePower(): Boolean = allowed
    }

    @Test
    fun `right click core toggles only player controllable power`() {
        val allowed = FakePower(true)
        assertEquals(true, RadarPowerInteraction.toggle(allowed))
        assertTrue(allowed.power)
        assertEquals(false, RadarPowerInteraction.toggle(allowed))
        assertFalse(allowed.power)

        val denied = FakePower(false)
        assertNull(RadarPowerInteraction.toggle(denied))
        assertFalse(denied.power)
    }

    @Test
    fun `all P0 terminals and radars have a visible fallback render type`() {
        val renderTypes = listOf(
            BlockUYK43.getRenderType(),
            BlockUYK44.getRenderType(),
            BlockOPS20.INSTANCE.getRenderType(),
            BlockOPS24b.INSTANCE.getRenderType(),
            BlockOPS28.INSTANCE.getRenderType(),
            BlockSPS49.INSTANCE.getRenderType(),
            BlockSPY1DV5.INSTANCE.getRenderType(),
            BlockSPY1DV6.INSTANCE.getRenderType(),
        )

        assertTrue(renderTypes.all { it == 0 })
    }
}
