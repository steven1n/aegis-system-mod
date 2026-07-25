package mil.usn.asm.radarEntity.debugPoint

import mil.usn.asm.radarEntity.CommonEntityRadarAccess
import mil.usn.asm.vector.Vec3D

/**
 * 服务端持有的**活的**调试点。
 *
 * 关键在 [pos] 的 setter：位置真的发生变化时会回调宿主
 * [CommonEntityRadarAccess.updateDebugPoint] 把自己标脏，于是只有变过的调试点
 * 会被打进增量同步包。**赋同一个值不会标脏**，避免每 tick 无谓地重发。
 */
class DebugPointInfo(
    private val era: CommonEntityRadarAccess,
    name: String,
    val id: String,
) {
    var name: String = name
        internal set

    private lateinit var _pos: Vec3D

    var pos: Vec3D
        get() = _pos
        set(value) {
            // 首次赋值（_pos 尚未初始化）或值确实变了，才标脏
            if (!this::_pos.isInitialized || _pos != value) {
                era.updateDebugPoint(id)
            }
            _pos = value
        }

    constructor(era: CommonEntityRadarAccess, debugPoint: DebugPointData) :
        this(era, debugPoint.name, debugPoint.id) {
        // 从线格式重建时直接落值，不触发标脏——这是接收端在还原状态，不是本地改动
        _pos = debugPoint.pos
    }

    operator fun component1(): String = id
    operator fun component2(): Vec3D = pos
    operator fun component3(): String = name
}
