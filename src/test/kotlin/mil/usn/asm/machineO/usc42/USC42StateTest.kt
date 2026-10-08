package mil.usn.asm.machineO.usc42

import net.minecraft.nbt.NBTTagCompound
import net.minecraft.tileentity.TileEntity
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class USC42StateTest {
    @Test fun `fresh state and absent NBT are intentionally different`() {
        val fresh = TileUSC42()
        assertFalse(fresh.power)
        assertEquals(9f, fresh.angleSPD)
        assertTrue(fresh.rotateONOFF)
        assertEquals(0.0, fresh.rotation.angYaw)
        assertEquals(0.0, fresh.rotation.angPitch)
        assertEquals(0.0, fresh.rotation.tangYaw)
        assertEquals(0.0, fresh.rotation.tangPitch)

        fresh.readFromNBT(NBTTagCompound())
        assertFalse(fresh.power)
        assertEquals(0f, fresh.angleSPD)
        assertFalse(fresh.rotateONOFF)
        assertEquals(0.0, fresh.rotation.tangYaw)
        assertEquals(0.0, fresh.rotation.tangPitch)
    }

    @Test fun `five raw keys round trip with original yaw load quirk`() {
        TileEntity.addMapping(TileUSC42::class.java, "TileUSC42")
        val tile = TileUSC42()
        val nbt = NBTTagCompound().apply {
            setDouble("tangYaw", 30.0)
            setDouble("tangPitch", -25.0)
            setFloat("angleSPD", 4f)
            setBoolean("rotateONOFF", true)
            setBoolean("power", true)
        }
        tile.readFromNBT(nbt)
        assertEquals(0.0, tile.rotation.angYaw, "load never assigns current yaw")
        assertEquals(-25.0, tile.rotation.angPitch, "second pitch assignment overwrites first")
        assertEquals(30.0, tile.rotation.tangYaw)
        assertEquals(-25.0, tile.rotation.tangPitch)
        assertEquals(4f, tile.angleSPD)
        assertTrue(tile.power)
        val saved = NBTTagCompound()
        tile.writeToNBT(saved)
        listOf("tangYaw", "tangPitch", "angleSPD", "rotateONOFF", "power").forEach {
            assertTrue(saved.hasKey(it), it)
        }
        assertEquals(30.0, saved.getDouble("tangYaw"))
        assertEquals(-25.0, saved.getDouble("tangPitch"))
    }

    @Test fun `setTYP snaps near values and tick sync requires both axes`() {
        val state = USC42RotationState()
        assertTrue(state.setTYP(0.0, 0.0))
        assertFalse(state.tick(3, 9f, true))
        assertFalse(state.setTYP(30.0, 0.0))
        assertFalse(state.tick(3, 9f, true), "yaw only does not send")
        assertFalse(state.setTYP(30.0, 20.0))
        assertTrue(state.tick(3, 9f, true), "both nonzero pre-step deltas send")
        assertEquals(18.0, state.angYaw)
        assertEquals(9.0, state.angPitch)
        assertFalse(state.tick(3, 9f, false), "stopped rotation does not send")
    }

    @Test fun `metadata correction and 180 degree tie follow original branch comparisons`() {
        val expectedYaw = listOf(-9.0, -9.0, 9.0, -9.0)
        for (meta in 0..3) {
            val state = USC42RotationState()
            state.setAngPitchYaw(20.0, 180.0)
            assertTrue(state.tick(meta, 9f, true), "meta $meta")
            assertEquals(expectedYaw[meta], state.angYaw, "meta $meta")
        }
        val tie = USC42RotationState()
        tie.setAngPitchYaw(1.0, 180.0)
        tie.tick(3, 9f, true)
        assertEquals(-9.0, tie.angYaw, "equal 180-degree choices use negative branch")
        val nbt = NBTTagCompound().apply { setDouble("tangYaw", 30.0); setDouble("tangPitch", 2.0) }
        tie.readFromNBT(nbt)
        assertEquals(-9.0, tie.angYaw, "live NBT reread retains present yaw")
        assertEquals(2.0, tie.angPitch)
        assertThrows(IllegalArgumentException::class.java) { tie.tick(-1, 9f, true) }
    }
}
