package mil.usn.asm.machineI.uyk43

import cpw.mods.fml.relauncher.Side
import cpw.mods.fml.relauncher.SideOnly
import net.minecraft.client.model.ModelBase

@SideOnly(Side.CLIENT)
@Suppress("UNUSED_PARAMETER")
class UYK43Model : ModelBase() {
    // MQO rendering is deferred; BlockUYK43 supplies the visible textured fallback.
    fun render(tile: TileUYK43, x: Double, y: Double, z: Double) {
        // Intentionally empty while the standard block renderer is authoritative.
    }
}
