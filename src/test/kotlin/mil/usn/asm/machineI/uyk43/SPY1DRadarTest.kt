package mil.usn.asm.machineI.uyk43

import mil.usn.asm.radar.TileSPY1D
import mil.usn.asm.radar.spy1d_V5.TileSPY1DV5
import mil.usn.asm.vector.Vec3D
import net.minecraft.util.MovingObjectPosition
import net.minecraft.util.Vec3
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SPY1DRadarTest {
    @Test
    fun `radar requires both power and at least one face`() {
        val radar = radar(0, 66, 0, 0)
        val target = Vec3D(100.0, 66.0, 0.0)

        assertFalse(TileUYK43_SPY1D.canDetectTarget(emptyList(), true, target) { _, _ -> true })
        assertFalse(TileUYK43_SPY1D.canDetectTarget(listOf(radar), false, target) { _, _ -> true })
        assertTrue(TileUYK43_SPY1D.canDetectTarget(listOf(radar), true, target) { _, _ -> true })
    }

    @Test
    fun `four metadata faces cover east south west and north`() {
        val center = Vec3D(0.0, 70.0, 0.0)

        assertEquals(0, TileUYK43_SPY1D.targetFace(center, Vec3D(100.0, 70.0, 0.0)))
        assertEquals(1, TileUYK43_SPY1D.targetFace(center, Vec3D(0.0, 70.0, 100.0)))
        assertEquals(2, TileUYK43_SPY1D.targetFace(center, Vec3D(-100.0, 70.0, 0.0)))
        assertEquals(3, TileUYK43_SPY1D.targetFace(center, Vec3D(0.0, 70.0, -100.0)))
    }

    @Test
    fun `only the face aimed at the target may detect it`() {
        val southFace = radar(0, 66, 0, 1)
        val eastTarget = Vec3D(100.0, 66.0, 0.0)

        assertFalse(TileUYK43_SPY1D.canDetectTarget(listOf(southFace), true, eastTarget) { _, _ -> true })
    }

    @Test
    fun `array center uses real Y coordinates rather than repeating X`() {
        val center = TileUYK43_SPY1D.arrayCenter(
            listOf(
                radar(1_000, 70, -20, 0),
                radar(3_000, 90, 20, 2),
            )
        )

        assertEquals(Vec3D(2_000.0, 80.0, 0.0), center)
    }

    @Test
    fun `moving in X does not change horizon while raising radar does`() {
        val lowRadar = radar(1_000, 63, 0, 0)
        val translatedLowRadar = radar(100_000, 63, 0, 0)
        val raisedRadar = radar(100_000, 66, 0, 0)

        assertEquals(8_240.0, TileUYK43_SPY1D.radarHorizonRange(63.0, 63.0, 450_000.0))
        assertEquals(12_360.0, TileUYK43_SPY1D.radarHorizonRange(66.0, 63.0, 450_000.0))
        assertFalse(
            TileUYK43_SPY1D.canDetectTarget(
                listOf(lowRadar), true, Vec3D(10_000.0, 63.0, 0.0)
            ) { _, _ -> true }
        )
        assertFalse(
            TileUYK43_SPY1D.canDetectTarget(
                listOf(translatedLowRadar), true, Vec3D(109_000.0, 63.0, 0.0)
            ) { _, _ -> true }
        )
        assertTrue(
            TileUYK43_SPY1D.canDetectTarget(
                listOf(raisedRadar), true, Vec3D(109_000.0, 63.0, 0.0)
            ) { _, _ -> true }
        )
    }

    @Test
    fun `default range remains capped at 450 kilometers`() {
        val radar = radar(0, 10_000, 0, 0)
        val target = Vec3D(500_000.0, 10_000.0, 0.0)

        assertFalse(TileUYK43_SPY1D.canDetectTarget(listOf(radar), true, target) { _, _ -> true })
        assertTrue(TileUYK43_SPY1D.canDetectTarget(listOf(radar), true, target, 600_000.0) { _, _ -> true })
    }

    @Test
    fun `terrain obstruction rejects an otherwise visible target`() {
        val radar = radar(0, 66, 0, 0)
        val target = Vec3D(100.0, 66.0, 0.0)
        var observedOrigin: Vec3D? = null
        var observedTarget: Vec3D? = null

        assertFalse(TileUYK43_SPY1D.canDetectTarget(listOf(radar), true, target) { _, _ -> false })
        assertTrue(TileUYK43_SPY1D.canDetectTarget(listOf(radar), true, target) { origin, destination ->
            observedOrigin = origin
            observedTarget = destination
            true
        })
        assertEquals(radar.getPos(), observedOrigin)
        assertEquals(target, observedTarget)
    }

    @Test
    fun `ray trace accepts null and MISS but rejects a block hit`() {
        val blockHit = MovingObjectPosition(0, 64, 0, 1, Vec3.createVectorHelper(0.0, 64.0, 0.0))
        val miss = MovingObjectPosition(0, 64, 0, 1, Vec3.createVectorHelper(0.0, 64.0, 0.0)).apply {
            typeOfHit = MovingObjectPosition.MovingObjectType.MISS
        }

        assertTrue(TileUYK43_SPY1D.isClearRayTrace(null))
        assertTrue(TileUYK43_SPY1D.isClearRayTrace(miss))
        assertFalse(TileUYK43_SPY1D.isClearRayTrace(blockHit))
    }

    @Test
    fun `targets inside twenty blocks and below the sea-level horizon are rejected`() {
        val nearRadar = radar(50_000, 66, 0, 0)
        val submergedRadar = radar(0, 61, 0, 0)

        assertFalse(
            TileUYK43_SPY1D.canDetectTarget(
                listOf(nearRadar), true, Vec3D(50_019.0, 66.0, 0.0)
            ) { _, _ -> true }
        )
        assertFalse(
            TileUYK43_SPY1D.canDetectTarget(
                listOf(submergedRadar), true, Vec3D(100.0, 61.0, 0.0)
            ) { _, _ -> true }
        )
    }

    private fun radar(x: Int, y: Int, z: Int, metadata: Int): TileSPY1D =
        TileSPY1DV5().apply {
            xCoord = x
            yCoord = y
            zCoord = z
            blockMetadata = metadata
        }
}
