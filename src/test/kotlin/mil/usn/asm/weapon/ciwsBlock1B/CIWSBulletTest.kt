package mil.usn.asm.weapon.ciwsBlock1B

import mil.usn.asm.machineI.uyq21.UYQTestWorld
import mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS.EntityBulletCIWS
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.util.DamageSource
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CIWSBulletTest {
    @Test fun `bullet NBT writes power only and ten health watcher is damageable`() {
        val bullet = EntityBulletCIWS(UYQTestWorld())
        val tag = NBTTagCompound()
        EntityBulletCIWS::class.java.getDeclaredMethod("writeEntityToNBT", NBTTagCompound::class.java)
            .apply { isAccessible = true }.invoke(bullet, tag)
        assertEquals(setOf("power"), tag.func_150296_c().filterIsInstance<String>().toSet())
        assertEquals(.5, tag.getDouble("power"))
        assertEquals(10f, bullet.dataWatcher.getWatchableObjectFloat(6))
        assertTrue(bullet.attackEntityFrom(DamageSource.generic, 3f))
        assertEquals(7f, bullet.dataWatcher.getWatchableObjectFloat(6))
    }
}
