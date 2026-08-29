package mil.usn.asm.machineI.uyk44
import mil.usn.asm.cable.SlavePort
import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.cable.CableDevice
interface IGunController<Me : CableDevice> {
    val uyk44GunPorts: Sequence<SlavePort<Me, TileUYK44GunFCS>>
    val uyk43Cd: TileUYK43_CD?
}