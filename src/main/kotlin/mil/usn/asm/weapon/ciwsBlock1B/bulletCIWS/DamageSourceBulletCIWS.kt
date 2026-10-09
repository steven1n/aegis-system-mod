package mil.usn.asm.weapon.ciwsBlock1B.bulletCIWS

import mil.usn.asm.weapon.ciwsBlock1B.TileCIWSBlock1B
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityLivingBase
import net.minecraft.util.ChatComponentText
import net.minecraft.util.ChatComponentTranslation
import net.minecraft.util.EntityDamageSource
import net.minecraft.util.IChatComponent

/** Original projectile identity and CIWS-labelled death message. */
class DamageSourceBulletCIWS(private val bullet: EntityBulletCIWS,
                             private val ciws: TileCIWSBlock1B?) : EntityDamageSource("bulletCIWS", bullet) {
    init { setProjectile() }
    override fun getSourceOfDamage(): Entity = bullet
    override fun getEntity(): Entity = bullet
    override fun func_151519_b(victim: EntityLivingBase): IChatComponent =
        ChatComponentTranslation("death.attack.$damageType", victim.func_145748_c_(),
            if (ciws == null) bullet.func_145748_c_() else ChatComponentText("CIWS"))
}
