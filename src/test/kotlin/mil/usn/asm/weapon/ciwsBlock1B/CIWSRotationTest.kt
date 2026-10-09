package mil.usn.asm.weapon.ciwsBlock1B

import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSRotationTest {
    @Test fun `metadata math uses four original positions and positive remainder`() {
        assertEquals(listOf(90.0, 180.0, -90.0, 0.0), (0..3).map(CIWSRotationState::metadataYaw))
        assertEquals(90.0, CIWSRotationState.metadataYaw(4))
        assertTrue(CIWSRotationState.metadataYaw(-1).isNaN())
    }

    @Test fun `NBT load retains original yaw quirk and missing speed is zero`() {
        val state = CIWSRotationState()
        state.initialize(0)
        val tag = NBTTagCompound().apply { setDouble("tangYaw", 110.0); setDouble("tangPitch", 12.0) }
        state.readFromNBT(tag)
        assertEquals(90.0, state.angYaw)
        assertEquals(12.0, state.angPitch)
        assertEquals(110.0, state.tangYaw)
        assertEquals(12.0, state.tangPitch)
    }

    @Test fun `non-pass rotation clamps yaw and pitch at original limits`() {
        val state = CIWSRotationState()
        state.initialize(3)
        state.setTYP(200.0, 100.0)
        repeat(40) { state.tick(3, 5.75f, true) }
        assertEquals(-150.0, state.angYaw, 0.001)
        assertEquals(85.0, state.angPitch, 0.001)
    }
}
