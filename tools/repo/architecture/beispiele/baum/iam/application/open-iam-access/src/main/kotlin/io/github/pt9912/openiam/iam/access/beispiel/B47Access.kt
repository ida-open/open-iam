package io.github.pt9912.openiam.iam.access.beispiel

class B47Access(private val keyProvider: Bestand) {
    fun bestand(tenantId: String) = keyProvider.keys(tenantId)

    interface Bestand { fun keys(tenantId: String): List<String> }
}
