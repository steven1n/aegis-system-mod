package mil.usn.asm.toolStruct

/**
 * Link 11 数据链的工作模式。
 *
 * [debugTypeId] 是线格式值 1..4（**不是 ordinal**，实参已用 javap 从原 jar 取回）。
 * 0 被刻意保留为"非法/未设置"，传 0 直接抛异常而不是兜底。
 */
enum class Link11Mode(val debugTypeId: Int) {
    /** 开网：本机是网控站。 */
    Open(1),

    /** 入网：加入别人开的网。 */
    Join(2),

    /** 单机：不联网独立工作。 */
    Single(3),

    /** 未连接。 */
    NotConnect(4),
    ;

    companion object {
        fun getDebugTypeFromInt(modeID: Int): Link11Mode = when (modeID) {
            0 -> throw IllegalStateException("Link11Mode input 0")
            1 -> Open
            2 -> Join
            3 -> Single
            4 -> NotConnect
            else -> throw IllegalArgumentException("Link11Mode getType Argument is Illegal : $modeID")
        }
    }
}
