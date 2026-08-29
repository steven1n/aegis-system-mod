package mil.usn.asm.radar

import mil.usn.asm.toolStruct.math.AngleRange
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EntityRadarTest {
    private val allAngles = AngleRange(-180.0, 180.0)

    @Test
    fun `full turret range keeps both 180 degree endpoints`() {
        assertTrue(-180.0 in allAngles)
        assertTrue(0.0 in allAngles)
        assertTrue(180.0 in allAngles)
    }

    @Test
    fun `intercept search advances from zero up to but excluding maxTime`() {
        assertNull(EntityRadar.findIntercept(10.0, 0.0, 0.0, 0.0, 0.0, 0.0, 5.0, 2, allAngles, allAngles))

        val solution = assertNotNull(
            EntityRadar.findIntercept(10.0, 0.0, 0.0, 0.0, 0.0, 0.0, 5.0, 3, allAngles, allAngles)
        )
        assertEquals(3, solution.timeToTarget)
        assertEquals(0.0, solution.pitch)
        assertEquals(0.0, solution.yaw)
    }

    @Test
    fun `intercept search predicts target motion each tick`() {
        val solution = assertNotNull(
            EntityRadar.findIntercept(8.0, 0.0, 0.0, 1.0, 0.0, 0.0, 5.0, 5, allAngles, allAngles)
        )

        assertEquals(3, solution.timeToTarget)
    }

    @Test
    fun `intercept outside turret angle is rejected`() {
        assertNull(
            EntityRadar.findIntercept(
                0.0, 10.0, 0.0,
                0.0, 0.0, 0.0,
                20.0, 3,
                AngleRange(-10.0, 10.0), allAngles,
            )
        )
    }

    @Test
    fun `each player and recorder receives one update`() {
        val sent = mutableListOf<String>()
        val recorded = mutableListOf<Int>()

        EntityRadar.dispatchRadarUpdate(
            players = listOf("alpha", "bravo"),
            recorders = listOf(1, 2, 3),
            sendPlayer = sent::add,
            record = recorded::add,
        )

        assertEquals(listOf("alpha", "bravo"), sent)
        assertEquals(listOf(1, 2, 3), recorded)
    }

    @Test
    fun `obstruction check retries upper body and rejects only when both rays are blocked`() {
        val clearCenterCalls = mutableListOf<Double>()
        assertEquals(10.0, EntityRadar.selectClearTargetHeight(10.0, 12.0) { y ->
            clearCenterCalls.add(y)
            false
        })
        assertEquals(listOf(10.0), clearCenterCalls)

        val clearUpperCalls = mutableListOf<Double>()
        assertEquals(12.0, EntityRadar.selectClearTargetHeight(10.0, 12.0) { y ->
            clearUpperCalls.add(y)
            y == 10.0
        })
        assertEquals(listOf(10.0, 12.0), clearUpperCalls)

        assertNull(EntityRadar.selectClearTargetHeight(10.0, 12.0) { true })
    }

    @Test
    fun `target selection ignores unsolved candidates and keeps highest risk`() {
        val intercept = EntityRadar.InterceptSolution(4, 3.0, 2.0)
        val selected = assertNotNull(EntityRadar.selectHighestRisk(listOf("low", "blocked", "high")) { target ->
            when (target) {
                "low" -> EntityRadar.TargetCandidate(target, 1.0, intercept)
                "high" -> EntityRadar.TargetCandidate(target, 9.0, intercept)
                else -> null
            }
        })

        assertEquals("high", selected.target)
        assertEquals(9.0, selected.risk)
    }
}
