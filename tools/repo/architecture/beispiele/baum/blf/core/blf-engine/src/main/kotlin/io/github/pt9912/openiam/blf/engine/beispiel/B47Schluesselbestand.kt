package io.github.pt9912.openiam.blf.engine.beispiel

class B47Schluesselbestand(private val keyProvider: B47Provider) : B47Provider {
    fun mitPunkt(tenantId: String) = keyProvider.keys(tenantId)
    fun verweis() = keyProvider::keys
    fun implizit(tenantId: String) = with(keyProvider) { keys(tenantId) }
    fun mitLeerraum(tenantId: String): List<String> { return keys (tenantId) }
    fun umbrochen(tenantId: String) = keyProvider.
        keys(tenantId)
    fun eigenschaft(entries: Map<String, String>) = entries.keys
    fun vergleich(tenantId: String) = keyProvider.mac(tenantId)
    override fun keys(tenantId: String): List<String> = emptyList()
    fun <T> keys(tenantId: String, read: (String) -> T): T = read(tenantId)
    override fun mac(tenantId: String): String = tenantId
}

interface B47Provider {
    fun keys(tenantId: String): List<String>
    fun mac(tenantId: String): String
}
