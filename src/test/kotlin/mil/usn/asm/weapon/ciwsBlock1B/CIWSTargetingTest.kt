package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import net.minecraft.entity.item.EntityItem
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSTargetingTest {
    @Test fun `risk retains source angle coefficient and base offset`() {
        val world = UYQTestWorld()
        val tile = TileCIWSBlock1B()
        world.install(0, 64, 0, tile)
        tile.rotation.initialize(0)
        val item = EntityItem(world)
        item.setPosition(10.0, 64.0, 0.0)
        item.lastTickPosX = 11.0; item.lastTickPosY = 64.0; item.lastTickPosZ = 0.0
        val anglePenalty = kotlin.math.sqrt(90.0 * 90.0) * .1
        assertEquals(-10.0 + 100.0 - anglePenalty + 100.0, CIWSTargeting.risk(tile, item), .0001)
        assertFalse(CIWSTargeting.eligible(item))
    }
}
