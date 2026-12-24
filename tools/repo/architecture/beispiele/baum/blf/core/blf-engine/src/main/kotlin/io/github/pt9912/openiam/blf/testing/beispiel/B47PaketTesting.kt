package io.github.pt9912.openiam.blf.testing.beispiel

class B47PaketTesting(private val keyProvider: Bestand) {
    fun bestand(tenantId: String) = keyProvider.keys(tenantId)

    interface Bestand { fun keys(tenantId: String): List<String> }
}
