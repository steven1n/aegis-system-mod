package mil.usn.asm.gui

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSPowerGuiTest {
    @Test fun `unobserved CIWS is Unknown and cannot dispatch a toggle`() {
        val world = UYQTestWorld(remote = true)
        val tile = TileCIWSBlock1B()
        world.install(0, 64, 0, tile)
        assertNull(qualifiedCIWSPower(world, tile))
        var sent: Boolean? = null
        assertFalse(dispatchQualifiedPowerToggle(world, tile) { sent = it })
        assertNull(sent)
        tile.recordPowerObservation(false, world.totalWorldTime)
        assertEquals(false, qualifiedCIWSPower(world, tile))
        assertTrue(dispatchQualifiedPowerToggle(world, tile) { sent = it })
        assertEquals(true, sent)
        world.remove(0, 64, 0)
        assertNull(qualifiedCIWSPower(world, tile))
    }
}
