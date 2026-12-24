package io.github.pt9912.openiam.blf.security.pseudonym.beispiel

class B47ErlaubterBestand(private val keyProvider: Bestand) {
    fun bestand(tenantId: String) = keyProvider.keys(tenantId)

    interface Bestand { fun keys(tenantId: String): List<String> }
}
