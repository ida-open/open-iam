package io.github.pt9912.openiam.blf.persistence.postgresql.beispiel

class B47Persistenz(private val keyProvider: Bestand) {
    fun bestand(tenantId: String) = keyProvider.keys(tenantId)

    interface Bestand { fun keys(tenantId: String): List<String> }
}
