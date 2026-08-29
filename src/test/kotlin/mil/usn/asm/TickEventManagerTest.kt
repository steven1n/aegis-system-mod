package mil.usn.asm

import cpw.mods.fml.common.gameevent.TickEvent
import cpw.mods.fml.relauncher.Side
import mil.usn.asm.cable.ICableUpdateTile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TickEventManagerTest {
    private class RecordingTile(
        private val name: String,
        private val events: MutableList<String>,
    ) : ICableUpdateTile {
        override fun doResetPhase() {
            events += "reset-$name"
        }

        override fun doConnectPhase() {
            events += "connect-$name"
        }

        override fun doSomethingPhase() {
            events += "business-$name"
        }
    }

    @Test
    fun `server update keeps global reset connect business phase barriers`() {
        val events = mutableListOf<String>()
        val parts = TickEventManager.SidedParts(Side.SERVER) { true }
        parts.registerCableTickUpdate(RecordingTile("a", events))
        parts.registerCableTickUpdate(RecordingTile("b", events))

        parts.onSidedTick(TickEvent.Phase.END)

        assertEquals(
            listOf("reset-a", "reset-b", "connect-a", "connect-b", "business-a", "business-b"),
            events,
        )
        assertEquals(1, parts.bCheck)
        assertFalse(parts.needUpdate)
    }

    @Test
    fun `server topology cycle is coalesced until marked dirty again`() {
        val events = mutableListOf<String>()
        val parts = TickEventManager.SidedParts(Side.SERVER) { true }
        parts.registerCableTickUpdate(RecordingTile("a", events))

        parts.onSidedTick(TickEvent.Phase.END)
        parts.onSidedTick(TickEvent.Phase.END)
        assertEquals(3, events.size)
        assertEquals(1, parts.bCheck)

        parts.setUpdate()
        parts.onSidedTick(TickEvent.Phase.END)
        assertEquals(6, events.size)
        assertEquals(2, parts.bCheck)
    }

    @Test
    fun `queued actions wait for end phase and stay on their own side`() {
        val serverEvents = mutableListOf<String>()
        val clientEvents = mutableListOf<String>()
        val server = TickEventManager.SidedParts(Side.SERVER) { true }
        val client = TickEventManager.SidedParts(Side.CLIENT) { true }
        server.onTick { serverEvents += "server" }
        client.onTick { clientEvents += "client" }

        server.onSidedTick(TickEvent.Phase.START)
        client.onSidedTick(TickEvent.Phase.START)
        assertTrue(serverEvents.isEmpty())
        assertTrue(clientEvents.isEmpty())

        server.onSidedTick(TickEvent.Phase.END)
        assertEquals(listOf("server"), serverEvents)
        assertTrue(clientEvents.isEmpty())

        client.onSidedTick(TickEvent.Phase.END)
        assertEquals(listOf("client"), clientEvents)
    }

    @Test
    fun `inactive tiles are pruned before any lifecycle phase`() {
        val events = mutableListOf<String>()
        val active = linkedSetOf<ICableUpdateTile>()
        val parts = TickEventManager.SidedParts(Side.SERVER) { it in active }
        val kept = RecordingTile("kept", events)
        val removed = RecordingTile("removed", events)
        active += kept
        parts.registerCableTickUpdate(kept)
        parts.registerCableTickUpdate(removed)

        parts.onSidedTick(TickEvent.Phase.END)

        assertEquals(listOf("reset-kept", "connect-kept", "business-kept"), events)
        assertEquals(1, parts.cableTickUpdateListSize)
    }

    @Test
    fun `reset clears registered tiles queued work update flag and generation`() {
        val events = mutableListOf<String>()
        val parts = TickEventManager.SidedParts(Side.SERVER) { true }
        parts.registerCableTickUpdate(RecordingTile("a", events))
        parts.onTick { events += "queued" }
        parts.onSidedTick(TickEvent.Phase.END)
        assertEquals(1, parts.bCheck)

        parts.onTick { events += "must-not-run" }
        parts.setUpdate()
        parts.resetCableTickUpdate()
        parts.onSidedTick(TickEvent.Phase.END)

        assertEquals(0, parts.cableTickUpdateListSize)
        assertEquals(0, parts.bCheck)
        assertFalse(parts.needUpdate)
        assertFalse("must-not-run" in events)
    }
}
