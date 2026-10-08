package mil.usn.asm.machineI.uyk43

import mil.usn.asm.cable.CableDevice
import mil.usn.asm.cable.CableConnectableInfo
import mil.usn.asm.cable.PortsContainer
import mil.usn.asm.cable.SignalKind
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.radar.TileSPY1D
import mil.usn.asm.enums.PowerCategory
import mil.usn.asm.network.PacketHandlerASM
import mil.usn.asm.network.tileSync.RPowerMessage
import mil.usn.asm.toolStruct.power.IPowerControlledByUser
import mil.usn.asm.vector.Vec3D
import net.minecraft.entity.Entity
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.MathHelper
import net.minecraft.util.MovingObjectPosition
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt

class TileUYK43_SPY1D : TileUYK43(UYK43Type.SPY1), CableDevice, mil.usn.asm.radar.IRadarAntenna,
    IPowerControlledByUser {
    internal data class PowerObservation(val value: Boolean, val appliedClientTick: Long)
    private var powerObservation: PowerObservation? = null
    internal val lastPowerObservation: PowerObservation? get() = powerObservation

    override fun canSeeEntityAt(pos: Vec3D, entity: Entity): Boolean =
        canSeeEntityAt(pos, entity, DEFAULT_MAX_RANGE)

    /**
     * SPY-1D uses the original radar-horizon and four-face array model.
     * [entity] is part of [mil.usn.asm.radar.IRadarAntenna]'s contract; the
     * physical calculation itself only needs the target position.
     */
    @Suppress("UNUSED_PARAMETER")
    fun canSeeEntityAt(pos: Vec3D, entity: Entity, maxRange: Double): Boolean {
        val world = worldObj ?: return false
        return canDetectTarget(connectedRadars, power, pos, maxRange) { origin, target ->
            isClearRayTrace(world.rayTraceBlocks(origin.toVec3(), target.toVec3()))
        }
    }

    val cdPort = SlavePort<TileUYK43_SPY1D, TileUYK43_CD>(this)
    private val spy1dPort0 = SlavePort<TileUYK43_SPY1D, TileSPY1D>(this)
    private val spy1dPort1 = SlavePort<TileUYK43_SPY1D, TileSPY1D>(this)
    private val spy1dPort2 = SlavePort<TileUYK43_SPY1D, TileSPY1D>(this)
    private val spy1dPort3 = SlavePort<TileUYK43_SPY1D, TileSPY1D>(this)
    val spy1dPorts = listOf(spy1dPort0, spy1dPort1, spy1dPort2, spy1dPort3)
    val connectedRadars: List<TileSPY1D>
        get() = spy1dPorts.mapNotNull { it.masterTile }

    override var power: Boolean = false
        set(value) {
            powerObservation = null
            field = value
            connectedRadars.forEach { it.power = value }
        }
    override val powerCategory: PowerCategory = PowerCategory.Radar
    override val powerName: String = "SPY-1D control terminal"

    val isOperational: Boolean
        get() = power && connectedRadars.isNotEmpty()

    fun availableRadarPort(): SlavePort<TileUYK43_SPY1D, TileSPY1D> =
        spy1dPorts.firstOrNull { !it.hasConnection } ?: spy1dPorts.first()

    internal fun recordPowerObservation(value: Boolean, appliedClientTick: Long) {
        if (worldObj?.isRemote == true && !isInvalid && mode == UYK43Type.SPY1) {
            powerObservation = PowerObservation(value, appliedClientTick)
        }
    }

    private fun clearPowerObservation() {
        powerObservation = null
    }

    override fun invalidate() {
        clearPowerObservation()
        super.invalidate()
    }

    override fun onChunkUnload() {
        clearPowerObservation()
        super.onChunkUnload()
    }

    override val info = CableConnectableInfo(setOf(SignalKind.Gray, SignalKind.White))
    override val portContainer = PortsContainer(this, cdPort, *spy1dPorts.toTypedArray())
    override fun doSomethingPhase() {}
    override fun onUpdate() {}

    override fun initEntity() {
        super.initEntity()
        val world = worldObj ?: return
        if (world.isRemote) PacketHandlerASM.sendPacketServer(RPowerMessage(this))
    }

    override fun readFromNBT(compound: NBTTagCompound) {
        super.readFromNBT(compound)
        power = compound.getBoolean("power")
    }

    override fun writeToNBT(compound: NBTTagCompound) {
        super.writeToNBT(compound)
        compound.setBoolean("power", power)
    }

    companion object {
        internal const val DEFAULT_MAX_RANGE = 450_000.0
        private const val SEA_LEVEL = 62.0
        private const val HORIZON_FACTOR = 4_120.0
        private const val MINIMUM_RANGE = 20.0
        private const val SECTOR_ROUNDING_BIAS = 0.02567

        /**
         * Pure geometry core kept separate from the Minecraft world ray trace
         * so all original range and face-boundary rules can be regression tested.
         */
        internal fun canDetectTarget(
            radars: List<TileSPY1D>,
            power: Boolean,
            target: Vec3D,
            maxRange: Double = DEFAULT_MAX_RANGE,
            hasLineOfSight: (origin: Vec3D, target: Vec3D) -> Boolean,
        ): Boolean {
            if (radars.isEmpty() || !power) return false

            val arrayCenter = arrayCenter(radars)
            if (arrayCenter.minus(target).norm < MINIMUM_RANGE) return false

            val targetFace = targetFace(arrayCenter, target)
            for (radar in radars) {
                if (radar.getBlockMetadata() != targetFace) continue

                // The original measures range from the tile coordinates but
                // starts its obstruction ray at the face's physical offset.
                val radarPosition = Vec3D(radar.xCoord, radar.yCoord, radar.zCoord)
                val targetDistance = radarPosition.minus(target).norm
                val horizonRange = radarHorizonRange(radar.yCoord.toDouble(), target.y, maxRange)
                if (targetDistance <= horizonRange && hasLineOfSight(radar.getPos(), target)) {
                    return true
                }
            }
            return false
        }

        /**
         * Original bytecode averaged X twice and therefore used avg(X) as the
         * array height. Using avg(Y) here is an intentional compatibility fix:
         * moving a ship east/west must not change its vertical geometry.
         */
        internal fun arrayCenter(radars: List<TileSPY1D>): Vec3D = Vec3D(
            radars.map { it.xCoord }.average(),
            radars.map { it.yCoord }.average(),
            radars.map { it.zCoord }.average(),
        )

        /** Metadata 0/1/2/3 covers east/south/west/north respectively. */
        internal fun targetFace(arrayCenter: Vec3D, target: Vec3D): Int {
            val deltaX = arrayCenter.x - target.x
            val deltaZ = arrayCenter.z - target.z
            val azimuth = -atan2(deltaZ, -deltaX)
            return MathHelper.floor_double(azimuth * 4.0 / (PI * 2.0) + SECTOR_ROUNDING_BIAS) and 3
        }

        internal fun radarHorizonRange(radarY: Double, targetY: Double, maxRange: Double): Double {
            var range = (sqrt(radarY - SEA_LEVEL) + sqrt(targetY - SEA_LEVEL)) * HORIZON_FACTOR
            if (range > maxRange) range = maxRange
            return range
        }

        internal fun isClearRayTrace(hit: MovingObjectPosition?): Boolean =
            hit == null || hit.typeOfHit == MovingObjectPosition.MovingObjectType.MISS
    }
}
