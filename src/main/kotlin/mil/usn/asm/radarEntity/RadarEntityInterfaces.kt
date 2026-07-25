package mil.usn.asm.radarEntity

import mil.usn.asm.vector.Vec3D
import mil.usn.asm.vector.Vec3I

/**
 * 一条雷达航迹对外暴露的只读视图——服务端/客户端两套实现共用的契约。
 *
 * `ally` 的 setter 是 `internal`：敌我判定只能由雷达系统内部（CD 的
 * `IFriendIdentification`）改写，业务代码只能读。
 */
interface IRadarEntityData {
    /** 目标当前位置。 */
    val entityPos: Vec3D

    /** 航迹号（track number），雷达系统内唯一标识一条航迹。 */
    val trNo: Int

    val status: RadarEntityStatus

    val entityName: String

    var ally: Ally

    /** 默认按高度推断，具体实现可覆盖。 */
    val kind: TargetKind
        get() = TargetKind.getByYPos(entityPos.y)
}

/** 单实体航迹（对应一个真实的游戏实体），区别于编队航迹。 */
interface ISingleRadarEntityData : IRadarEntityData {
    val entityID: Int
}

/**
 * 雷达数据的容器 + 查询入口，服务端/客户端各有一套实现。
 *
 * `radarSearchPosition`/`dataUpdate` 的 setter 是 `internal`，
 * 只允许雷达系统自身改写。
 */
interface IEntityRadarAccess<RadarEntityData : IRadarEntityData> {

    /** 雷达自身所在位置（搜索原点）。 */
    var radarSearchPosition: Vec3I

    val entityList: Collection<RadarEntityData>

    /** 脏标记：本 tick 是否有数据变化需要同步。 */
    var dataUpdate: Boolean

    /** RMED = Removed/Modified Entity Data，需要额外关注的航迹集合。 */
    val listRMED: Set<RadarEntityData>

    fun getEntityDataFromTrack(trackNo: Int): RadarEntityData?

    fun addRadarEntity(entity: RadarEntityData)

    fun lostRadarEntity(entity: RadarEntityData) {
        lostRadarEntityByTrack(entity.trNo)
    }

    fun lostRadarEntityByTrack(trackNo: Int)

    fun containsEntityByTrack(trackNo: Int): Boolean

    companion object {
        /**
         * 原 mod 在客户端和服务端的三个映射表上都用了 `HashMap(300)` 预分配。
         * 300 是原作者对"单次雷达追踪目标数量上限"的经验值，此处提取为具名常量
         * （原 mod 是重复的字面量）。
         */
        const val EXPECTED_TRACKED_ENTITIES = 300
    }
}
