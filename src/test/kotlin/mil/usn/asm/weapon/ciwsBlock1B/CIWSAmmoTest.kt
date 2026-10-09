package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.ItemBulletCIWS
import net.minecraft.item.ItemStack
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSAmmoTest {
    @Test fun `server arithmetic loads fifty per item and ceil consumes partial item at cap`() {
        assertEquals(1500 to 30, TileCIWSBlock1B.ammoLoad(0, 30))
        assertEquals(1550 to 1, TileCIWSBlock1B.ammoLoad(1500, 2))
        assertEquals(1550 to 2, TileCIWSBlock1B.ammoLoad(1451, 2))
    }

    @Test fun `client inventory has no ammunition authority`() {
        val world = UYQTestWorld(remote = true)
        val tile = TileCIWSBlock1B()
        world.install(0, 64, 0, tile)
        val stack = ItemStack(ItemBulletCIWS(), 1)
        assertFalse(tile.addBullet(stack))
        assertEquals(1, stack.stackSize)
        assertEquals(0, tile.bulletStack)
    }
}
