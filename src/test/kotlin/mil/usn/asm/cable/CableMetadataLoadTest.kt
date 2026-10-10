package mil.usn.asm.cable

import mil.usn.asm.TickEventManager
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.vector.Vec3I
import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Cold TileEntity restore and Forge metadata-cache behavior; no game is launched. */
class CableMetadataLoadTest {
    private fun loaded(world: UYQTestWorld, x: Int, metadata: Int): TileCable {
        val cable = TileCable()
        cable.readFromNBT(NBTTagCompound().also {
            it.setInteger("x", x)
            it.setInteger("y", 56)
            it.setInteger("z", -174)
        })
        world.installLogical(x, 56, -174, cable)
        world.metadata(x, 56, -174, metadata)
        return cable
    }

    @Test
    fun `cold default constructor reads all saved metadata values and existing signals`() {
        val world = UYQTestWorld()
        try {
            for ((index, expected) in CableKind.values().withIndex()) {
                val cable = loaded(world, 1200 + index, index)
                assertEquals(-1, cable.blockMetadata)
                assertEquals(expected, cable.kind)
                assertEquals(index, cable.blockMetadata)
                val signals = when (expected) {
                    CableKind.White -> setOf(SignalKind.White)
                    CableKind.Gray -> setOf(SignalKind.Gray)
                    CableKind.Black -> setOf(SignalKind.White, SignalKind.Gray)
                }
                assertEquals(signals, cable.carriedSignals)
            }
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test
    fun `no world detached override and invalid metadata keep safe behavior`() {
        val unattached = TileCable()
        assertEquals(-1, unattached.blockMetadata)
        assertEquals(CableKind.White, unattached.kind)

        val world = UYQTestWorld()
        try {
            for (invalid in listOf(-1, 3, 15)) {
                val cable = loaded(world, 1220 + invalid, invalid)
                assertEquals(CableKind.White, cable.kind)
            }
            val detached = TileCable(Vec3I(1240, 56, -174), CableKind.Gray)
            world.installLogical(1240, 56, -174, detached)
            world.metadata(1240, 56, -174, CableKind.Black.ordinal)
            assertEquals(CableKind.Gray, detached.kind)
            assertEquals(-1, detached.blockMetadata)
            assertEquals(setOf(SignalKind.Gray), detached.carriedSignals)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test
    fun `metadata invalidation and new instance reload observe current world value`() {
        val world = UYQTestWorld()
        try {
            val first = loaded(world, 1260, CableKind.Black.ordinal)
            assertEquals(-1, first.blockMetadata)
            assertEquals(CableKind.Black, first.kind)

            world.metadata(1260, 56, -174, CableKind.Gray.ordinal)
            first.updateContainingBlockInfo()
            assertEquals(-1, first.blockMetadata)
            assertEquals(CableKind.Gray, first.kind)
            assertEquals(setOf(SignalKind.Gray), first.carriedSignals)

            world.remove(1260, 56, -174)
            val reloaded = loaded(world, 1260, CableKind.White.ordinal)
            assertEquals(-1, reloaded.blockMetadata)
            assertEquals(CableKind.White, reloaded.kind)
            assertEquals(setOf(SignalKind.White), reloaded.carriedSignals)
        } finally {
            TickEventManager.resetCableTickUpdate(false)
        }
    }
}
