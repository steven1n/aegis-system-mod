package mil.usn.asm.weapon
import mil.usn.asm.tileentity.CustomTileEntity
import mil.usn.asm.toolStruct.WeaponEntityData
class TileAutoWeapon : CustomTileEntity() {
    @Suppress("UNUSED_PARAMETER")
    fun setRotateONOFFSer(b: Boolean) {}
    fun getBulletStack(): Int = 1

    val gunHeight: Double = 0.0
    val angYaw: Double = 0.0
    val angPitch: Double = 0.0
    var nullTime: Int = 0
    fun nullTileUP() {
        nullTime++
    }
    @Suppress("UNUSED_PARAMETER")
    fun setTYP(angle: Double, other: Double): Boolean = false
    class TargetLongPair<T : WeaponEntityData>(val target: T?, val l: Int)
}
