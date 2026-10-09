package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.registry.RegistryBlock
import mil.usn.asm.registry.RegistryEntity
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSCatalogTest {
    @Test fun `accepted normal registry identities are installed once`() {
        val entries = RegistryBlock.blockRegistrations.filter { it.registryName == "CIWS_Block1B" }
        assertEquals(1, entries.size)
        assertEquals("TileCIWSBlock1B", entries.single().tileRegistryName)
        assertSame(TileCIWSBlock1B::class.java, entries.single().tileClass)
        assertEquals("BulletCIWS", RegistryEntity.CIWS_NAME)
        assertEquals(1, RegistryEntity.CIWS_ID)
        assertEquals(30_000_000, RegistryEntity.CIWS_TRACKING_RANGE)
        assertEquals(1, RegistryEntity.CIWS_UPDATE_FREQUENCY)
        assertEquals(4, RegistryEntity.SEAT_ID)
        assertEquals("CIWSBlock1B", BlockCIWSBlock1B.unlocalizedName.substring(5))
    }
}
