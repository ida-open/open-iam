package io.github.pt9912.openiam.blf.policy.beispiel

class B47Policy(private val keyProvider: Bestand) {
    fun bestand(tenantId: String) = keyProvider.keys(tenantId)

    interface Bestand { fun keys(tenantId: String): List<String> }
}
