package mil.usn.asm.network

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.network.tileSync.PowerMessage
import mil.usn.asm.vector.Vec3I
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class USC42PowerObservationMessageTest {
    @Test fun `NORMAL 69 records only after setter and both notifications succeed`() {
        val world = UYQTestWorld(remote = true)
        val usc = TileUSC42()
        world.installLogical(1, 64, 1, usc)
        val pos = Vec3I(1, 64, 1)
        val order = mutableListOf<String>()
        assertTrue(PowerMessage.applyQueuedNormalClientReceipt(world, { world }, pos, true,
            { world.getTileEntity(1, 64, 1) }, { 42L }, { tile ->
                order += if ((tile as TileUSC42).power) "setter" else "unset"
                order += "dirty"
                order += "block"
            }))
        assertEquals(listOf("setter", "dirty", "block"), order)
        assertEquals(true, usc.lastPowerObservation?.value)
        assertEquals(42L, usc.lastPowerObservation?.appliedClientTick)

        usc.power = false
        assertNull(usc.lastPowerObservation, "direct setter clears receipt")
        assertThrows(IllegalStateException::class.java) {
            PowerMessage.applyQueuedNormalClientReceipt(world, { world }, pos, true,
                { world.getTileEntity(1, 64, 1) }, { 44L }, { error("notification failed") })
        }
        assertNull(usc.lastPowerObservation, "failed callback must not qualify power")
        assertTrue(usc.power, "existing apply-before-notification failure ordering remains")
    }

    @Test fun `wrong world loaded identity ACTS and unavailable clock cannot qualify USC`() {
        val world = UYQTestWorld(remote = true)
        val usc = TileUSC42()
        world.installLogical(2, 64, 0, usc)
        val pos = Vec3I(2, 64, 0)
        val mark = { _: net.minecraft.tileentity.TileEntity -> Unit }
        assertFalse(PowerMessage.applyQueuedNormalClientReceipt(world, { UYQTestWorld(remote = true) }, pos,
            true, { usc }, { 1L }, mark))
        assertNull(usc.lastPowerObservation)
        assertTrue(PowerMessage.applyQueuedNormalClientReceipt(world, { world }, pos,
            true, { usc }, { error("clock") }, mark))
        assertNull(usc.lastPowerObservation)
        usc.power = false
        world.installLogical(2, 64, 0, TileUSC42())
        assertFalse(PowerMessage.applyQueuedNormalClientReceipt(world, { world }, pos,
            true, { usc }, { 2L }, mark))
        assertNull(usc.lastPowerObservation)
    }
}
