@file:JvmName("HooksKt")

package mil.usn.asm.hooks

import net.minecraft.entity.player.EntityPlayerMP
import net.minecraft.server.management.PlayerManager

/**
 * **方法体在运行时被 coreMod 整个替换掉**（见
 * [mil.usn.asm.coreMod.HooksKtVisitor]）：注入的实现改为调用同样由 coreMod 注入到
 * `PlayerManager` 上的钩子方法，取回正在观察该区块的玩家列表。
 *
 * 这里的 `throw` 只是占位——如果它真的在运行时抛出来了，说明 coreMod 没有生效
 * （FMLCorePlugin 未注册，或类加载顺序把本类排除在 transformer 之外）。
 *
 * 签名必须与 [mil.usn.asm.coreMod.HooksKtVisitor] 里匹配的描述符
 * `(Lnet/minecraft/server/management/PlayerManager;II)Ljava/util/List;` 完全一致：
 * 私有顶层扩展函数编译进 `HooksKt` 门面类，正是这个描述符。
 */
@Suppress("FunctionName", "UNUSED_PARAMETER")
private fun PlayerManager._getLoadingPlayersAt(chunkX: Int, chunkZ: Int): List<EntityPlayerMP>? =
    throw IllegalStateException("implement by core mod")

/**
 * 查询正在加载/观察指定区块的玩家列表。
 *
 * 原版 `PlayerManager`/`PlayerInstance` 把"谁在观察哪个区块"完全私有维护，没有公开
 * 查询 API。coreMod 用 ASM 给这两个类各注入一个公开方法，把私有字段
 * `playersWatchingChunk` 包装暴露出来，从而让 mod 只给真正看得见该方块的玩家发包，
 * 而不是全服广播。
 *
 * 区块不存在观察者时返回空列表。
 */
fun PlayerManager.getLoadingPlayersAt(chunkX: Int, chunkZ: Int): List<EntityPlayerMP> =
    _getLoadingPlayersAt(chunkX, chunkZ) ?: emptyList()
