package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PseudonymizationRunKind
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.PseudonymizationRunView
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID

/** Übernahme und Fortschritt verwenden die Lease-Version des gelesenen Stands (SPEC-241 Nr. 2). */
internal class PseudonymizationJobs(private val records: RecordStore) {
    fun read(tx: Transaction, tenant: TenantId, id: UUID, lock: LockMode = LockMode.NONE): Record? =
        records.get(tx, tenant, TABLE, listOf(RecordValue.Uuid(id)), lock)

    fun page(tx: Transaction, tenant: TenantId, after: UUID?, limit: Int) = records.find(
        tx, tenant, TABLE,
        RecordQuery(after = after?.let { RecordCursor(listOf(RecordValue.Uuid(it))) }, limit = limit),
    )

    /** Ein zurückgestellter Tresorlauf versperrt den fälligen Gruppen hinter ihm nicht den Weg. */
    fun due(tx: Transaction, tenant: TenantId, now: Instant): Record? {
        for (status in listOf(PseudonymizationRunStatus.PENDING, PseudonymizationRunStatus.RUNNING)) {
            var next: RecordCursor? = null
            do {
                val query = RecordQuery(
                    index = DUE, equals = listOf(TypedValue.Text(status.name)), after = next, limit = PAGE,
                )
                val page = records.find(tx, tenant, TABLE, query)
                page.records.firstOrNull { ready(it, now) }?.let { return it }
                next = page.next
            } while (next != null)
        }
        return null
    }

    private fun ready(row: Record, now: Instant): Boolean {
        val until = (row.fields["lease_until"] as RecordValue.DateTime?)?.value
        return (until ?: row.instant("next_run_at")) <= now
    }

    fun update(tx: Transaction, tenant: TenantId, before: Record, changes: Map<String, RecordValue?>): Boolean =
        records.update(
            tx, tenant, TABLE, listOf(before.fields.getValue("run_id")!!),
            Record(before.fields.filterKeys { it in setOf("lease_version", "status", "lease_until") }),
            Record(changes),
        )

    companion object {
        const val TABLE = "blf_pseudonymization_run"
        private const val DUE = "blf_pseudonymization_run_due"
        private const val PAGE = 100
    }
}

internal fun Record.text(column: String): String = (fields.getValue(column) as TypedValue.Text).value

internal fun Record.countOf(column: String): Long = (fields.getValue(column) as TypedValue.Integer).value

internal fun Record.instant(column: String): Instant = (fields.getValue(column) as RecordValue.DateTime).value

internal fun Record.runId(): UUID = (fields.getValue("run_id") as RecordValue.Uuid).value

internal fun Record.runView() = PseudonymizationRunView(
    runId(), PseudonymizationRunKind.valueOf(text("kind")), text("type_id"), text("attribute_id"),
    (fields["seal_key_id"] as TypedValue.Text?)?.value, PseudonymizationRunStatus.valueOf(text("status")),
    countOf("processed"), (fields["total"] as TypedValue.Integer?)?.value, instant("started_at"),
    (fields["destroyed_key_id"] as TypedValue.Text?)?.value, (fields["unreadable"] as TypedValue.Integer?)?.value,
)

internal fun Record.opened(): Long = (fields["opened_count"] as TypedValue.Integer?)?.value ?: 0L
