package mil.usn.asm.hooks

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EntityAttackEventGateTest {
    @Test
    fun `nested calls share one outer event scope`() {
        val gate = ReentrantCallGate<String>()

        assertTrue(gate.enter("attack"))
        assertFalse(gate.enter("attack"))
        gate.leave("attack")
        assertFalse(gate.enter("attack"))
        gate.leave("attack")
        gate.leave("attack")
    }

    @Test
    fun `a completed attack does not suppress the next identical attack`() {
        val gate = ReentrantCallGate<String>()

        assertTrue(gate.enter("attack"))
        gate.leave("attack")

        assertTrue(gate.enter("attack"))
        gate.leave("attack")
    }

    @Test
    fun `different attacks keep independent depths`() {
        val gate = ReentrantCallGate<String>()

        assertTrue(gate.enter("first"))
        assertTrue(gate.enter("second"))
        assertFalse(gate.enter("first"))

        gate.leave("first")
        gate.leave("first")
        gate.leave("second")
    }
}
