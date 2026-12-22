package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.iam.api.DurableMarkLedger
import java.time.Instant

/** Ausstehende Vermerke und deren Ende in der Transaktion ihres Anlasses nach SPEC-362 Nr. 5 a). */
class RecordDurableMarkLedger(private val records: RecordStore) : DurableMarkLedger {
    override fun record(tx: Transaction, tenantId: TenantId, entry: MarkEntry) {
        if (tx.scope != TransactionScope.Tenant(tenantId) || entry.tenantId != tenantId) throw ScopeViolation()
        val key = mapOf("category" to TypedValue.Text(entry.category.name), "mark_id" to TypedValue.Text(entry.markId))
        val at = RecordValue.DateTime(entry.recordedAt)
        val remainder = TypedValue.Integer((entry.recordedAt.nano % NANOS_PER_MICROSECOND).toLong())
        if (entry.op == MarkOp.CLEAR) close(tx, tenantId, entry.category, entry.markId, entry.recordedAt)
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

    override fun close(tx: Transaction, tenantId: TenantId, category: MarkCategory, markId: String, closedAt: Instant) {
        closeOnce(tx, tenantId, category, markId, closedAt)
    }

    /** Wie [close]; wahr, wenn dieser Aufruf den Abschluss geschrieben hat. */
    internal fun closeOnce(tx: Transaction, tenantId: TenantId, category: MarkCategory, markId: String,
        closedAt: Instant): Boolean {
        if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
        return records.insertIfAbsent(tx, tenantId, CLOSED, Record(mapOf(
            "category" to TypedValue.Text(category.name), "mark_id" to TypedValue.Text(markId),
            "closed_at" to RecordValue.DateTime(closedAt),
            "closed_at_submicro" to TypedValue.Integer((closedAt.nano % NANOS_PER_MICROSECOND).toLong()))))
    }

    /** Vollständiger Rückstand der Vermerke aus der Datenhaltung. */
    internal fun pendingCount(tx: Transaction, tenantId: TenantId): Long =
        records.count(tx, tenantId, PENDING, RecordQuery(limit = 1))

    /** Eine begrenzte, nach Entstehungszeit geordnete Seite von bereits festgeschriebenen Merkmalen. */
    internal fun pending(tx: Transaction, tenantId: TenantId, limit: Int): List<MarkEntry> =
        records.find(tx, tenantId, PENDING, RecordQuery(index = PENDING_INDEX, limit = limit)).records.map { row ->
            val fields = row.fields
            val at = (fields.getValue("recorded_at") as RecordValue.DateTime).value
            val nanos = (fields.getValue("recorded_at_submicro") as TypedValue.Integer).value
            MarkEntry(tenantId, MarkCategory.valueOf((fields.getValue("category") as TypedValue.Text).value),
                (fields.getValue("mark_id") as TypedValue.Text).value,
                MarkOp.valueOf((fields.getValue("op") as TypedValue.Text).value),
                (fields["payload"] as? TypedValue.Text)?.value, at.plusNanos(nanos))
        }

    /** Bucht genau den bestätigten fachlichen Eintrag aus. ClosedMark bleibt dauerhaft gespeichert. */
    internal fun confirm(tx: Transaction, tenantId: TenantId, entry: MarkEntry) {
        if (tx.scope != TransactionScope.Tenant(tenantId) || entry.tenantId != tenantId) throw ScopeViolation()
        val key = listOf(TypedValue.Text(entry.category.name), TypedValue.Text(entry.markId),
            TypedValue.Text(entry.op.name), TypedValue.Text(Sha256.hex(entry.payload.orEmpty())))
        records.delete(tx, tenantId, PENDING, key, Record(emptyMap()))
    }

    private companion object {
        const val NANOS_PER_MICROSECOND = 1_000
        const val CLOSED = "iam_closed_mark"
        const val PENDING = "iam_mark_pending"
        const val PENDING_INDEX = "iam_mark_pending_recorded_at"
    }
}
