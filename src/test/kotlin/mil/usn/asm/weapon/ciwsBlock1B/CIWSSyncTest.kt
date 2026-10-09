package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSSyncTest {
    @Test fun `initial snapshot has six original keys and rejects missing or nonfinite state`() {
        val tile = TileCIWSBlock1B()
        val packet = tile.descriptionPacket as net.minecraft.network.play.server.S35PacketUpdateTileEntity
        val tag = packet.func_148857_g()
        assertEquals(setOf("tangYaw", "tangPitch", "angleSPD", "rotateONOFF", "StackSize", "power"),
            tag.func_150296_c().filterIsInstance<String>().toSet())
        assertTrue(CIWSClientState.validSnapshot(tag))
        tag.removeTag("power")
        assertFalse(CIWSClientState.validSnapshot(tag))
        tag.setBoolean("power", false)
        tag.setDouble("tangYaw", Double.NaN)
        assertFalse(CIWSClientState.validSnapshot(tag))
    }

    @Test fun `loading unchanged false power with saved rotation off does not invoke setter effects`() {
        val world = UYQTestWorld(remote = false)
        val tile = TileCIWSBlock1B()
        world.installLogical(4, 64, 8, tile)
        val tag = NBTTagCompound().apply {
            setDouble("tangYaw", 180.0)
            setDouble("tangPitch", 0.0)
            setFloat("angleSPD", 0.0f)
            setBoolean("rotateONOFF", false)
            setInteger("StackSize", 0)
            setBoolean("power", false)
        }

        tile.readFromNBT(tag)

        assertFalse(tile.power)
        assertFalse(tile.rotateONOFF)
        assertFalse(tile.isInited)
        assertEquals(0, world.tileLookupCount, "NBT parsing does not query the installed World")
    }

    @Test fun `loading changed power preserves logical rotation but defers server side effects`() {
        val world = UYQTestWorld(remote = false)
        val tile = TileCIWSBlock1B()
        world.installLogical(4, 64, 8, tile)
        val tag = NBTTagCompound().apply {
            setDouble("tangYaw", 180.0)
            setDouble("tangPitch", 0.0)
            setFloat("angleSPD", 0.0f)
            setBoolean("rotateONOFF", false)
            setInteger("StackSize", 0)
            setBoolean("power", true)
        }

        tile.readFromNBT(tag)

        assertTrue(tile.power)
        assertTrue(tile.rotateONOFF, "the source setter's server-side logical effect is retained")
        assertFalse(tile.isInited)
        assertEquals(0, world.tileLookupCount, "installed synchronization waits for the one-shot lifecycle")
    }
}
