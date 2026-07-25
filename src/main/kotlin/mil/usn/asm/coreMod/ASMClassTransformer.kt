package mil.usn.asm.coreMod

import net.minecraft.launchwrapper.IClassTransformer
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.ClassWriter

/**
 * 每一个被 Forge 加载的类都会经过这里。
 *
 * 采用标准 ASM Visitor 链：后加入的 visitor 包住前一个，最后由
 * `ClassReader.accept` 驱动整条链依次处理。
 *
 * [EntityAttackEventVisitor] 对每个类都挂上——它内部按方法签名判断是否真的要 patch，
 * 因为 `attackEntityFrom` 分散在大量实体类里，无法按类名预先筛选。其余三个则按类名
 * 精确匹配。
 *
 * 注意 `ClassWriter(0)`：不自动计算 maxs/frames，所有注入代码必须自己写对
 * [org.objectweb.asm.MethodVisitor.visitMaxs] 和 [org.objectweb.asm.MethodVisitor.visitFrame]，
 * 否则会被 JVM 字节码校验器拒绝。这是刻意的——自动计算需要加载被引用的类，在
 * 类加载期做这件事极易死锁。
 */
class ASMClassTransformer : IClassTransformer {

    override fun transform(name: String?, transformedName: String?, basicClass: ByteArray?): ByteArray? {
        if (basicClass == null) return null

        val cw = ClassWriter(0)
        var visitor: ClassVisitor = EntityAttackEventVisitor(cw)

        if (transformedName == PlayerInstance.className) {
            visitor = PlayerInstanceHookVisitor(visitor)
        }
        if (transformedName == PlayerManager.className) {
            visitor = PlayerManagerHookVisitor(visitor)
        }
        if (transformedName == HooksKt.className) {
            visitor = HooksKtVisitor(visitor)
        }
        if (transformedName == TextureMap.className) {
            visitor = TextureMapHookVisitor(visitor)
        }

        ClassReader(basicClass).accept(visitor, 0)
        return cw.toByteArray()
    }
}

/**
 * coreMod 阶段没法用 mod 自己的 Logger（类加载期过早，且会把 mod 的类拖进
 * transformer 的作用域），沿用原 mod 的做法直接走 stdout。
 */
internal fun logTransform(message: String) {
    println("[ASM CoreMod] $message")
}
