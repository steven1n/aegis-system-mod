package mil.usn.asm.block.seat

import mil.usn.asm.block.seat.client.SeatClientSync
import mil.usn.asm.machineI.uyq21.TileUYQ21
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.vector.Vec3I
import net.minecraft.entity.Entity
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.world.World
import net.minecraftforge.event.world.WorldEvent
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class SeatLifecycleTest {
    @Test
    fun `installed seat is positioned and spawned before Tile publishes it then retired on unload`() {
        val world = UYQTestWorld()
        val tile = TileUYQ21()
        tile.seatSync = { _, _ -> }
        world.install(4, 64, 3, tile, 3)
        val seat = tile.ensureInstalledSeat()
        assertNotNull(seat)
        assertSame(seat, tile.seat)
        assertSame(seat, world.getEntityByID(seat!!.entityId))
        assertEquals(5.3, seat.posX)
        assertEquals(63.75, seat.posY)
        assertEquals(3.5, seat.posZ)
        assertSame(seat, tile.ensureInstalledSeat())
        assertEquals(1, world.loadedEntityList.filterIsInstance<EntitySeat>().size)

        val orphan = EntitySeat(world, tile)
        world.addEntityForTest(900, orphan)

        SeatLifecycle.onWorldUnload(WorldEvent.Unload(world))
        assertNull(tile.seat)
        assertNull(seat.owner)
        assertTrue(seat.isDead)
        assertNull(orphan.owner)
        assertTrue(orphan.isDead)
    }

    @Test
    fun `seat suppresses both vanilla save paths and uses virtual rider offset`() {
        val world = UYQTestWorld()
        val tile = TileUYQ21()
        tile.seatSync = { _, _ -> }
        world.install(0, 64, 0, tile)
        val seat = tile.ensureInstalledSeat()!!
        assertFalse(seat.writeToNBTOptional(NBTTagCompound()))
        assertFalse(seat.writeMountToNBT(NBTTagCompound()))
        val rider = OffsetRider(world)
        rider.yOffset = 9f
        rider.mountEntity(seat)
        seat.updateRiderPosition()
        assertEquals(seat.posY + 1.25, rider.posY, 0.0001)
        tile.retireSeat()
        assertNull(rider.ridingEntity)
        assertNull(seat.owner)
        assertTrue(seat.isDead)
    }

    @Test
    fun `client pending68 waits for owner chunk and both objects with bound world and expiry`() {
        val world = UYQTestWorld(remote = true)
        val other = UYQTestWorld(remote = true)
        val pos = Vec3I(15, 64, -8)
        SeatClientSync.reset(world)
        world.chunkLoaded = false
        SeatClientSync.receiveInWorld(world, world, pos, 123)
        assertEquals(1, SeatClientSync.pendingCount)
        SeatClientSync.receiveInWorld(other, world, pos, 456)
        assertEquals(1, SeatClientSync.pendingCount)

        world.chunkLoaded = true
        val tile = TileUYQ21()
        world.install(pos.x, pos.y, pos.z, tile, 0)
        SeatClientSync.tickInWorld(world)
        assertEquals(1, SeatClientSync.pendingCount)
        val seat = EntitySeat(world)
        val expected = TileUYQ21.seatPosition(pos.x, pos.y, pos.z, 0)
        seat.setPosition(expected.first, expected.second, expected.third)
        world.addEntityForTest(123, seat)
        SeatClientSync.tickInWorld(world)
        assertEquals(0, SeatClientSync.pendingCount)
        assertSame(seat, tile.seat)

        SeatClientSync.receiveInWorld(world, world, pos, 999)
        repeat(101) { SeatClientSync.tickInWorld(world) }
        assertEquals(0, SeatClientSync.pendingCount)
        SeatClientSync.receiveInWorld(world, world, pos, 999)
        SeatClientSync.tickInWorld(other)
        assertEquals(0, SeatClientSync.pendingCount)
        SeatClientSync.reset()
    }

    @Test
    fun `client pending68 is bounded and rejects owner replacement and wrong entity`() {
        val world = UYQTestWorld(remote = true)
        val pos = Vec3I(15, 64, -8)
        SeatClientSync.reset(world)
        world.chunkLoaded = false
        repeat(300) { SeatClientSync.receiveInWorld(world, world, pos, it + 1) }
        assertEquals(256, SeatClientSync.pendingCount)
        SeatClientSync.reset(world)
        SeatClientSync.receiveInWorld(world, world, pos, 777)
        repeat(90) { SeatClientSync.tickInWorld(world) }
        SeatClientSync.receiveInWorld(world, world, pos, 777)
        repeat(11) { SeatClientSync.tickInWorld(world) }
        assertEquals(0, SeatClientSync.pendingCount)

        world.chunkLoaded = true
        val original = TileUYQ21()
        world.install(pos.x, pos.y, pos.z, original, 0)
        SeatClientSync.receiveInWorld(world, world, pos, 501)
        assertEquals(1, SeatClientSync.pendingCount)
        val replacement = TileUYQ21()
        world.install(pos.x, pos.y, pos.z, replacement, 0)
        val seat = EntitySeat(world)
        val expected = TileUYQ21.seatPosition(pos.x, pos.y, pos.z, 0)
        seat.setPosition(expected.first, expected.second, expected.third)
        world.addEntityForTest(501, seat)
        SeatClientSync.tickInWorld(world)
        assertEquals(0, SeatClientSync.pendingCount)
        assertNull(replacement.seat)

        SeatClientSync.receiveInWorld(world, world, pos, 502)
        world.addEntityForTest(502, object : Entity(world) {
            override fun entityInit() = Unit
            override fun readEntityFromNBT(nbt: NBTTagCompound) = Unit
            override fun writeEntityToNBT(nbt: NBTTagCompound) = Unit
        })
        SeatClientSync.tickInWorld(world)
        assertEquals(0, SeatClientSync.pendingCount)
        assertNull(replacement.seat)
        SeatClientSync.reset()
    }

    private class OffsetRider(world: World) : Entity(world) {
        override fun entityInit() = Unit
        override fun readEntityFromNBT(nbt: NBTTagCompound) = Unit
        override fun writeEntityToNBT(nbt: NBTTagCompound) = Unit
        override fun getYOffset(): Double = 1.25
    }
}
