package mil.usn.asm.machineI.uyk43

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.enums.ActsMode
import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CDRadarObservationStateTest {
    @Test
    fun `only a live remote NORMAL CD records transient last observation`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        world.install(4, 65, 9, cd)

        assertNull(cd.lastRadarObservation)
        cd.recordRadarObservation(true, 31L)
        assertEquals(TileUYK43_CD.RadarObservation(true, 31L), cd.lastRadarObservation)
        cd.recordRadarObservation(false, 37L)
        assertEquals(TileUYK43_CD.RadarObservation(false, 37L), cd.lastRadarObservation)

        val freshAtSamePosition = TileUYK43_CD()
        world.install(4, 65, 9, freshAtSamePosition)
        assertNull(freshAtSamePosition.lastRadarObservation)
        assertNull(cd.lastRadarObservation, "the replaced Tile is invalidated and cleared")
    }

    @Test
    fun `constructor server tile invalid mode and invalidated tile do not create observations`() {
        val server = UYQTestWorld(remote = false)
        val serverCd = TileUYK43_CD()
        server.install(1, 64, 1, serverCd)
        serverCd.recordRadarObservation(true, 8L)
        assertNull(serverCd.lastRadarObservation)

        val client = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        client.install(2, 64, 2, cd)
        cd.recordRadarObservation(true, 9L)
        cd.invalidate()
        assertNull(cd.lastRadarObservation)
    }

    @Test
    fun `ACTS mode does not record a local NORMAL observation`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        world.install(5, 64, 5, cd)
        cd.actsMode = ActsMode.ACTS

        cd.recordRadarObservation(false, 10L)

        assertNull(cd.lastRadarObservation)
    }

    @Test
    fun `NBT restore and chunk unload clear receipt without adding a saved field`() {
        val world = UYQTestWorld(remote = true)
        val cd = TileUYK43_CD()
        world.install(3, 64, 3, cd)
        cd.recordRadarObservation(false, 44L)

        val saved = NBTTagCompound()
        net.minecraft.tileentity.TileEntity.addMapping(TileUYK43_CD::class.java, "test:TileUYK43_CD_state")
        cd.writeToNBT(saved)
        assertFalse(saved.hasKey("radarObservation"))
        cd.readFromNBT(saved)
        assertNull(cd.lastRadarObservation)

        cd.recordRadarObservation(true, 45L)
        cd.onChunkUnload()
        assertNull(cd.lastRadarObservation)
    }
}
