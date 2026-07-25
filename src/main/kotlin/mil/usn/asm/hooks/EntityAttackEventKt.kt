@file:JvmName("EntityAttackEventKt")

package mil.usn.asm.hooks

import java.util.WeakHashMap
import net.minecraft.entity.Entity
import net.minecraft.util.DamageSource
import net.minecraftforge.common.MinecraftForge

/**
 * (entity -> source -> 已见过的 amount 集合)。
 * 用 [WeakHashMap] 防止强引用住实体/伤害源导致内存泄漏。
 */
private val events = WeakHashMap<Entity, WeakHashMap<DamageSource, MutableSet<Float>>>()

/**
 * coreMod 注入到每个 `attackEntityFrom(DamageSource, float)` 方法开头的触发器。
 *
 * @return true 表示事件被取消，注入代码据此让 `attackEntityFrom` 直接返回 false。
 *
 * **注意这里的去重语义（已用 javap 对原 mod 字节码逐条核实，非反编译 artifact）**：
 * 同一 `(entity, source, amount)` 三元组**第一次**出现时 `add` 成功，直接返回 false
 * 且**不发事件**；**第二次**出现（`add` 失败）才真正 post 事件。
 *
 * 原因：`attackEntityFrom` 在子类→super 调用链上会被注入多次（每个匹配签名的类都被
 * patch），"第二次才发"使得一次逻辑攻击只产生一个事件。
 *
 * ⚠️ 已知缺陷：这个集合从不清空，因此**第二次发生同样参数的攻击时，会在调用链第一层
 * 就触发事件**。原 mod 即如此，此处照实复现，详见 ASM-Recovere 的 need-to-be-done.md。
 */
fun fireLivingAttackEvent(entity: Entity, source: DamageSource, amount: Float): Boolean {
    val seenAmounts = events.getOrPut(entity) { WeakHashMap() }
        .getOrPut(source) { LinkedHashSet() }

    // add 成功 => 首次出现 => 不发事件，不取消
    if (seenAmounts.add(amount)) return false

    return MinecraftForge.EVENT_BUS.post(EntityAttackEvent(entity, source, amount))
}
