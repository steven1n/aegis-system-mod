package mil.usn.asm.datalink

import mil.usn.asm.machineI.uyk43.TileUYK43_CD
import mil.usn.asm.radarEntity.server.ServerEntityRadarAccess

class Link11Channel(val masterCD: TileUYK43_CD) {
    val participated = mutableListOf<TileUYK43_CD>()
    val participatedSize: Int get() = participated.size

    init {
        participated.add(masterCD)
    }

    fun joinChannel(join: TileUYK43_CD) {
        if (!join.worldObj.isRemote) {
            join.erAccess = masterCD.erAccess
        }
        participated.add(join)
    }

    fun withdrawalChannel(withdrawal: TileUYK43_CD) {
        if (!withdrawal.worldObj.isRemote) {
            withdrawal.erAccess = ServerEntityRadarAccess(withdrawal)
        }
        participated.remove(withdrawal)
    }

    fun withdrawlAll(callerCD: TileUYK43_CD) {
        if (masterCD === callerCD) {
            for (member in participated.toList()) {
                if (member !== masterCD) {
                    member.setLink11SettingForcibly(Link11Mode.Single, 0)
                }
            }
        }
    }
}

object Link11 {
    private val channels = mutableMapOf<Int, Link11Channel>()
    private val waiting = mutableMapOf<Int, MutableList<TileUYK43_CD>>()

    fun init() {
        channels.clear()
        waiting.clear()
    }

    fun addJoinWaiting(channelNumber: Int, tileCD: TileUYK43_CD): Boolean {
        if (channels.containsKey(channelNumber)) {
            return false
        }
        waiting.getOrPut(channelNumber) { mutableListOf() }.add(tileCD)
        return true
    }

    fun addChannel(channelNumber: Int, tileCD: TileUYK43_CD) {
        channels[channelNumber] = Link11Channel(tileCD)
        val waitingList = waiting.remove(channelNumber)
        if (waitingList != null) {
            for (tile in waitingList) {
                channels[channelNumber]?.joinChannel(tile)
                tile.setLink11SettingForcibly(Link11Mode.Join, channelNumber)
            }
        }
    }

    fun getChannel(channelNumber: Int): Link11Channel? {
        return channels[channelNumber]
    }

    fun removeChannel(channelNumber: Int, tileCD: TileUYK43_CD) {
        val channel = getChannel(channelNumber)
        if (channel != null && channel.masterCD === tileCD) {
            channel.withdrawlAll(tileCD)
            channels.remove(channelNumber)
        }
    }
}
