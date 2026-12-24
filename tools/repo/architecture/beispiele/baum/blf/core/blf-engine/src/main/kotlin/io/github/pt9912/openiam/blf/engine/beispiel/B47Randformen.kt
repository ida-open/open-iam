package io.github.pt9912.openiam.blf.engine.beispiel

class B47Randformen(private val inner: B47Provider) : B47Provider {
    fun nachPfeil(ids: List<String>) = ids.map { id -> keys(id) }
    fun nachVergleich(size: Int, id: String) = if (size > keys(id).size) 1 else 0
    fun nachWort(empty: Boolean, id: String) = if (empty) emptyList() else keys(id)
    override fun keys(tenantId: String): List<String> = inner.keys(tenantId)
    fun <T> List<T>.keys(tenantId: String): List<T> = filter { it != tenantId }
    fun inBackticks(id: String) = inner.`keys`(id)
    fun inVorlage(id: String) = "${inner.keys(id)}"
    override fun mac(tenantId: String): String = "keys(tenantId)" // inner.keys(tenantId)
    fun <A : Comparable<A>, B> keys(tenantId: A, read: (A) -> B): B = read(tenantId)
}
