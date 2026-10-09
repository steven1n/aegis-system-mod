package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSVolleyTest {
    @Test fun `source interleaving uses descending first updates and thirds`() {
        assertEquals(listOf(3, 2, 1), TileCIWSBlock1B.VOLLEY_STEPS)
        assertEquals(listOf(55.0, 55.0 * 2.0 / 3.0, 55.0 / 3.0),
            TileCIWSBlock1B.VOLLEY_STEPS.map { 55.0 * EntityBulletCIWS.firstStepFactor(it) })
    }

    @Test fun `first update restores full motion when its update throws`() {
        val bullet = EntityBulletCIWS(UYQTestWorld(remote = true))
        bullet.motionX = 55.0
        bullet.motionY = 6.0
        bullet.motionZ = -3.0
        bullet.worldObj = null

        assertThrows(NullPointerException::class.java) { bullet.firstUpdate(3) }
        assertEquals(55.0, bullet.motionX)
        assertEquals(6.0, bullet.motionY)
        assertEquals(-3.0, bullet.motionZ)
    }
}
