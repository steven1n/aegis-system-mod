package mil.usn.asm.machineI.uyk43

import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess
import mil.usn.asm.enums.RadarType
import mil.usn.asm.datalink.Link11Mode
import mil.usn.asm.enums.ActsMode
import mil.usn.asm.machineI.uyk44.TileUYK44SurfaceRadar
import mil.usn.asm.network.tileSync.UYKModeSetMessage
import mil.usn.asm.radar.ops20.TileOPS20
import mil.usn.asm.toolStruct.launchingitem.MissileId
import mil.usn.asm.toolStruct.launchingitem.MissileLaunchingItem
import mil.usn.asm.toolStruct.launchingitem.MissileTargetPosition
import mil.usn.asm.toolStruct.launchingitem.MissileUpdateItem
import mil.usn.asm.vector.Vec3D
import mil.usn.asm.vector.Vec3I
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.tileentity.TileEntity
import io.netty.buffer.Unpooled
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

class UYK43Test {
    @Test
    fun `every mode creates its concrete terminal type`() {
        val expected = mapOf(
            UYK43Type.None to TileUYK43::class.java,
            UYK43Type.ADS to TileUYK43_ADS::class.java,
            UYK43Type.CD to TileUYK43_CD::class.java,
            UYK43Type.SPY1 to TileUYK43_SPY1D::class.java,
            UYK43Type.WCS to TileUYK43_WCS::class.java,
            UYK43Type.LINK to TileUYK43_LINK::class.java,
            UYK43Type.GunFCS to TileUYK43_GunFCS::class.java,
            UYK43Type.BMD to TileUYK43_BMD::class.java,
            UYK43Type.ACTS to TileUYK43_ACTS::class.java,
        )

        expected.forEach { (mode, type) ->
            val tile = mode.createTE()
            assertInstanceOf(type, tile)
            assertEquals(mode, tile.mode)
        }
    }

    @Test
    fun `mode NBT restore preserves the terminal mode`() {
        UYK43Type.values().forEach { mode ->
            val encoded = NBTTagCompound().apply { setInteger("mode", mode.ordinal) }

            val decoded = mode.createTE()
            decoded.readFromNBT(encoded)
            assertEquals(mode, decoded.mode)
        }
    }

    @Test
    fun `legacy base tile NBT materializes the selected concrete subtype`() {
        val encoded = NBTTagCompound().apply {
            setInteger("x", 14)
            setInteger("y", 65)
            setInteger("z", -22)
            setInteger("mode", UYK43Type.CD.ordinal)
        }
        val legacyBase = TileUYK43()

        legacyBase.readFromNBT(encoded)
        val restored = legacyBase.createPendingModeReplacement()

        assertInstanceOf(TileUYK43_CD::class.java, restored)
        assertEquals(UYK43Type.CD, restored?.mode)
        assertEquals(Vec3I(14, 65, -22), restored?.pos)
    }

    @Test
    fun `mode packet round trip preserves coordinates and mode`() {
        UYK43Type.values().forEach { mode ->
            val tile = mode.createTE().apply {
                xCoord = 17
                yCoord = 64
                zCoord = -29
            }
            val encoded = Unpooled.buffer()
            UYKModeSetMessage(tile, mode).toBytes(encoded)

            val decoded = UYKModeSetMessage().apply { fromBytes(encoded) }

            assertEquals(Vec3I(17, 64, -29), decoded.pos)
            assertEquals(mode, decoded.mode)
        }
    }

    @Test
    fun `invalid NBT mode falls back to None`() {
        val encoded = NBTTagCompound().apply { setInteger("mode", Int.MAX_VALUE) }
        val tile = TileUYK43()

        tile.readFromNBT(encoded)

        assertEquals(UYK43Type.None, tile.mode)
    }

    @Test
    fun `CD radar access binds the installed tile coordinates`() {
        val cd = TileUYK43_CD().apply {
            xCoord = 123
            yCoord = 45
            zCoord = -678
        }

        val access = ServerEntityRadarAccess(cd)

        assertEquals(Vec3I(123, 45, -678), access.radarSearchPosition)
        assertEquals(cd, access.tileCD)
    }

    @Test
    fun `CD first initialization refreshes radar access after coordinates exist`() {
        val cd = TileUYK43_CD().apply {
            xCoord = -31
            yCoord = 70
            zCoord = 4096
        }

        cd.initEntity()

        assertEquals(Vec3I(-31, 70, 4096), cd.erAccess.radarSearchPosition)
        assertEquals(cd, cd.erAccess.tileCD)
    }

    @Test
    fun `WCS master connects to the CD slave port`() {
        val cd = TileUYK43_CD()
        val wcs = TileUYK43_WCS()

        assertTrue(wcs.cdPort.tryConnectTo(sequenceOf(cd to cd.wcsPort)))
        assertSame(wcs, cd.wcsPort.masterTile)
        assertSame(cd, wcs.cdPort.connection?.slaveTile)
    }

    @Test
    fun `surface radar chain contributes the physical powered antenna`() {
        val radar = TileOPS20()
        val terminal = TileUYK44SurfaceRadar()
        val cd = TileUYK43_CD()
        radar.power = false

        assertTrue(radar.uykPort.tryConnectTo(sequenceOf(terminal to terminal.surfaceRadarPort)))
        assertTrue(terminal.cdPort.tryConnectTo(sequenceOf(cd to cd.surfaceRadarPorts.availablePort())))
        assertFalse(cd.getThisRadarEnabled(), "an unpowered antenna must not enable the radar system")

        radar.power = true
        val info = cd.getRadarSysteminfo()

        assertTrue(cd.getThisRadarEnabled())
        assertEquals(listOf(radar), info.radarAntennas)
        assertSame(cd, info.tileCD)
        assertSame(cd, info.iff)
        assertEquals(RadarType.OPS20, info.radarType)
        assertEquals(48, info.searchLength)
    }

    @Test
    fun `launching item container keys by real missile id and marks sync dirty`() {
        val cd = TileUYK43_CD()
        val first = MissileLaunchingItem(MissileId(11), MissileTargetPosition(Vec3D(1.0, 2.0, 3.0)), null)
        val second = MissileLaunchingItem(MissileId(22), MissileTargetPosition(Vec3D(4.0, 5.0, 6.0)), null)

        assertTrue(cd.liContainer.addLaunchingItem(first))
        assertTrue(cd.liContainer.addLaunchingItem(second))

        assertSame(first, cd.liContainer.getLaunchingItemByItemId(MissileId(11)))
        assertSame(second, cd.liContainer.getLaunchingItemByItemId(MissileId(22)))
        assertTrue(cd.updateLI)
        assertEquals(listOf(first, second), cd.addLLI)
    }

    @Test
    fun `missing missile is removed by its stored UUID rather than a random UUID`() {
        val cd = TileUYK43_CD()
        val storedId = UUID.fromString("52e17b42-91d1-47a9-8e6f-0e23eeb2cf89")
        cd.listMissiles[storedId] = MissileUpdateItem(Vec3D(1.0, 2.0, 3.0), null)

        val removed = cd.pruneInactiveMissiles()

        assertEquals(setOf(storedId), removed)
        assertTrue(cd.listMissiles.isEmpty())
    }

    @Test
    fun `CD business phase leaves Link11 when its terminal is disconnected`() {
        val cd = TileUYK43_CD().apply {
            link11mode = Link11Mode.Open
            link11ChannelNum = 9
        }

        cd.doSomethingPhase()

        assertEquals(Link11Mode.Single, cd.link11mode)
        assertEquals(0, cd.link11ChannelNum)
    }

    @Test
    fun `CD NBT round trip preserves operating and data link state`() {
        TileEntity.addMapping(TileUYK43_CD::class.java, "test:TileUYK43_CD")
        val source = TileUYK43_CD().apply {
            operatingMode = OperatingMode.FullAuto
            link11mode = Link11Mode.Open
            link11ChannelNum = 37
            actsMode = ActsMode.ACTS
        }
        val encoded = NBTTagCompound()
        source.writeToNBT(encoded)

        val restored = TileUYK43_CD()
        restored.readFromNBT(encoded)

        assertEquals(OperatingMode.FullAuto, restored.operatingMode)
        assertEquals(Link11Mode.Open, restored.link11mode)
        assertEquals(37, restored.link11ChannelNum)
        assertEquals(ActsMode.ACTS, restored.actsMode)
    }

    @Test
    fun `CD invalid NBT state uses safe defaults`() {
        val encoded = NBTTagCompound().apply {
            setInteger("NetMode", Int.MAX_VALUE)
            setInteger("NetChannelNum", -9)
            setInteger("operatingMode", Int.MAX_VALUE)
            setInteger("actsMode", Int.MAX_VALUE)
        }
        val restored = TileUYK43_CD()

        restored.readFromNBT(encoded)

        assertEquals(OperatingMode.HalfAuto, restored.operatingMode)
        assertEquals(Link11Mode.Single, restored.link11mode)
        assertEquals(0, restored.link11ChannelNum)
        assertEquals(ActsMode.Normal, restored.actsMode)
    }
}
