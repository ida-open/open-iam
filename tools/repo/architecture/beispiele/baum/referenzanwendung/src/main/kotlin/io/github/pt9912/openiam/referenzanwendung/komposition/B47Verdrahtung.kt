package io.github.pt9912.openiam.referenzanwendung.komposition

class B47Verdrahtung(private val keyProvider: Bestand) {
    fun bestand(tenantId: String) = keyProvider.keys(tenantId)

    interface Bestand { fun keys(tenantId: String): List<String> }
}
