package mil.usn.asm

import cpw.mods.fml.client.event.ConfigChangedEvent
import cpw.mods.fml.common.event.FMLPreInitializationEvent
import cpw.mods.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.common.config.Configuration
import kotlin.properties.Delegates

object ASMConfigCore {
    lateinit var config: Configuration
        internal set

    const val GENERAL = "general"

    var noneLookType: Set<String> = emptySet()
        private set

    var rsUptime: Int by Delegates.notNull()
        private set

    var rsUpdateCount: Int by Delegates.notNull()
        private set

    var rsLost: Int by Delegates.notNull()
        private set

    var teModelDrawDistanceSquared: Double by Delegates.notNull()
        private set

    private val defaultUndetectedEntities = emptyArray<String>()

    fun loadConfig(event: FMLPreInitializationEvent) {
        try {
            config = Configuration(event.suggestedConfigurationFile, "1.0.0", true)
            initConfig()
            syncConfig()
        } catch (e: Exception) {
            try {
                event.suggestedConfigurationFile.delete()
                config = Configuration(event.suggestedConfigurationFile, "1.0.0", true)
                initConfig()
                syncConfig()
            } catch (ex: Exception) {
                throw RuntimeException(ex)
            }
        }
    }

    fun addNoneLookType(newName: String) {
        val prop = config.get(GENERAL, "undetectedEntities", defaultUndetectedEntities)
        val base = prop.stringList
        val newArray = base.copyOf(base.size + 1)
        newArray[newArray.lastIndex] = newName
        prop.set(newArray)
        syncConfig()
    }

    fun removeNoneLookType(removeName: String) {
        val prop = config.get(GENERAL, "undetectedEntities", defaultUndetectedEntities)
        val base = prop.stringList
        val index = base.indexOf(removeName)
        if (index == -1) return
        
        val newArray = Array(base.size - 1) { "" }
        System.arraycopy(base, 0, newArray, 0, index)
        System.arraycopy(base, index + 1, newArray, index, newArray.size - index)
        prop.set(newArray)
        syncConfig()
    }

    private fun initConfig() {
        config.addCustomCategoryComment(GENERAL, "A settings of Aegis System Mod.")
    }

    private fun syncConfig() {
        val undetectedList = config.getStringList(
            "undetectedEntities", GENERAL, defaultUndetectedEntities, "entities who radar shouldn't see"
        )
        noneLookType = undetectedList.toSet()
        
        rsUptime = config.getInt("updateAllEachTick", GENERAL, 10, 0, 127, "Radar update the entities data each N tick")
        rsUpdateCount = config.getInt("maxLoadEntityCountInATick", GENERAL, 1000, 0, 32767, "Radar load N entity in a tick")
        rsLost = config.getInt("updateCountToLost", GENERAL, 4, 0, 127, "Radar make lost a entity when It's passed N update until couldn't see.")
        
        val teModelDrawDistance = config.get(GENERAL, "teModelDrawDistance", 256.0, "The tile entity models are drawn if you are closer than this distance").double
        teModelDrawDistanceSquared = teModelDrawDistance * teModelDrawDistance
        
        if (config.hasChanged()) {
            config.save()
        }
    }

    object EventHandler {
        @SubscribeEvent
        fun onConfigChangedEvent(e: ConfigChangedEvent.OnConfigChangedEvent) {
            Logger.info("onConfigChangedEvent caught")
            if (e.modID == AegisSystemMod.DOMAIN) {
                syncConfig()
            }
        }
    }
}
