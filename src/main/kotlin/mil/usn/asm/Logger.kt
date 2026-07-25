package mil.usn.asm

import cpw.mods.fml.common.event.FMLPreInitializationEvent
import java.lang.reflect.Modifier
import org.apache.logging.log4j.LogManager

/**
 * 全 mod 的日志出口。
 *
 * [logger] 由 Forge 在 preInit 时注入（[registry]），所以**preInit 之前不要调用**
 * 任何输出方法——那时它还没被赋值。coreMod 阶段更早，用的是自己的 `println`，
 * 见 `coreMod/ASMClassTransformer.kt` 的说明。
 */
object Logger {

    lateinit var logger: org.apache.logging.log4j.Logger
        internal set

    fun registry(e: FMLPreInitializationEvent) {
        logger = e.modLog
    }

    /**
     * 取一个以调用方类名为后缀的 logger（`AegisSystemMod/TileUYK43_CD` 这种）。
     *
     * 靠读栈帧拿调用方类名，**每次调用都会构造一个 Throwable**，开销不小——
     * 只适合初始化期或低频路径，别放进每 tick 的热循环里。
     */
    fun get(): org.apache.logging.log4j.Logger =
        LogManager.getLogger("AegisSystemMod/${getCallerClassSimpleName(2)}")

    /**
     * 取栈上第 [index] 层的类简名。
     *
     * companion object 会被特殊处理：它的类名形如 `a.b.Outer$Companion`，
     * 直接取最后一段会得到没有意义的 "Companion"，所以要再往前剥一层拿到 `Outer`。
     */
    fun getCallerClassSimpleName(index: Int): String {
        val name = Throwable().stackTrace[index].className
        return if (isCompanionClass(name)) {
            name.substringAfterLast('.').substringBeforeLast('$')
        } else {
            name.substringAfterLast('.')
        }
    }

    /**
     * 判断某个类是不是 Kotlin 的 companion object。
     *
     * 原 mod 用的是 `KClass.isCompanion`，那需要 kotlin-reflect（本工程没有这个
     * 依赖，也不值得为一行日志引入几 MB）。这里改用纯 Java 反射等价判定：
     * companion 的外层类里一定有一个指向它自身类型的静态字段。
     *
     * 比"类名是否以 `\$Companion` 结尾"更可靠——**具名 companion**
     * （原 mod 的 `companion object EventHandler` 就是）编译出来叫
     * `Outer$EventHandler`，按名字判会漏掉。
     */
    private fun isCompanionClass(className: String): Boolean = runCatching {
        val clazz = Class.forName(className)
        val outer = clazz.enclosingClass ?: return@runCatching false
        outer.declaredFields.any { Modifier.isStatic(it.modifiers) && it.type == clazz }
    }.getOrDefault(false)

    fun info(s: String) = logger.info(s)
    fun info(s: String, vararg params: Any) = logger.info(s, *params)

    fun warn(s: String) = logger.warn(s)
    fun warn(s: String, vararg params: Any) = logger.warn(s, *params)

    fun trace(s: String) = logger.trace(s)
    fun trace(s: String, vararg params: Any) = logger.trace(s, *params)

    fun debug(s: String) = logger.debug(s)
    fun debug(s: String, vararg params: Any) = logger.debug(s, *params)

    fun error(s: String) = logger.error(s)
    fun error(s: String, vararg params: Any) = logger.error(s, *params)

    fun fatal(s: String) = logger.fatal(s)
    fun fatal(s: String, vararg params: Any) = logger.fatal(s, *params)
}
