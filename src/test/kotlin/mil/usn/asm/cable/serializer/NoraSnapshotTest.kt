package mil.usn.asm.cable.serializer

import mil.usn.asm.machineO.nora1.NoraPhysicalFixture
import mil.usn.asm.machineO.nora1.TileNORA
import mil.usn.asm.machineI.uyk44.TileUYK44SatelliteTR
import mil.usn.asm.machineI.uyk44.TileSimpleUYK44
import mil.usn.asm.vector.Vec3I
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream

class NoraSnapshotTest {
    @Test
    fun `connected device records encode NORA then relay master before slave and retain CD shape`() {
        val fixture = NoraPhysicalFixture()
        fixture.reconcile()
        val bytes = CableStateCodec.encode(listOf(fixture.nora, fixture.relay, fixture.cd))
        DataInputStream(ByteArrayInputStream(bytes)).use { input ->
            assertEquals(-1, input.readByte().toInt())
            assertEquals("TileNORA", input.readUTF())
            assertEquals(Vec3I(0, 64, 0), readPosition(input))
            assertEquals(1, input.readByte().toInt())
            assertEquals(Vec3I(2, 64, 0), readPosition(input))

            assertEquals(-1, input.readByte().toInt())
            assertEquals("TileUYK44SatelliteTR", input.readUTF())
            assertEquals(Vec3I(2, 64, 0), readPosition(input))
            assertEquals(1, input.readByte().toInt(), "relay Gray master is serialized first")
            assertEquals(Vec3I(4, 64, 0), readPosition(input))
            assertEquals(0, input.readByte().toInt(), "relay NORA slave follows master")

            assertEquals(-1, input.readByte().toInt())
            assertEquals("TileUYK43_CD", input.readUTF())
            assertEquals(Vec3I(4, 64, 0), readPosition(input))
            repeat(5) { assertEquals(2, input.readByte().toInt()) }
            assertEquals(0, input.readByte().toInt())
            assertEquals(0, input.readByte().toInt())
            assertEquals(-2, input.readByte().toInt())
            assertEquals(0, input.available())
        }
    }

    @Test
    fun `client snapshot restores then empty snapshot clears both links`() {
        val server = NoraPhysicalFixture()
        server.reconcile()
        val connected = CableStateCodec.encode(listOf(server.nora, server.relay, server.cd))
        val client = NoraPhysicalFixture()
        val devices = listOf(client.nora, client.relay, client.cd)
        CableStateCodec.apply(connected, devices, devices.associateBy { it.pos }::get)
        assertSame(client.nora, client.cd.normalTileNora)
        assertTrue(client.cd.normalNoraEnabled)
        assertNotSame(server.nora, client.cd.normalTileNora)

        server.replaceCable(1, mil.usn.asm.cable.CableKind.Gray)
        server.reconcile()
        val disconnected = CableStateCodec.encode(listOf(server.nora, server.relay, server.cd))
        CableStateCodec.apply(disconnected, devices, devices.associateBy { it.pos }::get)
        assertNull(client.cd.normalTileNora)
        assertFalse(client.cd.normalNoraEnabled)
        CableStateCodec.apply(connected, devices, devices.associateBy { it.pos }::get)
        assertSame(client.nora, client.cd.normalTileNora)
        CableStateCodec.apply(byteArrayOf(-2), devices, devices.associateBy { it.pos }::get)
        assertNull(client.cd.normalTileNora)
        assertFalse(client.cd.normalNoraEnabled)
    }

    @Test
    fun `client reset clears an incomplete Packet 96 accumulator`() {
        CableConnectionSyncClient.reset()
        val chunks = CableWireFormat.encode(ByteArray(500) { it.toByte() })
        assertTrue(chunks.size > 1)
        CableConnectionSyncClient.receive(42, chunks.first())
        val accumulator = CableConnectionSyncClient::class.java.getDeclaredField("accumulator")
            .apply { isAccessible = true }.get(CableConnectionSyncClient)
        val pending = ChunkedPacketAccumulator::class.java.getDeclaredField("legacyPending")
            .apply { isAccessible = true }.get(accumulator) as Map<*, *>
        assertEquals(1, pending.size)
        CableConnectionSyncClient.reset()
        assertTrue(pending.isEmpty())
    }

    @Test
    fun `unknown and null-container records skip safely before canonical NORA record`() {
        val nora = TileNORA().apply { xCoord = 0; yCoord = 64; zCoord = 0; uykPort.accept = false }
        val legacy = TileSimpleUYK44().apply { xCoord = 9; yCoord = 64; zCoord = 0 }
        assertNull(legacy.portContainer)
        val bytes = ByteArrayOutputStream().also { output ->
            DataOutputStream(output).use { data ->
                data.writeByte(-1); data.writeUTF("UnknownNora"); writePosition(data, 8, 64, 0)
                data.writeByte(1); writePosition(data, 2, 64, 0); data.writeByte(0)
                data.writeByte(-1); data.writeUTF(legacy.javaClass.simpleName); writePosition(data, 9, 64, 0)
                data.writeByte(2)
                data.writeByte(-1); data.writeUTF("TileNORA"); writePosition(data, 0, 64, 0)
                data.writeByte(3)
                data.writeByte(-2)
            }
        }.toByteArray()
        nora.uykPort.accept = true
        CableStateCodec.apply(bytes, listOf(nora, legacy)) {
            when (it) {
                nora.pos -> nora
                legacy.pos -> legacy
                else -> null
            }
        }
        assertFalse(nora.uykPort.accept)
        assertFalse(nora.uykPort.hasConnection)

        val relay = TileUYK44SatelliteTR()
        assertEquals(listOf(1, 1, 0), relay.portContainer.allPorts().let { listOf(it.first.size, it.second.size, it.third.size) })
    }

    private fun readPosition(input: DataInputStream) = Vec3I(input.readInt(), input.readInt(), input.readInt())
    private fun writePosition(output: DataOutputStream, x: Int, y: Int, z: Int) {
        output.writeInt(x); output.writeInt(y); output.writeInt(z)
    }
}
