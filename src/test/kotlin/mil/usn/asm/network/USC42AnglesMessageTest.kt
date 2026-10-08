package mil.usn.asm.network

import io.netty.buffer.Unpooled
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.network.tileSync.AngPitchYawMessage
import mil.usn.asm.vector.Vec3I
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class USC42AnglesMessageTest {
    @Test fun `64 keeps original pitch yaw order exact normal frame and finite decode`() {
        val usc = TileUSC42()
        val encoded = Unpooled.buffer()
        AngPitchYawMessage(usc, 12.5, -20.25).toBytes(encoded)
        assertEquals(29, encoded.readableBytes())
        val decoded = AngPitchYawMessage()
        decoded.fromBytes(encoded.copy())
        assertEquals(12.5, decoded.pitch)
        assertEquals(-20.25, decoded.yaw)
        assertEquals(12.5, encoded.getDouble(13))
        assertEquals(-20.25, encoded.getDouble(21))
        assertThrows(IllegalArgumentException::class.java) {
            AngPitchYawMessage().fromBytes(encoded.copy().writeByte(7))
        }
        val nonfinite = encoded.copy().setDouble(13, Double.NaN)
        assertThrows(IllegalArgumentException::class.java) { AngPitchYawMessage().fromBytes(nonfinite) }
        val acts = Unpooled.buffer()
        repeat(3) { acts.writeInt(it) }
        acts.writeBoolean(true)
        repeat(3) { acts.writeInt(it + 10) }
        acts.writeDouble(12.5)
        acts.writeDouble(-20.25)
        assertEquals(41, acts.readableBytes(), "ACTS framing decodes but its state is not applied")
        val actsDecoded = AngPitchYawMessage()
        actsDecoded.fromBytes(acts)
        assertNotNull(actsDecoded.actsPos)
        assertEquals(12.5, actsDecoded.pitch)
        assertEquals(-20.25, actsDecoded.yaw)
    }

    @Test fun `queued 64 applies only to exact current remote loaded USC and withholds ACTS`() {
        val world = UYQTestWorld(remote = true)
        val usc = TileUSC42()
        world.installLogical(2, 64, 0, usc)
        val pos = Vec3I(2, 64, 0)
        assertTrue(AngPitchYawMessage.applyQueuedClientAngles(world, { world }, pos, true, 7.0, 8.0,
            { world.getTileEntity(2, 64, 0) }))
        assertEquals(7.0, usc.rotation.tangPitch)
        assertEquals(8.0, usc.rotation.tangYaw)
        assertFalse(AngPitchYawMessage.applyQueuedClientAngles(world, { world }, pos, false, 9.0, 10.0, { usc }))
        assertFalse(AngPitchYawMessage.applyQueuedClientAngles(world, { world }, pos, true, Double.NaN, 1.0, { usc }))
        world.chunkLoaded = false
        assertFalse(AngPitchYawMessage.applyQueuedClientAngles(world, { world }, pos, true, 1.0, 2.0, { usc }))
        assertEquals(0, world.tileLookupsWhileUnloaded)
        world.chunkLoaded = true
        world.installLogical(2, 64, 0, TileUSC42())
        assertFalse(AngPitchYawMessage.applyQueuedClientAngles(world, { world }, pos, true, 1.0, 2.0, { usc }))
    }
}
