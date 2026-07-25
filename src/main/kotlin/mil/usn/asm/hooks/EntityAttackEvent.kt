package mil.usn.asm.hooks

import cpw.mods.fml.common.eventhandler.Cancelable
import net.minecraft.entity.Entity
import net.minecraft.util.DamageSource
import net.minecraftforge.event.entity.EntityEvent

/**
 * 由 coreMod 注入到 `Entity.attackEntityFrom` 的全局受击事件。
 *
 * 取消本事件 => 注入代码让 `attackEntityFrom` 直接 `return false`，
 * 即本次伤害判定完全无效。CIWS 拦截、电子对抗干扰等"取消伤害"场景走这条路。
 */
@Cancelable
class EntityAttackEvent(
    entity: Entity,
    val source: DamageSource,
    val amount: Float,
) : EntityEvent(entity)
