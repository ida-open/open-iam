package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction

/**
 * Sicht auf das gebundene Double von `RecordStore`: Sie reicht jeden Aufruf an [inner] weiter und hält Operation,
 * Tabelle, Schlüssel und Sperrart in [calls] fest. Mit [lostUpdate] bzw. [lostInsert] meldet `update` bzw.
 * `insertIfAbsent` einen verlorenen Compare-and-Set, ohne das Double zu ändern.
 */
internal class RecordSicht(private val inner: RecordStore) : RecordStore by inner {
    data class Call(val operation: String, val table: String, val key: List<RecordValue>, val lock: LockMode?)

    val calls = mutableListOf<Call>()
    var lostUpdate = false
    var lostInsert = false

    /** Die Aufrufe von `get` mit einer Sperre, je Tabelle und Sperrart in ihrer Reihenfolge. */
    fun locks(): List<Pair<String, LockMode>> =
        calls.filter { it.operation == "get" && it.lock != LockMode.NONE }.map { it.table to checkNotNull(it.lock) }

    override fun get(
        tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
    ): Record? {
        calls += Call("get", table, key, lock)
        return inner.get(tx, tenantId, table, key, lock)
    }

    override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
        calls += Call("insert", table, emptyList(), null)
        inner.insert(tx, tenantId, table, record)
    }

    override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean {
        calls += Call("insertIfAbsent", table, emptyList(), null)
        return !lostInsert && inner.insertIfAbsent(tx, tenantId, table, record)
    }

    override fun update(
        tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record, changes: Record,
    ): Boolean {
        calls += Call("update", table, key, null)
        return !lostUpdate && inner.update(tx, tenantId, table, key, expected, changes)
    }

    override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
        calls += Call("find", table, emptyList(), query.lock)
        return inner.find(tx, tenantId, table, query)
    }
}
