package mil.usn.asm.machineI.uyk43

import mil.usn.asm.Logger
import mil.usn.asm.observer.Observable
import mil.usn.asm.observer.Subject

/**
 * Container for Launching Items in UYK43.
 */
class LIContainer<LaunchingItem, ItemId>(
    val itemId: (LaunchingItem) -> ItemId,
    val liName: String
) {
    private val _onAdd = Subject<LaunchingItem>()
    val onAdd: Observable<LaunchingItem> by _onAdd

    private val _onRemove = Subject<LaunchingItem>()
    val onRemove: Observable<LaunchingItem> by _onRemove

    private val _onReplace = Subject<LaunchingItem>()
    val onReplace: Observable<LaunchingItem> by _onReplace

    private val _listLaunchingItem = ArrayList<LaunchingItem>(16)
    private val liIndexByMissileId = LinkedHashMap<ItemId, Int>()

    var limit: Int = defaultLimit

    val listLaunchingItem: Collection<LaunchingItem>
        get() = _listLaunchingItem

    fun containsLaunchingItem(li: LaunchingItem): Boolean {
        return liIndexByMissileId.containsKey(itemId(li))
    }

    fun getLaunchingItemByItemId(missileId: ItemId, notFoundError: Boolean = true): LaunchingItem? {
        val index = liIndexByMissileId[missileId]
        if (index != null) {
            return _listLaunchingItem[index]
        } else {
            if (notFoundError) {
                Logger.error("$liName#$missileId not found from ${getStackTrace("getLaunchingItemByMissileId")}")
            }
            return null
        }
    }

    private fun getStackTrace(cdFunc: String? = null): StackTraceElement {
        val trace = Thread.currentThread().stackTrace
        val third = trace.getOrNull(3)
        if (third?.className == "mil.usn.asm.machineI.uyk43.TileUYK43_CD" && third.methodName == cdFunc) {
            return trace.getOrNull(4) ?: third
        }
        return third ?: trace.last()
    }

    @Deprecated(message = "this is only for guis")
    fun getLaunchingItemByIndex(index: Int): LaunchingItem {
        return _listLaunchingItem[index]
    }

    fun addLaunchingItem(LI: LaunchingItem): Boolean {
        if (canAddLI()) {
            addLaunchingItemToLast(LI)
            return true
        } else {
            Logger.error("too many LI")
            return false
        }
    }

    private fun addLaunchingItemToLast(LI: LaunchingItem) {
        liIndexByMissileId[itemId(LI)] = _listLaunchingItem.size
        _listLaunchingItem.add(LI)
        _onAdd(LI)
    }

    fun replaseLaunchingItem(toLI: LaunchingItem, notFoundError: Boolean = true) {
        val id = itemId(toLI)
        val index = liIndexByMissileId[id]
        if (index != null) {
            _listLaunchingItem[index] = toLI
            _onReplace(toLI)
        } else {
            if (notFoundError) {
                Logger.error("$liName#$id.id not found from ${getStackTrace("replaseLaunchingItem")}")
            }
        }
    }

    fun canAddLI(): Boolean {
        return _listLaunchingItem.size < limit
    }

    fun removeLaunchingItems(delList: Collection<ItemId>): List<LaunchingItem> {
        return removeLaunchingItemIf { delList.contains(itemId(it)) }
    }

    fun removeLaunchingItemIf(condition: (LaunchingItem) -> Boolean): List<LaunchingItem> {
        val remove = ArrayList<LaunchingItem>()
        for (item in _listLaunchingItem) {
            if (condition(item)) {
                remove.add(item)
                _onRemove(item)
            }
        }
        _listLaunchingItem.removeAll(remove)
        remakeLINumIndexTable()
        return remove
    }

    private fun remakeLINumIndexTable() {
        liIndexByMissileId.clear()
        for ((i, item) in _listLaunchingItem.withIndex()) {
            liIndexByMissileId[itemId(item)] = i
        }
    }

    fun clear() {
        _listLaunchingItem.clear()
        liIndexByMissileId.clear()
    }

    companion object {
        var defaultLimit = 32
    }
}
