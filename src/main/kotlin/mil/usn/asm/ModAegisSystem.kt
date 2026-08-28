package mil.usn.asm

import mil.usn.asm.toolStruct.EntityBasicInfo

class ModAegisSystem {

    interface ASMProxy {
        fun getDataAddUPIDTr(): HashMap<Int, EntityBasicInfo>
    }

    companion object {
        val proxy: ASMProxy = object : ASMProxy {
            override fun getDataAddUPIDTr(): HashMap<Int, EntityBasicInfo> = HashMap()
        }

        val INSTANCE = ModAegisSystem()
        val ASMTabs: net.minecraft.creativetab.CreativeTabs? = null
    }
}
