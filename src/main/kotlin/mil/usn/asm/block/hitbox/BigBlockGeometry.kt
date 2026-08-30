package mil.usn.asm.block.hitbox

import net.minecraft.util.AxisAlignedBB

data class BigBlockPos(val x: Int, val y: Int, val z: Int)

/** Immutable, source-local SPY-1D geometry and its metadata rotation. */
object BigBlockGeometry {
    class Structure(
        val boxes: List<LocalBox>,
        private val selection: LocalBox,
        private val offsets: Array<BigBlockPos>,
    ) {
        fun boxesAt(core: BigBlockPos, meta: Int): List<AxisAlignedBB> =
            boxes.map { it.rotate(meta).translate(core) }

        fun selectionAt(core: BigBlockPos, meta: Int): AxisAlignedBB =
            selection.rotate(meta).translate(core)

        fun proxyCellsAt(core: BigBlockPos, meta: Int): Set<BigBlockPos> =
            boxes.asSequence()
                .flatMap { it.rotate(meta).cells().asSequence() }
                .map { BigBlockPos(core.x + it.x, core.y + it.y, core.z + it.z) }
                .filter { it != core }
                .toSet()

        fun offsetFor(meta: Int): BigBlockPos = offsets[meta and 3]
    }

    data class LocalBox(
        private val x1: Double, private val y1: Double, private val z1: Double,
        private val x2: Double, private val y2: Double, private val z2: Double,
    ) {
        private val minX = minOf(x1, x2)
        private val maxX = maxOf(x1, x2)
        private val minY = minOf(y1, y2)
        private val maxY = maxOf(y1, y2)
        private val minZ = minOf(z1, z2)
        private val maxZ = maxOf(z1, z2)

        fun rotate(meta: Int): LocalBox {
            fun point(x: Double, z: Double): Pair<Double, Double> = when (meta and 3) {
                0 -> x to z
                1 -> 1.0 - z to x
                2 -> 1.0 - x to 1.0 - z
                else -> z to 1.0 - x
            }
            val corners = listOf(point(minX, minZ), point(minX, maxZ), point(maxX, minZ), point(maxX, maxZ))
            return LocalBox(
                corners.minOf { it.first }, minY, corners.minOf { it.second },
                corners.maxOf { it.first }, maxY, corners.maxOf { it.second },
            )
        }

        fun translate(origin: BigBlockPos): AxisAlignedBB = AxisAlignedBB.getBoundingBox(
            minX + origin.x, minY + origin.y, minZ + origin.z,
            maxX + origin.x, maxY + origin.y, maxZ + origin.z,
        )

        fun cells(): Set<BigBlockPos> = buildSet {
            for (x in Math.floor(minX).toInt() until Math.ceil(maxX).toInt()) {
                for (y in Math.floor(minY).toInt() until Math.ceil(maxY).toInt()) {
                    for (z in Math.floor(minZ).toInt() until Math.ceil(maxZ).toInt()) add(BigBlockPos(x, y, z))
                }
            }
        }
    }

    private fun b(a: Double, c: Double, d: Double, e: Double, f: Double, g: Double) = LocalBox(a, c, d, e, f, g)

    val V5 = Structure(listOf(
        b(-1.0,-2.0,-1.0,1.5,3.0,1.5), b(-1.0,-2.0,1.5,.5,3.0,3.0), b(1.5,-2.0,-1.0,3.0,3.0,.5),
        b(0.0,3.0,2.0,.5,4.0,2.5), b(0.0,3.0,2.5,.5,4.0,3.0), b(.5,3.0,2.0,1.0,4.0,2.5),
        b(1.0,3.0,1.0,1.5,4.0,1.5), b(2.0,3.0,.5,2.5,4.0,1.0), b(2.5,3.0,0.0,3.0,4.0,.5), b(2.0,3.0,0.0,2.5,4.0,.5),
        b(.5,2.5,1.5,1.0,3.0,2.5), b(1.5,2.5,.5,2.5,3.0,1.0), b(-1.0,2.5,3.0,-.5,4.0,4.0), b(3.0,2.5,-1.0,4.0,4.0,-.5),
        b(-.5,2.5,3.0,0.0,4.0,3.5), b(1.0,2.5,1.5,1.5,4.0,2.0), b(1.5,2.5,1.0,2.0,4.0,1.5), b(3.0,2.5,-.5,3.5,4.0,0.0),
        b(4.0,1.0,-1.0,3.0,2.5,0.0), b(.5,1.0,1.5,1.5,2.5,2.5), b(1.5,1.0,.5,2.5,2.5,1.5), b(-1.0,1.0,4.0,0.0,2.5,3.0),
        b(3.0,1.0,0.0,3.5,2.5,.5), b(2.5,1.0,.5,3.0,2.5,1.0), b(1.5,1.0,1.5,2.0,2.5,2.0), b(.5,1.0,2.5,1.0,2.5,3.0),
        b(0.0,1.0,3.0,.5,2.5,3.5), b(-1.0,-.5,3.0,.5,1.0,4.0), b(.5,-.5,1.5,1.5,1.0,3.0), b(1.5,-.5,.5,3.0,1.0,1.5),
        b(3.0,-.5,-1.0,4.0,1.0,.5), b(.5,-.5,3.0,1.0,1.0,3.5), b(2.0,-.5,1.5,2.5,1.0,2.0), b(1.5,-.5,1.5,2.0,1.0,2.0),
        b(1.5,-.5,2.0,2.0,1.0,2.5), b(3.0,-.5,.5,3.5,1.0,1.0), b(-1.0,-2.0,3.0,1.0,-.5,4.0), b(3.0,-2.0,-1.0,4.0,-.5,1.0),
        b(.5,-2.0,1.5,3.0,-.5,2.0), b(1.5,-2.0,.5,2.0,-.5,3.0), b(1.0,-1.0,3.0,1.5,-.5,3.5), b(2.0,-1.0,2.0,2.5,-.5,2.5), b(3.0,-1.0,1.0,3.5,-.5,1.5),
    ), b(-1.0,-2.0,-1.0,4.0,4.0,4.0), arrayOf(
        BigBlockPos(1,2,1), BigBlockPos(-1,2,1), BigBlockPos(-1,2,-1), BigBlockPos(1,2,-1),
    ))

    val V6 = Structure(listOf(
        b(-2.0,-2.0,-2.0,1.0,3.0,1.0), b(-2.0,-2.0,1.0,0.0,3.0,2.0), b(-2.0,-2.0,2.0,-1.0,3.0,3.0), b(2.0,-2.0,-2.0,3.0,3.0,-1.0), b(1.0,-2.0,-2.0,2.0,3.0,0.0),
        b(-2.0,2.5,3.0,-1.5,4.0,4.0), b(-1.5,2.5,3.0,-1.0,4.0,3.5), b(-1.0,2.5,2.0,-.5,4.0,3.0), b(-.5,2.5,2.0,0.0,4.0,2.5), b(0.0,2.5,1.0,.5,4.0,2.0), b(.5,2.5,1.0,1.0,4.0,1.5), b(1.0,2.5,.5,1.5,4.0,1.0), b(1.0,2.5,0.0,2.0,4.0,.5), b(2.0,2.5,-.5,2.5,4.0,0.0), b(2.0,2.5,-1.0,3.0,4.0,-.5), b(3.0,2.5,-1.5,3.5,4.0,-1.0), b(3.0,2.5,-2.0,4.0,4.0,-1.5),
        b(-2.0,1.0,3.0,-1.0,2.5,4.0), b(-1.0,1.0,2.0,0.0,2.5,3.0), b(0.0,1.0,1.0,1.0,2.5,2.0), b(1.0,1.0,0.0,2.0,2.5,1.0), b(2.0,1.0,-1.0,3.0,2.5,0.0), b(3.0,1.0,-2.0,4.0,2.5,-1.0), b(-1.0,1.0,3.0,-.5,2.5,3.5), b(0.0,1.0,2.0,.5,2.5,2.5), b(1.0,1.0,1.0,1.5,2.5,1.5), b(2.0,1.0,0.0,2.5,2.5,.5), b(3.0,1.0,-1.0,3.5,2.5,-.5),
        b(-2.0,-.5,3.0,-.5,1.0,4.0), b(-1.0,-.5,2.0,.5,1.0,3.0), b(0.0,-.5,1.0,1.5,1.0,2.0), b(1.0,-.5,0.0,2.0,1.0,1.5), b(2.0,-.5,-1.0,3.0,1.0,.5), b(3.0,-.5,-2.0,4.0,1.0,-.5), b(-.5,-.5,3.0,0.0,1.0,3.5), b(.5,-.5,2.0,1.0,1.0,2.5), b(2.0,-.5,.5,2.5,1.0,1.0), b(3.0,-.5,-.5,3.5,1.0,0.0),
        b(-2.0,-2.0,3.0,0.0,-.5,4.0), b(-1.0,-2.0,2.0,1.0,-.5,3.0), b(0.0,-2.0,1.0,2.0,-.5,2.0), b(2.0,-2.0,-1.0,3.0,-.5,1.0), b(3.0,-2.0,-2.0,4.0,-.5,0.0), b(1.0,-2.0,0.0,2.0,-.5,1.0), b(0.0,-1.0,3.0,.5,-.5,3.5), b(1.0,-1.0,2.0,1.5,-.5,2.5), b(2.0,-1.0,1.0,2.5,-.5,1.5), b(3.0,-1.0,0.0,3.5,-.5,.5),
    ), b(-2.0,-2.0,-2.0,4.0,4.0,4.0), arrayOf(
        BigBlockPos(2,2,2), BigBlockPos(-2,2,2), BigBlockPos(-2,2,-2), BigBlockPos(2,2,-2),
    ))
}
