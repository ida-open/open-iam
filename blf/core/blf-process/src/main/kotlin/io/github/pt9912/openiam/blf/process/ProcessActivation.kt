package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.PackageLoad
import io.github.pt9912.openiam.blf.model.ProcessStateFacts
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.DefinitionKey
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.KnownSequence
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Marker
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.MarkerKey
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Origin
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.Processing
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.StandKey
import java.time.Instant

/** Persistente Wirkbeginne und Abbruchfestlegungen. Aktivierung und Ausführung verwenden die Katalogsperre. */
internal class ProcessActivation(
    private val records: RecordStore,
    private val catalog: CatalogView,
    private val groupSize: Int,
) {
    fun activated(publication: RegularPublication) {
        val tx = publication.tx
        val tenantId = publication.tenantId
        requireScope(tx, tenantId)
        val ref = publication.stand.stand
        val packageContent = PackageLoad.read(
            publication.stand.canonical, RejectedStand(ref.packageId, ref.version, ref.digest), null,
        ).content
        val key = StandKey(tenantId.value, ref.packageId, ref.version, ref.digest)
        val effectiveBefore = effectiveRows(tx, tenantId, key.packageId())
        val marksBefore = markers(tx, tenantId, key.packageId())
        val expectedEffective = ProcessStateFacts.effectiveAfter(
            beginnings(effectiveBefore), packageContent.processes.map { it.id }, publication.activatedAt,
        )
        val origin = Origin(
            publication.activatedAt, publication.actor, setOf(CauseOrigin.PROCESS_ABORT),
            publication.causes.actors, publication.causes.unknown,
        )

        val expectedMarks = ProcessStateFacts.markersAfter(marksBefore, key, ref.sequence, packageContent.processAborts, origin)
        applyEffective(tx, tenantId, key.packageId(), effectiveBefore, expectedEffective)
        (expectedMarks.keys - marksBefore.keys).forEach { changed ->
            records.insert(tx, tenantId, ABORT, markerRecord(expectedMarks.getValue(changed)))
        }
        if (beginnings(effectiveRows(tx, tenantId, key.packageId())) != expectedEffective ||
            markers(tx, tenantId, key.packageId()) != expectedMarks
        ) invalidSource()
    }

    /** Vollständige Paketzeilen desselben tatsächlich gesperrten Lesestands. */
    private fun packageRows(tx: Transaction, tenantId: TenantId, table: String, packageId: String): List<Record> {
        var query = RecordQuery(equals = listOf(text(packageId)), limit = groupSize)
        val count = records.count(tx, tenantId, table, query)
        val rows = mutableListOf<Record>()
        val cursors = mutableSetOf<RecordCursor>()
        do {
            val page = records.find(tx, tenantId, table, query)
            if (page.records.any { value(it, "package_id") != packageId }) invalidSource()
            rows += page.records
            if (rows.size.toLong() > count) invalidSource()
            page.next?.let { if (!cursors.add(it)) invalidSource() }
            query = query.copy(after = page.next)
        } while (query.after != null)
        if (rows.size.toLong() != count) invalidSource()
        return rows
    }

    private fun effectiveRows(tx: Transaction, tenantId: TenantId, packageId: String): Map<String, Record> {
        val rows = packageRows(tx, tenantId, EFFECTIVE, packageId)
        val keyed = rows.associateBy { value(it, "definition_id") }
        if (keyed.size != rows.size) invalidSource()
        return keyed
    }

    private fun beginnings(rows: Map<String, Record>): Map<String, Instant> =
        rows.mapValues { (_, row) -> Instant.parse(value(row, "effective_from")) }

    private fun markers(tx: Transaction, tenantId: TenantId, packageId: String): Map<MarkerKey, Marker> {
        val rows = packageRows(tx, tenantId, ABORT, packageId)
        val keyed = rows.map { markerFromRow(tenantId, it) }.associateBy { it.key() }
        if (keyed.size != rows.size) invalidSource()
        return keyed
    }

    private fun applyEffective(
        tx: Transaction, tenantId: TenantId, packageId: String, before: Map<String, Record>, expected: Map<String, Instant>,
    ) {
        (before.keys - expected.keys).forEach { id ->
            val key = listOf(text(packageId), text(id))
            if (!records.delete(tx, tenantId, EFFECTIVE, key, before.getValue(id))) conflict()
        }
        (expected.keys - before.keys).forEach { id ->
            records.insert(tx, tenantId, EFFECTIVE, Record(mapOf(
                "package_id" to text(packageId), "definition_id" to text(id),
                "effective_from" to text(expected.getValue(id).toString()),
            )))
        }
    }

    /** Kontinuierlicher Wirkbeginn der tatsächlich aktiven Prozesskennung (SPEC-005 Nr. 6). */
    fun effectiveFrom(tx: Transaction, tenantId: TenantId, packageId: String, definitionId: String): Instant {
        requireScope(tx, tenantId)
        val row = records.get(tx, tenantId, EFFECTIVE, listOf(text(packageId), text(definitionId)), LockMode.NONE)
            ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "$packageId/$definitionId: Wirkbeginn fehlt")
        if (value(row, "package_id") != packageId || value(row, "definition_id") != definitionId) invalidSource()
        return Instant.parse(value(row, "effective_from"))
    }

    fun effective(tx: Transaction, tenantId: TenantId, packageId: String, definitionId: String, occurredAt: Instant): Boolean =
        occurredAt >= effectiveFrom(tx, tenantId, packageId, definitionId)

    sealed interface Decision {
        data object Clear : Decision
        data object Unresolved : Decision
        data class Marked(val abort: Abort) : Decision
    }

    /** Erste zutreffende Festlegung; fehlende Metadaten bei vorhandener Festlegung lassen die Entscheidung offen. */
    fun abortFor(tx: Transaction, instance: ProcessInstance): Decision = when (val disposition = disposition(tx, instance)) {
        is ProcessStateFacts.Clear -> Decision.Clear
        is ProcessStateFacts.Unresolved -> Decision.Unresolved
        is ProcessStateFacts.Marked -> Decision.Marked(abort(disposition.marker()))
    }

    fun disposition(tx: Transaction, instance: ProcessInstance): ProcessStateFacts.Disposition {
        requireScope(tx, instance.tenantId)
        val key = StandKey(instance.tenantId.value, instance.packageId, instance.definitionVersion, instance.packageDigest)
        val prefix = listOf(text(instance.packageId), text(instance.definitionId))
        val first = markerAt(tx, instance.tenantId, RecordQuery(equals = prefix, limit = 1))
        val sequence = if (first == null) null else catalog.activatedSequence(
            tx, instance.tenantId, instance.packageId, instance.definitionVersion, instance.packageDigest,
        )?.let { KnownSequence(key, it) }
        val above = sequence?.let {
            val query = RecordQuery(equals = prefix, from = Bound(TypedValue.Integer(it.sequence()), false), limit = 1)
            markerAt(tx, instance.tenantId, query)
        }
        return try {
            ProcessStateFacts.disposition(key, instance.definitionId, first, sequence, above)
        } catch (_: IllegalArgumentException) {
            invalidSource()
        }
    }

    private fun markerAt(tx: Transaction, tenantId: TenantId, query: RecordQuery): Marker? {
        val rows = records.find(tx, tenantId, ABORT, query).records
        if (rows.size > 1) invalidSource()
        return rows.singleOrNull()?.let { markerFromRow(tenantId, it) }
    }

    /** Noch abzuarbeitende Abbruchfestlegung aus der dauerhaften Vormerkung. */
    fun pending(tx: Transaction, tenantId: TenantId): Abort? {
        val query = RecordQuery(index = PENDING_INDEX, equals = listOf(text("PENDING")), limit = 1)
        return markerAt(tx, tenantId, query)?.let { marker ->
            if (marker.processing() != Processing.PENDING) invalidSource()
            abort(marker)
        }
    }

    /** Sobald keine betroffene Instanz mehr läuft, bleibt die Entscheidung als Historie erhalten. */
    fun drainPending(tx: Transaction, tenantId: TenantId) {
        while (true) {
            val abort = pending(tx, tenantId) ?: return
            drained(tx, tenantId, abort)
        }
    }

    private fun drained(tx: Transaction, tenantId: TenantId, abort: Abort) {
        val key = listOf(text(abort.packageId), text(abort.definitionId), TypedValue.Integer(abort.belowSequence))
        val updated = records.update(
            tx, tenantId, ABORT, key, Record(mapOf("pending" to text("PENDING"))),
            Record(mapOf("pending" to text("DRAINED"))),
        )
        if (!updated) conflict()
    }

    data class Abort(
        val packageId: String, val definitionId: String, val belowSequence: Long,
        val activatedAt: Instant, val actor: Actor, val causes: CauseSet,
    )

    private fun markerFromRow(tenantId: TenantId, row: Record): Marker {
        val definition = DefinitionKey(tenantId.value, value(row, "package_id"), value(row, "definition_id"))
        val marker = MarkerKey(definition, (row.fields["below_sequence"] as TypedValue.Integer).value)
        val actor = Actor(value(row, "actor_issuer"), value(row, "actor_principal_id"))
        val causes = CauseSetCodec.read(value(row, "causes"))
        val origin = Origin(Instant.parse(value(row, "activated_at")), actor, causes.origins, causes.actors, causes.unknown)
        return Marker(marker, origin, Processing.valueOf(value(row, "pending")))
    }

    private fun markerRecord(marker: Marker): Record {
        val key = marker.key()
        val origin = marker.origin()
        return Record(mapOf(
            "package_id" to text(key.definition().packageId()), "definition_id" to text(key.definition().definitionId()),
            "below_sequence" to TypedValue.Integer(key.belowSequence()),
            "activated_at" to text(origin.activatedAt().toString()),
            "actor_issuer" to text(origin.actor().issuer), "actor_principal_id" to text(origin.actor().principalId),
            "causes" to text(CauseSetCodec.write(causes(origin))), "pending" to text(marker.processing().name),
        ))
    }

    private fun abort(marker: Marker) = Abort(
        marker.key().definition().packageId(), marker.key().definition().definitionId(), marker.key().belowSequence(),
        marker.origin().activatedAt(), marker.origin().actor(), causes(marker.origin()),
    )

    private fun causes(origin: Origin) = CauseSet.of(origin.origins(), origin.actors(), origin.unknown())

    private fun requireScope(tx: Transaction, tenantId: TenantId) {
        if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
    }

    private fun value(row: Record, column: String) = (row.fields.getValue(column) as TypedValue.Text).value
    private fun text(value: String) = TypedValue.Text(value)
    private fun conflict(): Nothing = throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    private fun invalidSource(): Nothing = throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)

    companion object {
        const val EFFECTIVE = "blf_process_effective"
        const val ABORT = "blf_process_abort"
        const val PENDING_INDEX = "blf_process_abort_pending"
    }
}
