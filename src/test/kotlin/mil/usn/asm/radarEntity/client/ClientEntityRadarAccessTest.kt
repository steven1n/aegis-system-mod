package mil.usn.asm.radarEntity.client

import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.vector.Vec3D
import mil.usn.asm.vector.Vec3I
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ClientEntityRadarAccessTest {
    @Test
    fun `world reset removes tracks debug state and search origin`() {
        val access = ClientEntityRadarAccess()
        access.addRadarEntity(
            SingleClientRadarEntityData(
                "target",
                RadarEntityStatus.Found,
                12,
                Vec3D(10.0, 70.0, 20.0),
                Vec3D(9.0, 70.0, 20.0),
                1,
                44,
                null,
            ),
        )
        access.setDebugPoint("aim", Vec3D(1.0, 2.0, 3.0), "Aim")
        access.radarSearchPosition = Vec3I(7, 8, 9)
        access.dataUpdate = true

        access.reset()

        assertTrue(access.entityList.isEmpty())
        assertTrue(access.listRMED.isEmpty())
        assertTrue(access.getAllDebugPoint().isEmpty())
        assertEquals(Vec3I(0, 0, 0), access.radarSearchPosition)
        assertFalse(access.dataUpdate)
    }
}
