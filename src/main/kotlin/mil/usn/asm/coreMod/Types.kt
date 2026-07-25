@file:JvmName("Types")

package mil.usn.asm.coreMod

import org.objectweb.asm.Type

/**
 * 字节码注入用到的全部类型/名称常量。
 *
 * **初始化时机很关键**：这些顶层 val 在门面类 `Types` 的 `<clinit>` 里求值，也就是
 * 第一次被访问时才初始化。而 [srgOrMcp] 依赖 [ASMFMLLoadingPlugin.isSrgName]，后者
 * 由 FML 在 `injectData` 里写入。所有访问都发生在 [ASMClassTransformer.transform]
 * 内部，必定晚于 `injectData`，因此拿到的一定是正确的映射名。
 * **不要在 transformer 之外提前引用本文件的任何常量。**
 */

internal fun objectType(internalName: String): Type = Type.getObjectType(internalName)

/** 开发环境用 MCP 名，运行时（启用了 SRG 反混淆）用 SRG 名。 */
internal fun srgOrMcp(mcp: String, srg: String): String =
    ASMFMLLoadingPlugin.getSrgOrMcpName(mcp, srg)

/** 拼泛型签名，例如 `Ljava/util/Set<+Lnet/minecraft/entity/player/EntityPlayerMP;>;`。 */
internal fun Type.parms(vararg parameterType: String): String =
    "L${internalName}<${parameterType.joinToString("")}>;"

// ── mod 自身的事件触发端（注入代码 invokestatic 的目标）──────────────────────
internal val EntityAttackEventKt: Type = objectType("mil/usn/asm/hooks/EntityAttackEventKt")
internal val PlayerLoadChunkEventKt: Type = objectType("mil/usn/asm/hooks/PlayerLoadChunkEventKt")
internal val HooksKt: Type = objectType("mil/usn/asm/hooks/HooksKt")
internal val TextureMapKt: Type = objectType("mil/usn/asm/hooks/TextureMapKt")

// ── 原版类型 ───────────────────────────────────────────────────────────────
internal val Entity: Type = objectType("net/minecraft/entity/Entity")
internal val DamageSource: Type = objectType("net/minecraft/util/DamageSource")
internal val EntityPlayerMP: Type = objectType("net/minecraft/entity/player/EntityPlayerMP")
internal val ChunkCoordIntPair: Type = objectType("net/minecraft/world/ChunkCoordIntPair")
internal val PlayerManager: Type = objectType("net/minecraft/server/management/PlayerManager")
internal val PlayerInstance: Type =
    objectType("net/minecraft/server/management/PlayerManager\$PlayerInstance")
internal val TextureMap: Type = objectType("net/minecraft/client/renderer/texture/TextureMap")
internal val JavaList: Type = objectType("java/util/List")
internal val JavaSet: Type = objectType("java/util/Set")

// ── 原版成员名（随运行环境在 MCP/SRG 之间切换）─────────────────────────────
internal val Entity_attackEntityFrom: String = srgOrMcp("attackEntityFrom", "func_70097_a")
internal val PlayerManager_getOrCreateChunkWatcher: String =
    srgOrMcp("getOrCreateChunkWatcher", "func_72690_a")
internal val PlayerInstance_playersWatchingChunk: String =
    srgOrMcp("playersWatchingChunk", "field_73263_b")
internal val PlayerInstance_addPlayer: String = srgOrMcp("addPlayer", "func_73255_a")
internal val PlayerInstance_chunkLocation: String = srgOrMcp("chunkLocation", "field_73264_c")
internal val TextureMap_registerIcons: String = srgOrMcp("registerIcons", "func_110573_f")

/**
 * 注入到 `PlayerManager` 与 `PlayerManager$PlayerInstance` 上的新方法名。
 *
 * 故意用带连字符的非法 Java 标识符：JVM 层面完全合法，但保证永远不会与原版或其他
 * mod 的方法名相撞，也不可能被正常 Java/Kotlin 源码意外调用。
 */
internal const val getLoadingPlayersHookMethodName: String =
    "aegis-system-mod-get-loading-players-hook-method"
