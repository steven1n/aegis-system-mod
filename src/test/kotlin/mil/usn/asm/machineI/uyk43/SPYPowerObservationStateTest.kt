package mil.usn.asm.machineI.uyk43

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File

class SPYPowerObservationStateTest {
    @Test
    fun `power observation is transient and every local or restored setter clears it`() {
        val world = UYQTestWorld(remote = true)
        val terminal = TileUYK43_SPY1D()
        world.install(1, 64, 1, terminal)
        assertNull(terminal.lastPowerObservation)

        terminal.recordPowerObservation(false, 11)
        assertEquals(TileUYK43_SPY1D.PowerObservation(false, 11), terminal.lastPowerObservation)
        terminal.power = false
        assertNull(terminal.lastPowerObservation, "same-value local setter clears receipt")

        terminal.recordPowerObservation(true, 12)
        terminal.power = false
        assertNull(terminal.lastPowerObservation, "changed setter clears receipt")

        terminal.recordPowerObservation(true, 13)
        val saved = NBTTagCompound().apply { setBoolean("power", true) }
        terminal.readFromNBT(saved)
        assertNull(terminal.lastPowerObservation, "NBT load cannot restore a client receipt")
        val source = File("src/main/kotlin/mil/usn/asm/machineI/uyk43/TileUYK43_SPY1D.kt").readText()
        val writeNBT = source.substringAfter("override fun writeToNBT(compound: NBTTagCompound)")
            .substringBefore("companion object")
        assertFalse(writeNBT.contains("powerObservation"), "the receipt has no persisted NBT field")

        terminal.recordPowerObservation(false, 14)
        terminal.invalidate()
        assertNull(terminal.lastPowerObservation)

        val unloading = TileUYK43_SPY1D()
        world.install(2, 64, 1, unloading)
        unloading.recordPowerObservation(true, 15)
        unloading.onChunkUnload()
        assertNull(unloading.lastPowerObservation)
    }
}
