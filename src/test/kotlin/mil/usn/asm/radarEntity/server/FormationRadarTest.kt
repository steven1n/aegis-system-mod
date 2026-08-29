package mil.usn.asm.radarEntity.server

import mil.usn.asm.AegisSystemMod
import mil.usn.asm.proxy.ASMCommonProxy
import mil.usn.asm.radarEntity.Ally
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.toolStruct.EntityBasicInfo
import mil.usn.asm.vector.Vec3I
import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.Entity
import net.minecraft.nbt.NBTTagCompound
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class FormationRadarTest {
    @BeforeTest
    fun prepareGlobals() {
        AegisSystemMod.proxy = ASMCommonProxy()
    }

    @Test
    fun `new nearby track creates formation and merges visible systems`() {
        val era = ServerEntityRadarAccess()
        val first = track(era, 101, 0.0).also {
            it.visibleSystems = setOf(Vec3I(1, 2, 3))
            era.addRadarEntity(it)
        }
        val second = track(era, 102, 4.9).also {
            it.visibleSystems = setOf(Vec3I(4, 5, 6))
            era.addRadarEntity(it)
        }

        second.checkCanInComplex(era, true, era::createComplex)

        val complex = first.registerComplex
        assertSame(complex, second.registerComplex)
        assertEquals(setOf(first, second), complex?.entityList)
        assertEquals(complex?.trNo, first.trAlly.complexTrackNo)
        assertEquals(complex?.trNo, second.trAlly.complexTrackNo)

        complex!!.update(1L, SREDUpdateConfig.default)
        assertEquals(2.45, complex.entityX, 0.000_001)
        assertEquals(setOf(Vec3I(1, 2, 3), Vec3I(4, 5, 6)), complex.visibleSystems)
    }

    @Test
    fun `formation proximity excludes exact five block boundary`() {
        val era = ServerEntityRadarAccess()
        val first = track(era, 201, 0.0).also(era::addRadarEntity)
        val second = track(era, 202, 5.0).also(era::addRadarEntity)

        second.checkCanInComplex(era, true) { error("distance 5 must not create a formation") }

        assertEquals(emptySet(), second.nearEntities)
        assertNull(first.registerComplex)
        assertNull(second.registerComplex)
    }

    @Test
    fun `track add loss and reacquisition keep lifecycle consistent`() {
        val era = ServerEntityRadarAccess()
        val added = mutableListOf<ServerRadarEntityData>()
        val removed = mutableListOf<ServerRadarEntityData>()
        val addSubscription = era.onAddEntity(added::add)
        val removeSubscription = era.onRemoveEntity(removed::add)
        val target = track(era, 250, 2.0)

        era.addRadarEntity(target)
        target.upLost(1L)
        assertEquals(RadarEntityStatus.Found, target.status)
        target.upLost(2L)
        assertEquals(RadarEntityStatus.NotFound, target.status)
        target.update(Vec3D(3.0, 64.0, 0.0), 3L, SREDUpdateConfig.default)
        assertEquals(RadarEntityStatus.Found, target.status)
        era.lostRadarEntityByTrack(target.trNo)

        assertEquals(listOf<ServerRadarEntityData>(target), added)
        assertEquals(listOf<ServerRadarEntityData>(target), removed)
        assertEquals(RadarEntityStatus.Lost, target.status)
        assertNull(era.getEntityDataFromTrack(target.trNo))
        addSubscription.unsubscribe()
        removeSubscription.unsubscribe()
    }

    @Test
    fun `disconnected formation splits into two valid formations`() {
        val era = ServerEntityRadarAccess()
        val tracks = listOf(
            track(era, 301, 0.0),
            track(era, 302, 1.0),
            track(era, 303, 20.0),
            track(era, 304, 21.0),
        ).onEach(era::addRadarEntity)
        tracks[0].nearEntities = setOf(tracks[1])
        tracks[1].nearEntities = setOf(tracks[0])
        tracks[2].nearEntities = setOf(tracks[3])
        tracks[3].nearEntities = setOf(tracks[2])
        val original = era.createComplex(tracks)

        original.checkIsSpited(era::createComplex)

        assertEquals(2, era.listRMED.size)
        assertEquals(listOf(2, 2), era.listRMED.map { it.entityList.size }.sorted())
        assertSame(tracks[0].registerComplex, tracks[1].registerComplex)
        assertSame(tracks[2].registerComplex, tracks[3].registerComplex)
    }

    private fun track(era: ServerEntityRadarAccess, trackNo: Int, x: Double): SingleServerRadarEntityData {
        val entity = FakeEntity(trackNo, x)
        val info = EntityBasicInfo(trackNo, Ally.Unknown, null)
        return SingleServerRadarEntityData(info, arrayListOf(), entity, era, "fake-$trackNo")
    }

    private class FakeEntity(id: Int, x: Double) : Entity(null) {
        init {
            entityId = id
            setPosition(x, 64.0, 0.0)
            height = 2.0f
        }

        override fun entityInit() = Unit
        override fun readEntityFromNBT(tag: NBTTagCompound) = Unit
        override fun writeEntityToNBT(tag: NBTTagCompound) = Unit
    }
}
