package mil.usn.asm.radarEntity

import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import mil.usn.asm.radarEntity.debugPoint.DebugPointData
import mil.usn.asm.radarEntity.debugPoint.DebugPointInfo
import mil.usn.asm.vector.Vec3D

/**
 * 服务端/客户端两套雷达访问器的共同基类，目前只承载**调试点增量同步**子系统。
 *
 * 调试点是雷达系统往世界里打的可视化标记（拦截解算的预测点、编队质心等），
 * 开发/调试时用。
 *
 * 两个集合都是并发容器——原 mod 在这里明确考虑了跨线程访问（网络线程写、
 * 主线程读，或反过来），是 Minecraft mod 里少见的认真对待线程安全的地方。
 *
 * [getUpdateMap] 只打包标脏过的点，与 `cable` 的按需更新是同一套性能哲学：
 * 只传变化的部分。
 */
abstract class CommonEntityRadarAccess {

    private val debugPointMap = ConcurrentHashMap<String, DebugPointInfo>()
    private val debugPointUpdates: MutableSet<String> =
        Collections.newSetFromMap(ConcurrentHashMap())

    /**
     * 新建或更新一个调试点。
     *
     * 用 `putIfAbsent` 而不是"先查再放"，是为了在并发下也只会有一个 [DebugPointInfo]
     * 实例胜出——避免两个线程各建一个、其中一个的更新被静默丢弃。
     */
    fun setDebugPoint(id: String, pos: Vec3D, name: String) {
        require(id.isNotEmpty()) { "id must not empty" }
        require(name.isNotEmpty()) { "name must not empty" }

        val fresh = DebugPointInfo(this, name, id)
        val existing = debugPointMap.putIfAbsent(id, fresh) ?: fresh
        existing.name = name
        existing.pos = pos // 值真变了才会标脏，见 DebugPointInfo.pos
    }

    fun getAllDebugPoint(): Collection<DebugPointInfo> = debugPointMap.values

    /**
     * 删除调试点。删掉之后仍把 id 标脏——这样 [getUpdateMap] 查不到它就会映射成
     * null，进而在线格式里编码为删除哨兵，通知客户端一起删。
     */
    fun removeDebugPoint(id: String) {
        if (debugPointMap.remove(id) != null) {
            updateDebugPoint(id)
        }
    }

    /** 由 [DebugPointInfo] 在位置变化时回调。 */
    internal fun updateDebugPoint(id: String) {
        debugPointUpdates.add(id)
    }

    /** 从线格式整体重建（客户端收到全量包时用）。 */
    protected fun setDebugPoints(debugPoints: List<DebugPointData>) {
        debugPointMap.clear()
        debugPointUpdates.clear()
        for (debugPoint in debugPoints) {
            debugPointMap[debugPoint.id] = DebugPointInfo(this, debugPoint)
        }
    }

    /** Drop both the current points and pending deltas when changing worlds. */
    protected fun clearDebugPoints() {
        debugPointMap.clear()
        debugPointUpdates.clear()
    }

    /** 标脏的调试点 → 其当前快照；已被删除的映射为 null。 */
    public open fun getUpdateMap(): Map<String, DebugPointData?> =
        debugPointUpdates.associateWith { id ->
            debugPointMap[id]?.let { DebugPointData(it) }
        }
}
