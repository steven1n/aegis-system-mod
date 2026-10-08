package mil.usn.asm.datalink

import cpw.mods.fml.relauncher.Side
import mil.usn.asm.TickEventManager
import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableKind
import mil.usn.asm.cable.Connection
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.TileCable
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.machineI.uyk43.TileUYK43_LINK
import mil.usn.asm.machineI.uyk43.TileUYK43_WCS
import mil.usn.asm.machineI.uyk43.UYK43Type
import mil.usn.asm.machineI.uyk44.TileUYK44DataLINK11
import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.machineO.usc42.TileUSC42
import mil.usn.asm.radarEntity.recording.RadarDataRecorder
import mil.usn.asm.radarEntity.RadarEntityStatus
import mil.usn.asm.radarEntity.client.SingleClientRadarEntityData
import mil.usn.asm.toolStruct.launchingitem.MissileId
import mil.usn.asm.toolStruct.launchingitem.MissileLaunchingItem
import mil.usn.asm.toolStruct.launchingitem.MissileTargetEntityClient
import mil.usn.asm.toolStruct.launchingitem.MissileUpdateItem
import mil.usn.asm.vector.Vec3D
import java.util.UUID
import mil.usn.asm.vector.Vec3I
import net.minecraft.nbt.NBTTagCompound
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class Link11StateTest {
    @AfterEach fun cleanup() {
        Link11.init()
        TickEventManager.resetCableTickUpdate(false)
        TickEventManager.resetCableTickUpdate(true)
    }

    private data class Chain(val cd: TileUYK43_CD, val link: TileUYK43_LINK,
                             val bridge: TileUYK44DataLINK11, val usc: TileUSC42)

    private class Fixture(val world: UYQTestWorld = UYQTestWorld()) {
        val parts = TickEventManager.SidedParts(Side.SERVER)

        /** Full installed White/Gray Cable chain, as in the accepted local USC path. */
        fun cabled(x: Int, kinds: List<CableKind> = listOf(CableKind.Gray, CableKind.Gray, CableKind.White)): Chain {
            val chain = Chain(TileUYK43_CD(), TileUYK43_LINK(), TileUYK44DataLINK11(), TileUSC42())
            listOf(chain.cd, chain.link, chain.bridge, chain.usc).forEachIndexed { i, tile ->
                world.install(x + i * 2, 64, 0, tile)
                if (tile is TileUYK43_CD) tile.markLink11Dirty = {}
                if (tile !== chain.bridge) tile.tryInitEntity()
                parts.registerCableTickUpdate(tile as CableDevice)
            }
            kinds.forEachIndexed { i, kind ->
                val cx = x + i * 2 + 1
                val cable = TileCable(Vec3I(cx, 64, 0), kind)
                world.install(cx, 64, 0, cable)
                parts.registerCable(cable)
            }
            return chain
        }

        /** Headless manual reciprocal-port fixture for bounds; only cabled() proves physical routing. */
        fun direct(x: Int): Chain {
            val chain = Chain(TileUYK43_CD(), TileUYK43_LINK(), TileUYK44DataLINK11(), TileUSC42())
            listOf(chain.cd, chain.link, chain.bridge, chain.usc).forEachIndexed { i, tile ->
                world.install(x + i * 2, 64, 0, tile)
                if (tile is TileUYK43_CD) tile.markLink11Dirty = {}
                if (tile !== chain.bridge) tile.tryInitEntity()
            }
            Connection(chain.cd.linkPort, chain.link.cdPort, SignalKind.Gray)
            Connection(chain.bridge.uyk43Port, chain.link.uyk44Port, SignalKind.Gray)
            Connection(chain.usc.uykPort, chain.bridge.usc42Port, SignalKind.White)
            chain.usc.power = true
            TickEventManager.resetCableTickUpdate(false)
            return chain
        }

        fun empty(x: Int): Chain {
            val chain = Chain(TileUYK43_CD(), TileUYK43_LINK(), TileUYK44DataLINK11(), TileUSC42())
            listOf(chain.cd, chain.link, chain.bridge, chain.usc).forEachIndexed { i, tile ->
                world.install(x + i * 2, 64, 0, tile)
                if (tile is TileUYK43_CD) tile.markLink11Dirty = {}
                if (tile !== chain.bridge) tile.tryInitEntity()
            }
            TickEventManager.resetCableTickUpdate(false)
            return chain
        }

        fun reconcile() {
            parts.setUpdate()
            parts.updateCable()
            TickEventManager.resetCableTickUpdate(false)
        }
    }

    @Test fun `two physical chains share one access and atomic failures preserve old membership`() {
        val f = Fixture()
        val master = f.cabled(0)
        val follower = f.cabled(20, listOf(CableKind.Black, CableKind.Black, CableKind.Black))
        f.reconcile()
        assertSame(master.link, master.cd.linkPort.connection?.slaveTile)
        assertSame(master.bridge, master.link.uyk44Port.masterTile)
        assertSame(master.usc, master.bridge.usc42Port.masterTile)
        assertSame(follower.usc, follower.bridge.usc42Port.masterTile)
        master.usc.power = true
        follower.usc.power = true
        assertEquals(Link11.Result.APPLIED, Link11.process(master.cd, Link11Mode.Open, 17))
        assertEquals(Link11.Result.APPLIED, Link11.process(follower.cd, Link11Mode.Join, 17))
        val shared = master.cd.erAccess
        assertSame(shared, follower.cd.erAccess)
        assertEquals(2, Link11.channel(master.cd)?.participatedSize)

        assertEquals(Link11.Result.APPLIED, Link11.process(follower.cd, Link11Mode.Join, 17))
        assertEquals(2, Link11.channel(master.cd)?.participatedSize)
        assertEquals(Link11.Result.DENIED, Link11.process(master.cd, Link11Mode.Join, 17),
            "self-follow must not remove the channel being joined")
        assertEquals(Link11Mode.Open to 17, Link11.effective(master.cd))
        assertEquals(Link11.Result.DENIED, Link11.process(follower.cd, Link11Mode.Open, 17))
        assertSame(shared, follower.cd.erAccess)
        assertEquals(Link11.Result.NOTHING, Link11.process(follower.cd, Link11Mode.Join, 0))
        assertSame(shared, follower.cd.erAccess)

        assertEquals(Link11.Result.APPLIED, Link11.process(follower.cd, Link11Mode.Single, 0))
        assertNotSame(shared, follower.cd.erAccess)
        assertEquals(Link11Mode.Single to 0, Link11.effective(follower.cd))
        assertEquals(1, Link11.channel(master.cd)?.participatedSize)
        assertEquals(Link11.Result.APPLIED, Link11.process(master.cd, Link11Mode.Single, 0))
        assertEquals(Link11Mode.Single to 0, Link11.effective(master.cd))
    }

    @Test fun `saved Join waits without fake effective state and promotes only after real master`() {
        val f = Fixture()
        val follower = f.direct(20)
        val saved = NBTTagCompound().apply {
            setInteger("x", follower.cd.xCoord)
            setInteger("y", follower.cd.yCoord)
            setInteger("z", follower.cd.zCoord)
            setInteger("NetMode", Link11Mode.Join.ordinal)
            setInteger("NetChannelNum", 93)
        }
        follower.cd.readFromNBT(saved)
        assertEquals(Link11Mode.Join, follower.cd.link11mode)
        assertEquals(Link11Mode.Single to 0, Link11.effective(follower.cd))
        Link11.reconcile(follower.cd)
        assertEquals(Link11Mode.Single to 0, Link11.effective(follower.cd))
        val pendingSave = NBTTagCompound()
        net.minecraft.tileentity.TileEntity.addMapping(TileUYK43_CD::class.java, "test:Link11CD")
        follower.cd.writeToNBT(pendingSave)
        assertEquals(Link11Mode.Join.ordinal, pendingSave.getInteger("NetMode"))
        assertEquals(93, pendingSave.getInteger("NetChannelNum"))

        val master = f.direct(0)
        assertEquals(Link11.Result.APPLIED, Link11.process(master.cd, Link11Mode.Open, 93))
        assertEquals(Link11Mode.Join to 93, Link11.effective(follower.cd))
        assertSame(master.cd.erAccess, follower.cd.erAccess)
        follower.usc.power = false
        Link11.reconcile(follower.cd)
        assertEquals(Link11Mode.Single to 0, Link11.effective(follower.cd))
        assertNotSame(master.cd.erAccess, follower.cd.erAccess)
    }

    @Test fun `dirty topology defers restore and producer without retiring channel membership`() {
        val f = Fixture()
        val follower = f.cabled(20)
        val unrelated = TileCable(Vec3I(600, 64, 0), CableKind.Gray)
        f.world.install(600, 64, 0, unrelated)
        TickEventManager.registerCable(unrelated)
        val saved = NBTTagCompound().apply {
            setInteger("x", follower.cd.xCoord)
            setInteger("y", follower.cd.yCoord)
            setInteger("z", follower.cd.zCoord)
            setInteger("NetMode", Link11Mode.Join.ordinal)
            setInteger("NetChannelNum", 93)
        }
        follower.cd.readFromNBT(saved)

        // Tile/NBT arrival can precede the first coalesced Cable registration cycle.
        Link11.reconcile(follower.cd)
        assertEquals(Link11Mode.Join to 93, follower.cd.pendingLink11Restore)
        assertEquals(Link11Mode.Single to 0, Link11.effective(follower.cd))

        follower.usc.power = true
        f.reconcile()
        Link11.reconcile(follower.cd)
        assertEquals(Link11Mode.Join to 93, follower.cd.pendingLink11Restore,
            "eligible missing master remains a persisted bounded wait")
        assertEquals(Link11Mode.Single to 0, Link11.effective(follower.cd))

        val master = f.cabled(0)
        f.reconcile()
        master.usc.power = true
        assertEquals(Link11.Result.APPLIED, Link11.process(master.cd, Link11Mode.Open, 93))
        assertNull(follower.cd.pendingLink11Restore)
        assertEquals(Link11Mode.Join to 93, Link11.effective(follower.cd))
        val shared = master.cd.erAccess

        TickEventManager.registerCable(unrelated)
        Link11.reconcile(master.cd)
        assertNull(Link11.participantsForProducer(master.cd))
        assertEquals(Link11Mode.Open to 93, Link11.effective(master.cd))
        assertSame(shared, master.cd.erAccess)

        TickEventManager.resetCableTickUpdate(false)
        Link11.reconcile(master.cd)
        assertSame(shared, master.cd.erAccess)
        assertEquals(Link11Mode.Open to 93, Link11.effective(master.cd))
    }

    @Test fun `same number is world local and strict original squared range rejects beyond boundary`() {
        val near = Fixture()
        val owner = near.direct(0)
        val within = near.direct(47000)
        assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 55))
        assertEquals(Link11.Result.APPLIED, Link11.process(within.cd, Link11Mode.Join, 55),
            "the last whole-block coordinate inside the strict bound remains eligible")

        val far = Fixture()
        val farOwner = far.direct(0)
        val beyond = far.direct(47001)
        assertEquals(Link11.Result.APPLIED, Link11.process(farOwner.cd, Link11Mode.Open, 56))
        assertEquals(Link11.Result.TOO_FAR, Link11.process(beyond.cd, Link11Mode.Join, 56))
        assertEquals(Link11Mode.Single to 0, Link11.effective(beyond.cd))

        val other = Fixture()
        val otherOwner = other.direct(0)
        assertEquals(Link11.Result.APPLIED, Link11.process(otherOwner.cd, Link11Mode.Open, 55))
        assertNotSame(owner.cd.erAccess, otherOwner.cd.erAccess)
        Link11.clearWorld(near.world)
        assertEquals(Link11Mode.Single to 0, Link11.effective(owner.cd))
        assertEquals(Link11Mode.Open to 55, Link11.effective(otherOwner.cd))
    }

    @Test fun `channel and member caps fail atomically on installed routes`() {
        val f = Fixture()
        val masters = (0 until 128).map { i -> f.direct(i * 12) }
        masters.forEachIndexed { i, chain ->
            assertEquals(Link11.Result.APPLIED, Link11.process(chain.cd, Link11Mode.Open, i + 1))
        }
        val overflow = f.direct(2000)
        assertEquals(Link11.Result.DENIED, Link11.process(overflow.cd, Link11Mode.Open, 129))
        assertEquals(Link11Mode.Single to 0, Link11.effective(overflow.cd))
        assertEquals(Link11Mode.Open to 1, Link11.effective(masters[0].cd))

        val members = (0 until 63).map { i -> f.direct(3000 + i * 12) }
        members.forEach { assertEquals(Link11.Result.APPLIED, Link11.process(it.cd, Link11Mode.Join, 1)) }
        assertEquals(64, Link11.channel(masters[0].cd)?.participatedSize)
        val excess = f.direct(4000)
        assertEquals(Link11.Result.DENIED, Link11.process(excess.cd, Link11Mode.Join, 1))
        assertEquals(Link11Mode.Single to 0, Link11.effective(excess.cd))
    }

    @Test fun `pending restore queue accepts at most 256 loaded exact members`() {
        val f = Fixture()
        val restored = (0..256).map { index ->
            val chain = f.direct(index * 8)
            val saved = NBTTagCompound().apply {
                setInteger("x", chain.cd.xCoord)
                setInteger("y", chain.cd.yCoord)
                setInteger("z", chain.cd.zCoord)
                setInteger("NetMode", Link11Mode.Join.ordinal)
                setInteger("NetChannelNum", 303)
            }
            chain.cd.readFromNBT(saved)
            Link11.reconcile(chain.cd)
            chain
        }

        restored.take(256).forEach { chain ->
            assertEquals(Link11Mode.Join to 303, chain.cd.pendingLink11Restore)
            assertEquals(Link11Mode.Single to 0, Link11.effective(chain.cd))
        }
        assertNull(restored.last().cd.pendingLink11Restore, "the 257th restore intent fails closed")
        assertEquals(Link11Mode.Single, restored.last().cd.link11mode)
        assertEquals(Link11Mode.Single to 0, Link11.effective(restored.last().cd))
    }

    @Test fun `nonquiet pending restore is removed without losing its attached recorder`() {
        val f = Fixture()
        val follower = f.direct(20)
        val saved = NBTTagCompound().apply {
            setInteger("x", follower.cd.xCoord)
            setInteger("y", follower.cd.yCoord)
            setInteger("z", follower.cd.zCoord)
            setInteger("NetMode", Link11Mode.Join.ordinal)
            setInteger("NetChannelNum", 818)
        }
        follower.cd.readFromNBT(saved)
        Link11.reconcile(follower.cd)
        assertEquals(Link11Mode.Join to 818, follower.cd.pendingLink11Restore)

        val localAccess = follower.cd.erAccess
        val recorder = RadarDataRecorder()
        localAccess.addRecorder(recorder)
        Link11.reconcile(follower.cd)
        assertNull(follower.cd.pendingLink11Restore)
        assertEquals(Link11Mode.Single to 0, Link11.effective(follower.cd))
        assertSame(localAccess, follower.cd.erAccess)
        assertTrue(localAccess.recorders.contains(recorder), "fail-closed retirement preserves existing recording ownership")

        localAccess.removeRecorder(recorder)
        val master = f.direct(0)
        assertEquals(Link11.Result.APPLIED, Link11.process(master.cd, Link11Mode.Open, 818))
        assertEquals(Link11Mode.Single to 0, Link11.effective(follower.cd),
            "a retired waiting object cannot be promoted after its channel appears")
    }

    @Test fun `chunk retirement removes an eligible persisted Join from the bounded wait list`() {
        val f = Fixture()
        val follower = f.direct(20)
        val saved = NBTTagCompound().apply {
            setInteger("x", follower.cd.xCoord); setInteger("y", follower.cd.yCoord); setInteger("z", follower.cd.zCoord)
            setInteger("NetMode", Link11Mode.Join.ordinal); setInteger("NetChannelNum", 919)
        }
        follower.cd.readFromNBT(saved)
        Link11.reconcile(follower.cd)
        assertEquals(Link11Mode.Join to 919, follower.cd.pendingLink11Restore)
        follower.cd.onChunkUnload()
        assertNull(follower.cd.pendingLink11Restore)
        val master = f.direct(0)
        assertEquals(Link11.Result.APPLIED, Link11.process(master.cd, Link11Mode.Open, 919))
        assertEquals(Link11Mode.Single to 0, Link11.effective(follower.cd), "retired chunk cannot be promoted")
        assertEquals(1, Link11.channel(master.cd)?.participatedSize)
    }

    @Test fun `production quiet gate rejects WCS entity target in-flight missile and recorder`() {
        run {
            val f = Fixture()
            val owner = f.direct(0)
            val joining = f.direct(20)
            val wcs = TileUYK43_WCS()
            f.world.install(-2, 64, 0, wcs)
            Connection(wcs.cdPort, joining.cd.wcsPort, SignalKind.Gray)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 501))
            assertEquals(Link11.Result.DENIED, Link11.process(joining.cd, Link11Mode.Join, 501), "WCS is not eligible")
        }
        run {
            val f = Fixture()
            val owner = f.direct(0)
            val joining = f.direct(20)
            joining.cd.listMissiles[UUID.randomUUID()] = MissileUpdateItem(Vec3D(1.0, 2.0, 3.0))
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 502))
            assertEquals(Link11.Result.DENIED, Link11.process(joining.cd, Link11Mode.Join, 502), "airborne missile state is not eligible")
        }
        run {
            val f = Fixture()
            val owner = f.direct(0)
            val joining = f.direct(20)
            val target = SingleClientRadarEntityData("target", RadarEntityStatus.Found, 1,
                Vec3D(1.0, 2.0, 3.0), Vec3D(1.0, 2.0, 3.0), 0, 9, null)
            joining.cd.liContainer.addLaunchingItem(MissileLaunchingItem(
                MissileId(1), MissileTargetEntityClient(target), null))
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 503))
            assertEquals(Link11.Result.DENIED, Link11.process(joining.cd, Link11Mode.Join, 503), "entity-target intent is not eligible")
        }
        run {
            val f = Fixture()
            val owner = f.direct(0)
            val joining = f.direct(20)
            val recorder = RadarDataRecorder()
            joining.cd.erAccess.addRecorder(recorder)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 504))
            assertEquals(Link11.Result.DENIED, Link11.process(joining.cd, Link11Mode.Join, 504), "attached recording is not eligible")
            joining.cd.erAccess.removeRecorder(recorder)
        }
    }

    @Test fun `producer recheck withdraws newly nonquiet membership before shared scan`() {
        run {
            val f = Fixture(); val owner = f.direct(0); val member = f.direct(20)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 511))
            assertEquals(Link11.Result.APPLIED, Link11.process(member.cd, Link11Mode.Join, 511))
            val wcs = TileUYK43_WCS(); f.world.install(-2, 64, 0, wcs)
            Connection(wcs.cdPort, member.cd.wcsPort, SignalKind.Gray)
            assertEquals(listOf(owner.cd), Link11.participantsForProducer(owner.cd))
            assertEquals(Link11Mode.Single to 0, Link11.effective(member.cd))
        }
        run {
            val f = Fixture(); val owner = f.direct(0); val member = f.direct(20)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 515))
            assertEquals(Link11.Result.APPLIED, Link11.process(member.cd, Link11Mode.Join, 515))
            member.usc.power = false
            assertEquals(listOf(owner.cd), Link11.participantsForProducer(owner.cd),
                "lost required USC power removes the follower before a producer scan")
            assertEquals(Link11Mode.Single to 0, Link11.effective(member.cd))
        }
        run {
            val f = Fixture(); val owner = f.direct(0); val member = f.direct(20)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 516))
            assertEquals(Link11.Result.APPLIED, Link11.process(member.cd, Link11Mode.Join, 516))
            member.link.uyk44Port.disconnect()
            assertEquals(listOf(owner.cd), Link11.participantsForProducer(owner.cd),
                "a disconnected required reciprocal leg removes the follower before a producer scan")
            assertEquals(Link11Mode.Single to 0, Link11.effective(member.cd))
        }
        run {
            val f = Fixture(); val owner = f.direct(0); val member = f.direct(20)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 512))
            assertEquals(Link11.Result.APPLIED, Link11.process(member.cd, Link11Mode.Join, 512))
            member.cd.listMissiles[UUID.randomUUID()] = MissileUpdateItem(Vec3D(1.0, 2.0, 3.0))
            assertEquals(listOf(owner.cd), Link11.participantsForProducer(owner.cd))
            assertEquals(Link11Mode.Single to 0, Link11.effective(member.cd))
        }
        run {
            val f = Fixture(); val owner = f.direct(0); val member = f.direct(20)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 513))
            assertEquals(Link11.Result.APPLIED, Link11.process(member.cd, Link11Mode.Join, 513))
            val target = SingleClientRadarEntityData("target", RadarEntityStatus.Found, 2,
                Vec3D(1.0, 2.0, 3.0), Vec3D(1.0, 2.0, 3.0), 0, 10, null)
            member.cd.liContainer.addLaunchingItem(MissileLaunchingItem(
                MissileId(2), MissileTargetEntityClient(target), null))
            assertEquals(listOf(owner.cd), Link11.participantsForProducer(owner.cd))
            assertEquals(Link11Mode.Single to 0, Link11.effective(member.cd))
        }
        run {
            val f = Fixture(); val owner = f.direct(0); val member = f.direct(20)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 514))
            assertEquals(Link11.Result.APPLIED, Link11.process(member.cd, Link11Mode.Join, 514))
            val shared = owner.cd.erAccess
            val recorder = RadarDataRecorder()
            shared.addRecorder(recorder)
            assertNull(Link11.participantsForProducer(owner.cd), "shared recorder blocks and retires the producer")
            assertEquals(Link11Mode.Single to 0, Link11.effective(owner.cd))
            assertEquals(Link11Mode.Single to 0, Link11.effective(member.cd))
            assertTrue(shared.recorders.contains(recorder), "retirement does not destroy recorder ownership")
            shared.removeRecorder(recorder)
        }
    }

    @Test fun `installed tile invalidation chunk unload mode None replacement and server reset retire membership`() {
        run {
            val f = Fixture()
            val owner = f.direct(0)
            val member = f.direct(20)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 601))
            assertEquals(Link11.Result.APPLIED, Link11.process(member.cd, Link11Mode.Join, 601))
            val replacement = TileUYK43_CD()
            f.world.install(member.cd.xCoord, member.cd.yCoord, member.cd.zCoord, replacement)
            assertEquals(Link11Mode.Single to 0, Link11.effective(member.cd))
            assertEquals(Link11Mode.Single to 0, Link11.effective(replacement))
            assertEquals(1, Link11.channel(owner.cd)?.participatedSize)
        }
        run {
            val f = Fixture()
            val owner = f.direct(0)
            val member = f.direct(20)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 602))
            assertEquals(Link11.Result.APPLIED, Link11.process(member.cd, Link11Mode.Join, 602))
            member.cd.onChunkUnload()
            assertEquals(1, Link11.channel(owner.cd)?.participatedSize)
            assertEquals(Link11Mode.Single to 0, Link11.effective(member.cd))
        }
        run {
            val f = Fixture()
            val owner = f.direct(0)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 603))
            owner.cd.mode = UYK43Type.None
            assertNull(Link11.channel(owner.cd), "mode replacement invalidates the exact CD tile")
            assertEquals(Link11Mode.Single to 0, Link11.effective(owner.cd))
            assertTrue(f.world.getTileEntity(owner.cd.xCoord, owner.cd.yCoord, owner.cd.zCoord) !== owner.cd)
        }
        run {
            val f = Fixture()
            val owner = f.direct(0)
            val member = f.direct(20)
            assertEquals(Link11.Result.APPLIED, Link11.process(owner.cd, Link11Mode.Open, 604))
            assertEquals(Link11.Result.APPLIED, Link11.process(member.cd, Link11Mode.Join, 604))
            Link11.init()
            assertEquals(Link11Mode.Single to 0, Link11.effective(owner.cd))
            assertEquals(Link11Mode.Single to 0, Link11.effective(member.cd))
            assertNotSame(owner.cd.erAccess, member.cd.erAccess)
        }
    }

    @Test fun `raw Open restore waits for route and collisions or invalid values fail closed`() {
        fun saved(cd: TileUYK43_CD, mode: Int, number: Int) = NBTTagCompound().apply {
            setInteger("x", cd.xCoord); setInteger("y", cd.yCoord); setInteger("z", cd.zCoord)
            setInteger("NetMode", mode); setInteger("NetChannelNum", number)
        }
        val f = Fixture()
        val delayed = f.empty(0)
        val openNbt = saved(delayed.cd, Link11Mode.Open.ordinal, 811)
        delayed.cd.readFromNBT(openNbt)
        assertEquals(Link11Mode.Open to 811, delayed.cd.pendingLink11Restore)
        assertEquals(Link11Mode.Single to 0, Link11.effective(delayed.cd))
        Link11.reconcile(delayed.cd)
        assertEquals(Link11Mode.Open to 811, delayed.cd.pendingLink11Restore, "missing exact route defers raw Open intent")
        Connection(delayed.cd.linkPort, delayed.link.cdPort, SignalKind.Gray)
        Connection(delayed.bridge.uyk43Port, delayed.link.uyk44Port, SignalKind.Gray)
        Connection(delayed.usc.uykPort, delayed.bridge.usc42Port, SignalKind.White)
        delayed.usc.power = true
        Link11.reconcile(delayed.cd)
        assertNull(delayed.cd.pendingLink11Restore)
        assertEquals(Link11Mode.Open to 811, Link11.effective(delayed.cd))

        val collision = f.direct(20)
        collision.cd.readFromNBT(saved(collision.cd, Link11Mode.Open.ordinal, 811))
        Link11.reconcile(collision.cd)
        assertEquals(Link11Mode.Single, collision.cd.link11mode, "duplicate restored master never overwrites the channel")
        val malformed = f.direct(40)
        malformed.cd.readFromNBT(saved(malformed.cd, 99, 811))
        assertEquals(Link11Mode.Single to 0, Link11.effective(malformed.cd))
        assertNull(malformed.cd.pendingLink11Restore)
        assertEquals(0, malformed.cd.link11ChannelNum, "invalid mode pair normalizes to the safe Single/0 representation")
        val singleWithChannel = f.direct(50)
        singleWithChannel.cd.readFromNBT(saved(singleWithChannel.cd, Link11Mode.Single.ordinal, 811))
        assertEquals(Link11Mode.Single, singleWithChannel.cd.link11mode)
        assertEquals(0, singleWithChannel.cd.link11ChannelNum, "Single cannot retain a stale channel number")
        val invalidOpenNumber = f.direct(60)
        invalidOpenNumber.cd.readFromNBT(saved(invalidOpenNumber.cd, Link11Mode.Open.ordinal, 0))
        Link11.reconcile(invalidOpenNumber.cd)
        assertEquals(Link11Mode.Single, invalidOpenNumber.cd.link11mode)
        assertEquals(Link11Mode.Open to 811, Link11.effective(delayed.cd))
    }
}
