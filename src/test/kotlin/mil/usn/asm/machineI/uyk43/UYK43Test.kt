package mil.usn.asm.machineI.uyk43

import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import mil.usn.asm.vector.Vec3I
import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test

class UYK43Test {
    @Test
    fun `every mode creates its concrete terminal type`() {
        val expected = mapOf(
            UYK43Type.None to TileUYK43::class.java,
            UYK43Type.ADS to TileUYK43_ADS::class.java,
            UYK43Type.CD to TileUYK43_CD::class.java,
            UYK43Type.SPY1 to TileUYK43_SPY1D::class.java,
            UYK43Type.WCS to TileUYK43_WCS::class.java,
            UYK43Type.LINK to TileUYK43_LINK::class.java,
            UYK43Type.GunFCS to TileUYK43_GunFCS::class.java,
            UYK43Type.BMD to TileUYK43_BMD::class.java,
            UYK43Type.ACTS to TileUYK43_ACTS::class.java,
        )

        expected.forEach { (mode, type) ->
            val tile = mode.createTE()
            assertInstanceOf(type, tile)
            assertEquals(mode, tile.mode)
        }
    }

    @Test
    fun `mode NBT restore preserves the terminal mode`() {
        UYK43Type.values().forEach { mode ->
            val encoded = NBTTagCompound().apply { setInteger("mode", mode.ordinal) }

            val decoded = mode.createTE()
            decoded.readFromNBT(encoded)
            assertEquals(mode, decoded.mode)
        }
    }

    @Test
    fun `invalid NBT mode falls back to None`() {
        val encoded = NBTTagCompound().apply { setInteger("mode", Int.MAX_VALUE) }
        val tile = TileUYK43()

        tile.readFromNBT(encoded)

        assertEquals(UYK43Type.None, tile.mode)
    }

    @Test
    fun `CD radar access binds the installed tile coordinates`() {
        val cd = TileUYK43_CD().apply {
            xCoord = 123
            yCoord = 45
            zCoord = -678
        }

        val access = ServerEntityRadarAccess(cd)

        assertEquals(Vec3I(123, 45, -678), access.radarSearchPosition)
        assertEquals(cd, access.tileCD)
    }

    @Test
    fun `CD first initialization refreshes radar access after coordinates exist`() {
        val cd = TileUYK43_CD().apply {
            xCoord = -31
            yCoord = 70
            zCoord = 4096
        }

        cd.initEntity()

        assertEquals(Vec3I(-31, 70, 4096), cd.erAccess.radarSearchPosition)
        assertEquals(cd, cd.erAccess.tileCD)
    }
}
