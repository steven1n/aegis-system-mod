@file:JvmName("EntityAttackEventKt")

package mil.usn.asm.hooks

import net.minecraft.entity.Entity
import net.minecraft.util.DamageSource
import net.minecraftforge.common.MinecraftForge

/**
 * Tracks nested `attackEntityFrom` calls on the current thread.
 *
 * Entity subclasses commonly call `super.attackEntityFrom`, and the coremod
 * injects the hook into every override.  A depth counter makes the outermost
 * call own the event while the nested super calls simply share its scope.
 */
internal class ReentrantCallGate<K> {
    private val depths = ThreadLocal.withInitial { HashMap<K, Int>() }

    /** @return true only for the outermost entry for [key]. */
    fun enter(key: K): Boolean {
        val active = depths.get()
        val previousDepth = active[key] ?: 0
        active[key] = previousDepth + 1
        return previousDepth == 0
    }

    fun leave(key: K) {
        val active = depths.get()
        val previousDepth = active[key] ?: return
        if (previousDepth <= 1) {
            active.remove(key)
            if (active.isEmpty()) depths.remove()
        } else {
            active[key] = previousDepth - 1
        }
    }
}

private class AttackKey(
    private val entity: Entity,
    private val source: DamageSource,
    private val amountBits: Int,
) {
    override fun equals(other: Any?): Boolean =
        other is AttackKey && entity === other.entity && source === other.source && amountBits == other.amountBits

    override fun hashCode(): Int =
        31 * (31 * System.identityHashCode(entity) + System.identityHashCode(source)) + amountBits
}

private val activeAttacks = ReentrantCallGate<AttackKey>()

/**
 * coreMod 注入到每个 `attackEntityFrom(DamageSource, float)` 方法开头的触发器。
 *
 * @return true 表示事件被取消，注入代码据此让 `attackEntityFrom` 直接返回 false。
 *
 * The original mod kept every `(entity, source, amount)` forever and posted
 * only from the second injected method in the subclass/super chain.  That
 * made later attacks with the same values fire at the wrong stack level and
 * could post more than once.  The rewrite intentionally fixes that bug: the
 * outermost call posts once and [finishLivingAttackEvent] closes its scope.
 */
fun fireLivingAttackEvent(entity: Entity, source: DamageSource, amount: Float): Boolean {
    val key = AttackKey(entity, source, amount.toBits())
    if (!activeAttacks.enter(key)) return false

    return try {
        MinecraftForge.EVENT_BUS.post(EntityAttackEvent(entity, source, amount)).also { cancelled ->
            // A cancelled method returns from the injected prologue, so it
            // never reaches the matching epilogue.
            if (cancelled) activeAttacks.leave(key)
        }
    } catch (failure: Throwable) {
        activeAttacks.leave(key)
        throw failure
    }
}

/** Called by the injected epilogue on every normal or explicit exceptional exit. */
fun finishLivingAttackEvent(entity: Entity, source: DamageSource, amount: Float) {
    activeAttacks.leave(AttackKey(entity, source, amount.toBits()))
}
