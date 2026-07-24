package mil.usn.asm.toolStruct.aiming

/** A device with a limited pitch (elevation) range, e.g. a gun mount or radar dish. */
interface IPitchRange {
    val minPitch: Double
    val maxPitch: Double
}

/** A device with a limited yaw (traverse) range. */
interface IYawRange {
    val minYaw: Double
    val maxYaw: Double
}

/** A naval gun that can be told to fire. */
interface IGun {
    fun fire()
}