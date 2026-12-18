package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AssignmentRevision
import java.util.UUID

/**
 * Versionszähler von Identitäten in der Transaktion des Schreibers (SPEC-341 Nr. 9 und Nr. 11 b) und c)). [lock] sperrt
 * je Schlüssel mit `get` und `EXCLUSIVE`, das den Schlüssel auch ohne Datensatz sperrt (SPEC-446 Nr. 3 d)).
 */
class RecordAssignmentRevision(private val records: RecordStore) : AssignmentRevision {
    override fun lock(tx: Transaction, tenantId: TenantId, identityIds: List<UUID>) {
        requireIdentityScope(tx, tenantId)
        ordered(identityIds).forEach { id ->
            records.get(tx, tenantId, TABLE, key(id), LockMode.EXCLUSIVE)
        }
    }

    override fun advance(tx: Transaction, tenantId: TenantId, identityIds: List<UUID>) {
        requireIdentityScope(tx, tenantId)
        ordered(identityIds).forEach { id ->
            val key = key(id)
            advanceRevision(records, tx, tenantId, TABLE, key, mapOf("identity_id" to key.single()))
        }
    }

    private fun ordered(identityIds: List<UUID>) = identityIds.distinct().sortedBy(UUID::toString)

    private fun key(identityId: UUID) = listOf(RecordValue.Uuid(identityId))

    private companion object {
        const val TABLE = "iam_assignment_revision"
    }
}

internal fun advanceRevision(
    records: RecordStore, tx: Transaction, tenantId: TenantId, table: String, key: List<RecordValue>,
    initialFields: Map<String, RecordValue> = emptyMap(),
) {
    val current = records.get(tx, tenantId, table, key, LockMode.EXCLUSIVE)
    val version = current?.fields?.get("revision") as TypedValue.Integer?
    val next = TypedValue.Integer(Math.addExact(version?.value ?: 0L, 1L))
    val updated = if (current == null) {
        records.insertIfAbsent(tx, tenantId, table, Record(initialFields + ("revision" to next)))
    } else {
        records.update(tx, tenantId, table, key, Record(mapOf("revision" to checkNotNull(version))),
            Record(mapOf("revision" to next)))
    }
    if (!updated) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
}
