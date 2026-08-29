package mil.usn.asm.proxy

import mil.usn.asm.radarEntity.client.ClientEntityRadarAccess

class ASMClientProxy : ASMProxy() {
    val radarData = ClientEntityRadarAccess()

    override fun init() {
    }

    override fun callRegisterRenderer() {
    }
}
