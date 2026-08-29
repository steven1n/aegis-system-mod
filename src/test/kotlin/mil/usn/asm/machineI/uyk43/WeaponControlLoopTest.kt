package mil.usn.asm.machineI.uyk43

import io.netty.buffer.Unpooled
import mil.usn.asm.AegisSystemMod
import mil.usn.asm.enums.MissileLaunchSyncAuto
import mil.usn.asm.enums.MissileTypeSM2
import mil.usn.asm.enums.MissileTypeTcTM
import mil.usn.asm.enums.TargetType
import mil.usn.asm.missile.entity.EntityMissile
import mil.usn.asm.network.li.LaunchingItemDataNewMessage
import mil.usn.asm.network.li.LaunchingItemUpdateToCliMessage
import mil.usn.asm.proxy.ASMCommonProxy
import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import mil.usn.asm.radarEntity.server.SingleServerRadarEntityData
import mil.usn.asm.toolStruct.EntityBasicInfo
import mil.usn.asm.toolStruct.launchingitem.GunLIId
import mil.usn.asm.toolStruct.launchingitem.GunLaunchingItem
import mil.usn.asm.toolStruct.launchingitem.MissileId
import mil.usn.asm.toolStruct.launchingitem.MissileLaunchingItem
import mil.usn.asm.toolStruct.launchingitem.MissileTargetEntityServer
import mil.usn.asm.toolStruct.launchingitem.MissileTargetPosition
import mil.usn.asm.toolStruct.launchingitem.MissileUpdateItem
import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.Entity
import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.zip.GZIPOutputStream

class WeaponControlLoopTest {
    @BeforeEach
    fun installCommonProxy() {
        AegisSystemMod.proxy = ASMCommonProxy()
    }

    @Test
    fun `automatic WCS assignment adds each visible enemy once`() {
        val cd = TileUYK43_CD().apply { operatingMode = OperatingMode.FullAuto }
        val wcs = TileUYK43_WCS()
        assertTrue(wcs.cdPort.tryConnectTo(sequenceOf(cd to cd.wcsPort)))
        val access = ServerEntityRadarAccess(cd)
        val enemy = track(access, 41, Ally.Enemy)
        val friend = track(access, 42, Ally.Friend)

        val first = cd.assignAutomaticTargets(listOf(friend, enemy), maxAttempts = 10)
        val duplicate = cd.assignAutomaticTargets(listOf(enemy), maxAttempts = 10)

        assertEquals(1, first.size)
        assertTrue(first.single().isAddedByAuto)
        assertEquals(41, (first.single().target as MissileTargetEntityServer).target.trNo)
        assertTrue(duplicate.isEmpty())
        assertEquals(1, cd.liContainer.listLaunchingItem.size)
    }

    @Test
    fun `automatic assignment requires a physical WCS connection`() {
        val cd = TileUYK43_CD().apply { operatingMode = OperatingMode.FullAuto }
        val access = ServerEntityRadarAccess(cd)

        assertTrue(cd.assignAutomaticTargets(listOf(track(access, 51, Ally.Enemy)), 10).isEmpty())
        assertTrue(cd.liContainer.listLaunchingItem.isEmpty())
    }

    @Test
    fun `packet 18 round trip replaces the client snapshot including TcTM waypoints`() {
        val source = TileUYK43_CD().apply {
            xCoord = 7
            yCoord = 8
            zCoord = 9
        }
        val normal = launchingItem(11, Vec3D(10.0, 64.0, 20.0), MissileTypeSM2).apply {
            targetEntityAllyBuff = Ally.Enemy
            entityMissileId = 301
            isRecommendingFire = true
        }
        val training = launchingItem(12, Vec3D(30.0, 70.0, 40.0), MissileTypeTcTM).apply {
            waypoints = mutableListOf(Vec3D(1.0, 2.0, 3.0), Vec3D(4.0, 5.0, 6.0))
        }
        val buffer = Unpooled.buffer()
        LaunchingItemDataNewMessage(source, listOf(normal, training)).toBytes(buffer)

        val decoded = LaunchingItemDataNewMessage().apply { fromBytes(buffer) }
        val client = TileUYK43_CD()
        decoded.applyTo(client)

        assertEquals(2, decoded.items.size)
        assertEquals(MissileTypeSM2, decoded.items[0].missileType)
        assertEquals(Ally.Enemy, decoded.items[0].targetEntityAllyBuff)
        assertEquals(301, decoded.items[0].entityMissileId)
        assertTrue(decoded.items[0].isRecommendingFire)
        assertEquals(MissileTypeTcTM, decoded.items[1].missileType)
        assertEquals(training.waypoints, decoded.items[1].waypoints)
        assertEquals(setOf(MissileId(11), MissileId(12)), client.liContainer.listLaunchingItem.map { it.missileID }.toSet())
        assertFalse(client.updateLI, "applying an inbound snapshot must not create outbound deltas")
    }

    @Test
    fun `packet 18 rejects oversized and trailing decoded payloads`() {
        val source = TileUYK43_CD()
        val tooMany = List(33) { index ->
            launchingItem(index + 1, Vec3D(index.toDouble(), 64.0, 0.0), MissileTypeSM2)
        }
        assertThrows(IllegalArgumentException::class.java) {
            LaunchingItemDataNewMessage(source, tooMany).toBytes(Unpooled.buffer())
        }

        val compressed = ByteArrayOutputStream().also { bytes ->
            DataOutputStream(GZIPOutputStream(bytes)).use { output ->
                output.writeInt(0)
                output.writeByte(1)
            }
        }.toByteArray()
        val framed = Unpooled.buffer().apply {
            writeInt(0)
            writeInt(0)
            writeInt(0)
            writeBoolean(false)
            writeBytes(compressed)
        }
        assertThrows(IllegalArgumentException::class.java) {
            LaunchingItemDataNewMessage().fromBytes(framed)
        }
    }

    @Test
    fun `packet 19 add update and delete deltas converge client state`() {
        val source = TileUYK43_CD().apply {
            xCoord = 1
            yCoord = 2
            zCoord = 3
        }
        val client = TileUYK43_CD()
        val initial = launchingItem(21, Vec3D(1.0, 64.0, 1.0), MissileTypeSM2)
        roundTripDelta(source, listOf(initial), MissileLaunchSyncAuto.Add).applyTo(client)
        assertEquals(initial.target, client.liContainer.getLaunchingItemByItemId(MissileId(21))?.target)

        val changed = launchingItem(21, Vec3D(99.0, 80.0, -4.0), MissileTypeSM2)
        roundTripDelta(source, listOf(changed), MissileLaunchSyncAuto.Update).applyTo(client)
        assertEquals(changed.target, client.liContainer.getLaunchingItemByItemId(MissileId(21))?.target)

        roundTripDelta(source, listOf(changed), MissileLaunchSyncAuto.Del).applyTo(client)
        assertNull(client.liContainer.getLaunchingItemByItemId(MissileId(21), false))
        assertFalse(client.updateLI)
    }

    @Test
    fun `mid course solver updates aim point and cadence`() {
        val missile = RecordingMissile()
        val update = MissileUpdateItem(Vec3D(100.0, 64.0, 0.0), missile)
        val cd = TileUYK43_CD()

        assertTrue(cd.updateMissileTargetPoint(update))
        assertEquals(Vec3D(100.0, 64.0, 0.0), missile.acceptedTarget)
        assertEquals(missile.acceptedTarget, update.targetPos)
        assertTrue(update.timeToCollision in 1..200)
        assertEquals(0, update.interval)
    }

    @Test
    fun `missile entity that cannot accept WCS guidance is rejected`() {
        val missile = object : EntityMissile by RecordingMissile() {
            override fun acceptGuidanceTarget(target: Vec3D): Boolean = false
        }

        assertFalse(TileUYK43_CD().updateMissileTargetPoint(MissileUpdateItem(Vec3D(40.0, 64.0, 0.0), missile)))
    }

    @Test
    fun `GunLI commands are explicitly disabled while naval gun runtime is absent`() {
        val controller = TileUYK43_CD().gunLI
        val result = controller.submit(
            GunLaunchingItem(GunLIId(1), MissileTargetPosition(Vec3D(1.0, 64.0, 1.0))),
        )

        assertFalse(controller.isEnabled)
        assertInstanceOf(GunLICommandResult.Disabled::class.java, result)
        assertTrue((result as GunLICommandResult.Disabled).reason.contains("TileNavalGun"))
    }

    private fun roundTripDelta(
        source: TileUYK43_CD,
        items: Collection<MissileLaunchingItem>,
        mode: MissileLaunchSyncAuto,
    ): LaunchingItemUpdateToCliMessage {
        val buffer = Unpooled.buffer()
        LaunchingItemUpdateToCliMessage(source, items, mode).toBytes(buffer)
        return LaunchingItemUpdateToCliMessage().apply { fromBytes(buffer) }
    }

    private fun launchingItem(
        id: Int,
        target: Vec3D,
        type: mil.usn.asm.enums.LaunchableMissileType,
    ) = MissileLaunchingItem(MissileId(id), MissileTargetPosition(target), type)

    private fun track(
        access: ServerEntityRadarAccess,
        trackNo: Int,
        ally: Ally,
    ): SingleServerRadarEntityData {
        val info = EntityBasicInfo(trackNo, ally, null)
        return SingleServerRadarEntityData(info, arrayListOf(), FakeEntity(trackNo), access, "track-$trackNo")
    }

    private class FakeEntity(id: Int) : Entity(null) {
        init {
            entityId = id
            setPosition(id.toDouble(), 64.0, 0.0)
        }

        override fun entityInit() = Unit
        override fun readEntityFromNBT(tag: NBTTagCompound) = Unit
        override fun writeEntityToNBT(tag: NBTTagCompound) = Unit
    }

    private open class RecordingMissile : EntityMissile {
        var acceptedTarget: Vec3D? = null
        override val speed: Double = 20.0
        override val acceleration: Double = 0.0
        override val entityAge: Int = 0
        override val missileType = MissileTypeTcTM
        override val targettype: TargetType = TargetType.XYZ
        override val pos: Vec3D = Vec3D(0.0, 64.0, 0.0)

        override fun acceptGuidanceTarget(target: Vec3D): Boolean {
            acceptedTarget = target
            return true
        }
    }
}
