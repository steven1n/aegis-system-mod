package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSChunkTicketsTest {
    @Test fun `policy budgets and finite sweep reject impossible covers`() {
        assertEquals(25, CIWSChunkTickets.PER_BULLET_PAIRS)
        assertEquals(128, CIWSChunkTickets.WORLD_TICKETS)
        assertEquals(512, CIWSChunkTickets.WORLD_PAIRS)
        assertEquals(256, CIWSChunkTickets.SERVER_TICKETS)
        assertEquals(1024, CIWSChunkTickets.SERVER_PAIRS)
        val bullet = EntityBulletCIWS(UYQTestWorld())
        bullet.motionX = 55.0
        assertNotNull(CIWSSweepAdmission.movement(bullet))
        bullet.motionX = Double.NaN
        assertNull(CIWSSweepAdmission.movement(bullet))
        bullet.motionX = 55.0
        assertNull(CIWSSweepAdmission.impactBase(bullet, Double.POSITIVE_INFINITY, 64.0, 0.0))
    }
}
