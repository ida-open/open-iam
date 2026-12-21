package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.iam.api.DurableMarkLedger

/** Ausstehende Vermerke und deren Ende in der Transaktion ihres Anlasses nach SPEC-362 Nr. 5 a). */
class RecordDurableMarkLedger(private val records: RecordStore) : DurableMarkLedger {
    override fun record(tx: Transaction, tenantId: TenantId, entry: MarkEntry) {
        if (tx.scope != TransactionScope.Tenant(tenantId) || entry.tenantId != tenantId) throw ScopeViolation()
        val key = mapOf("category" to TypedValue.Text(entry.category.name), "mark_id" to TypedValue.Text(entry.markId))
        val at = RecordValue.DateTime(entry.recordedAt)
        val remainder = TypedValue.Integer((entry.recordedAt.nano % NANOS_PER_MICROSECOND).toLong())
        if (entry.op == MarkOp.CLEAR) {
            val closed = Record(key + mapOf("closed_at" to at, "closed_at_submicro" to remainder))
            records.insertIfAbsent(tx, tenantId, CLOSED, closed)
        }
        val pending = key + mapOf(
            "op" to TypedValue.Text(entry.op.name),
            "payload_digest" to TypedValue.Text(Sha256.hex(entry.payload.orEmpty())),
            "payload" to entry.payload?.let(TypedValue::Text),
            "recorded_at" to at,
            "recorded_at_submicro" to remainder,
        )
        records.insertIfAbsent(tx, tenantId, PENDING, Record(pending))
    }

    override fun closed(tx: Transaction, tenantId: TenantId, category: MarkCategory, markId: String): Boolean {
        if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
        val key = listOf(TypedValue.Text(category.name), TypedValue.Text(markId))
        return records.get(tx, tenantId, CLOSED, key, LockMode.SHARED) != null
    }

    private companion object {
        const val NANOS_PER_MICROSECOND = 1_000
        const val CLOSED = "iam_closed_mark"
        const val PENDING = "iam_mark_pending"
    }
}
