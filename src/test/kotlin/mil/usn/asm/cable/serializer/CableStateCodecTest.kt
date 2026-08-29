package mil.usn.asm.cable.serializer

import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.MasterPort
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.radar.ops20.TileOPS20
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.vector.Vec3I
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CableStateCodecTest {
    private class Device(override val pos: Vec3I) : CableDevice {
        override val info = CableConnectableInfo(setOf(SignalKind.White))
        val slave = SlavePort<Device, Device>(this)
        val master = MasterPort(this, listOf(Device::class.java), SignalKind.White) { it.slave }
        override val portContainer = PortsContainer(this, master, slave)
    }

    @Test
    fun `full snapshot restores a connection by exact coordinates`() {
        val source = Device(Vec3I(1, 2, 3))
        val target = Device(Vec3I(9, 8, 7))
        source.master.tryConnectTo(sequenceOf(target to target.slave))
        val encoded = CableStateCodec.encode(listOf(source, target))
        source.master.disconnect()

        val devices = listOf(source, target)
        CableStateCodec.apply(encoded, devices, devices.associateBy(Device::pos)::get)

        assertTrue(source.master.hasConnection)
        assertSame(target, source.master.connection?.slaveTile)
        assertTrue(target.slave.hasConnection)
    }

    @Test
    fun `snapshot replaces stale links and preserves disabled ports`() {
        val source = Device(Vec3I(1, 0, 0))
        val target = Device(Vec3I(2, 0, 0))
        source.master.accept = false
        target.slave.accept = false
        val encoded = CableStateCodec.encode(listOf(source, target))

        source.master.accept = true
        target.slave.accept = true
        source.master.tryConnectTo(sequenceOf(target to target.slave))
        CableStateCodec.apply(encoded, listOf(source, target), mapOf(source.pos to source, target.pos to target)::get)

        assertFalse(source.master.accept)
        assertFalse(target.slave.accept)
        assertFalse(source.master.hasConnection)
        assertFalse(target.slave.hasConnection)
    }

    @Test
    fun `unknown tile record is skipped without desynchronizing following records`() {
        val unknown = Device(Vec3I(0, 0, 0))
        val known = Device(Vec3I(3, 0, 0))
        known.master.accept = false
        val encoded = CableStateCodec.encode(listOf(unknown, known))
        known.master.accept = true

        CableStateCodec.apply(encoded, listOf(known)) { if (it == known.pos) known else null }

        assertFalse(known.master.accept)
    }

    @Test
    fun `restore does not depend on target tile record order`() {
        val source = Device(Vec3I(1, 0, 0))
        val target = Device(Vec3I(2, 0, 0))
        source.master.tryConnectTo(sequenceOf(target to target.slave))
        val encoded = CableStateCodec.encode(listOf(source, target))

        source.master.disconnect()
        target.slave.accept = false
        CableStateCodec.apply(encoded, listOf(source, target), mapOf(source.pos to source, target.pos to target)::get)

        assertTrue(target.slave.accept)
        assertSame(target, source.master.connection?.slaveTile)
    }

    @Test
    fun `radar fixed ports exist before a client snapshot touches their getters`() {
        val serverSurface = TileOPS20().apply {
            xCoord = 10
            yCoord = 64
            zCoord = 10
            uykPort.accept = false
        }
        val serverSpy = TileSPY1DV5().apply {
            xCoord = 20
            yCoord = 70
            zCoord = 20
            uykPort.accept = false
        }
        val encoded = CableStateCodec.encode(listOf(serverSurface, serverSpy))

        // Fresh client instances deliberately never access `uykPort` before
        // applying Packet 96. This was the real crash path when the port was lazy.
        val clientSurface = TileOPS20().apply {
            xCoord = 10
            yCoord = 64
            zCoord = 10
        }
        val clientSpy = TileSPY1DV5().apply {
            xCoord = 20
            yCoord = 70
            zCoord = 20
        }
        val clients = listOf(clientSurface, clientSpy)

        CableStateCodec.apply(encoded, clients, clients.associateBy { it.pos }::get)

        assertFalse(clientSurface.uykPort.accept)
        assertFalse(clientSpy.uykPort.accept)
    }
}
