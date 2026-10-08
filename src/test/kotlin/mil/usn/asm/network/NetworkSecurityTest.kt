package mil.usn.asm.network

import io.netty.buffer.Unpooled
import mil.usn.asm.enums.PowerCategory
import mil.usn.asm.machineI.uyk43.TileUYK43
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyk44.TileSimpleUYK44
import mil.usn.asm.machineI.uyk44.UYK44Type
import mil.usn.asm.network.radar.RadarDataNewMessage
import mil.usn.asm.network.tileSync.CableConnectionDataPacketMessage
import mil.usn.asm.network.tileSync.LSDOperationMessage
import mil.usn.asm.network.tileSync.PowerMessage
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.network.tileSync.UYK44ModeSetMessage
import mil.usn.asm.network.tileSync.UYKModeSetMessage
import mil.usn.asm.radar.lsd.TileLSD
import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import mil.usn.asm.vector.Vec3I
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPOutputStream
import net.minecraft.tileentity.TileEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NetworkSecurityTest {
    private class PowerTile : TileEntity(), IPowerControlledByUser {
        override var power: Boolean = false
        override val powerCategory: PowerCategory = PowerCategory.Radar
        override val powerName: String = "test"
    }

    @Test
    fun `server policy manifest covers every current C2S discriminator`() {
        assertEquals(
            setOf(49, 69, 71, 72, 73, 74, 80, 83, 98, 99, 100),
            ServerPacketPolicies.active.map(ServerPacketPolicy::discriminator).toSet(),
        )
        assertTrue(ServerPacketPolicies.active.all(ServerPacketPolicy::dispatchedToMainThread))
        assertEquals(
            setOf(49, 69, 73, 74, 80, 98),
            ServerPacketPolicies.active
                .filter { it.access == ServerPacketAccess.TILE_MUTATION }
                .map(ServerPacketPolicy::discriminator)
                .toSet(),
        )
    }

    @Test
    fun `every registered handler declares direction and main-thread dispatch`() {
        val root = File(System.getProperty("user.dir"), "src/main/kotlin/mil/usn/asm/network")
        val handlers = root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .map { it to it.readText() }
            .filter { (_, source) -> "override fun onMessage" in source }
            .toList()

        assertTrue(handlers.isNotEmpty())
        handlers.forEach { (file, source) ->
            assertTrue("ctx.side" in source, "${file.name} does not explicitly validate packet direction")
            assertTrue(
                "TickEventManager.onServerTick" in source || "TickEventManager.onClientTick" in source,
                "${file.name} does not dispatch state access to a tick queue",
            )
        }

        val packetRegistry = File(root, "PacketHandlerASM.kt").readText()
        assertEquals(
            ServerPacketPolicies.active.size,
            Regex("PacketId\\.[A-Z0-9_]+, Side\\.SERVER").findAll(packetRegistry).count(),
            "every C2S registration must have a ServerPacketPolicy",
        )
    }

    @Test
    fun `tile reach is measured from the target block center`() {
        val pos = Vec3I(10, 20, 30)
        assertEquals(0.0, ServerPacketGuard.distanceSquaredToBlockCenter(10.5, 20.5, 30.5, pos))
        assertEquals(64.0, ServerPacketGuard.distanceSquaredToBlockCenter(18.5, 20.5, 30.5, pos))
        assertTrue(
            ServerPacketGuard.distanceSquaredToBlockCenter(18.5, 20.5, 30.5, pos) <=
                ServerPacketGuard.MAX_TILE_DISTANCE_SQUARED,
        )
        assertFalse(
            ServerPacketGuard.distanceSquaredToBlockCenter(18.51, 20.5, 30.5, pos) <=
                ServerPacketGuard.MAX_TILE_DISTANCE_SQUARED,
        )
    }

    @Test
    fun `global request limiter rejects bursts and accepts later ticks or clock resets`() {
        val limiter = TickRateLimiter<String>(40)
        assertTrue(limiter.tryAcquire("player", 100))
        assertFalse(limiter.tryAcquire("player", 139))
        assertTrue(limiter.tryAcquire("player", 140))
        assertTrue(limiter.tryAcquire("other", 140))
        assertTrue(limiter.tryAcquire("player", 2), "world time reset must not lock a player out")
    }

    @Test
    fun `recording names cannot escape the save directory`() {
        assertTrue(isSafeRecordingName("record-at-2026-08-29_12.34.56"))
        assertFalse(isSafeRecordingName("../level"))
        assertFalse(isSafeRecordingName("folder/name"))
        assertFalse(isSafeRecordingName("folder\\name"))
        assertFalse(isSafeRecordingName("\u0000"))

        assertFailsWith<IllegalArgumentException> {
            LSDOperationMessage.recordedRadar(TileLSD(), "../level")
        }
        assertFailsWith<IllegalArgumentException> {
            LSDOperationMessage.speed(TileLSD(), NetworkPayloadLimits.MAX_LSD_PLAYBACK_SPEED + 1)
        }
    }

    @Test
    fun `LSD operations reject oversized and trailing payloads`() {
        val oversized = Unpooled.buffer()
            .writeInt(0).writeInt(0).writeInt(0).writeBoolean(false)
            .writeZero(NetworkPayloadLimits.MAX_LSD_OPERATION_PAYLOAD_BYTES + 1)
        assertFailsWith<IllegalArgumentException> {
            LSDOperationMessage().fromBytes(oversized)
        }

        val trailing = Unpooled.buffer()
            .writeInt(0).writeInt(0).writeInt(0).writeBoolean(false)
            .writeByte(0)
            .writeByte(99)
        assertFailsWith<IllegalArgumentException> {
            LSDOperationMessage().fromBytes(trailing)
        }
    }

    @Test
    fun `tile packets reject trailing data and invalid enum ordinals stay safe`() {
        val uyk43 = TileUYK43()
        val encoded = Unpooled.buffer()
        UYKModeSetMessage(uyk43, UYK43Type.CD).toBytes(encoded)
        encoded.writeByte(0x55)
        assertFailsWith<IllegalArgumentException> { UYKModeSetMessage().fromBytes(encoded) }

        val invalid44 = Unpooled.buffer()
        UYK44ModeSetMessage(TileSimpleUYK44(), UYK44Type.None).toBytes(invalid44)
        invalid44.setInt(invalid44.writerIndex() - 4, Int.MAX_VALUE)
        val decoded44 = UYK44ModeSetMessage()
        decoded44.fromBytes(invalid44)
        assertEquals(UYK44Type.None, decoded44.mode)
    }

    @Test
    fun `power request and response use bounded tile wire framing`() {
        val tile = PowerTile()
        val powerBuffer = Unpooled.buffer()
        PowerMessage(tile, true).toBytes(powerBuffer)
        val decodedPower = PowerMessage()
        decodedPower.fromBytes(powerBuffer)
        assertTrue(decodedPower.power)

        val requestBuffer = Unpooled.buffer()
        RPowerMessage(tile).toBytes(requestBuffer)
        RPowerMessage().fromBytes(requestBuffer)

        val trailingRequest = Unpooled.buffer()
        RPowerMessage(tile).toBytes(trailingRequest)
        trailingRequest.writeByte(1)
        assertFailsWith<IllegalArgumentException> { RPowerMessage().fromBytes(trailingRequest) }
    }

    @Test
    fun `cable chunks and gzip expansion are bounded`() {
        val oversizedChunk = Unpooled.buffer()
            .writeInt(1)
            .writeZero(NetworkPayloadLimits.CABLE_CHUNK_BYTES + 1)
        assertFailsWith<IllegalArgumentException> {
            CableConnectionDataPacketMessage().fromBytes(oversizedChunk)
        }

        val compressed = ByteArrayOutputStream().also { output ->
            GZIPOutputStream(output).use { it.write(ByteArray(129)) }
        }.toByteArray()
        assertFailsWith<IllegalArgumentException> {
            Unpooled.wrappedBuffer(compressed).readBoundedGzip(maxExpandedBytes = 128)
        }
    }

    @Test
    fun `radar decoder rejects negative collection sizes`() {
        val compressed = ByteArrayOutputStream().also { output ->
            DataOutputStream(GZIPOutputStream(output)).use { it.writeInt(-1) }
        }.toByteArray()
        assertFailsWith<IllegalArgumentException> {
            RadarDataNewMessage().fromBytes(Unpooled.wrappedBuffer(compressed))
        }
    }

    @Test
    fun `weak radar access registry accepts concurrent construction`() {
        val executor = Executors.newFixedThreadPool(6)
        try {
            repeat(300) { executor.submit { ServerEntityRadarAccess() } }
        } finally {
            executor.shutdown()
        }
        assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS))
    }
}
