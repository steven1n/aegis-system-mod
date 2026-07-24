package mil.usn.asm.toolStruct.power

import mil.usn.asm.enums.PowerCategory

/** A device with an on/off power state. */
interface IPower {
    var power: Boolean
    val powerCategory: PowerCategory
    val powerName: String
}

/** A power-bearing device whose power state the *player* can directly toggle (as opposed to one whose power is entirely network-derived). */
interface IPowerControlledByUser : IPower {
    fun canChangePower(): Boolean = true
}

/** Marker: this device's rendering should visually "gray out" while unpowered. */
interface IPowerGrayOut