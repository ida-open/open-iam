package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Step
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Vormerkungen zum verbrauchsfreien Empfang und zur Aufnahme einer Instanz nach SPEC-462 Nr. 6. */
internal class ProcessAwaiting(
    private val records: RecordStore,
    private val clock: Clock,
    private val retention: Duration,
    private val batchSize: Int,
) {
    fun lock(tx: Transaction, tenantId: TenantId, correlationId: String) {
        records.get(tx, tenantId, CORRELATIONS, listOf(TypedValue.Text(correlationId)), LockMode.EXCLUSIVE)
    }

    fun recorded(tx: Transaction, tenantId: TenantId, eventId: UUID): Boolean =
        records.get(tx, tenantId, EXPECTED, listOf(RecordValue.Uuid(eventId)), LockMode.NONE) != null

    fun record(tx: Transaction, tenantId: TenantId, event: EventTrigger): Boolean =
        records.insertIfAbsent(tx, tenantId, EXPECTED, Record(mapOf(
            "event_id" to RecordValue.Uuid(event.eventId),
            "type" to TypedValue.Text(event.type),
            "change" to event.change?.let { TypedValue.Text(it) },
            "correlation_id" to TypedValue.Text(event.correlationId),
            "occurred_at" to RecordValue.DateTime(event.occurredAt),
            "causes" to TypedValue.Text(CauseSetCodec.write(event.causes)),
            "expires_at" to RecordValue.DateTime(clock.now().plus(retention)),
        )))

    fun forNewInstance(
        tx: Transaction, tenantId: TenantId, trigger: EventTrigger, steps: List<Step>,
    ): List<AwaitedEvent> {
        val relevant = steps.filterIsInstance<Step.WaitForEvent>()
        if (relevant.isEmpty()) return emptyList()
        val now = clock.now()
        val accepted = mutableListOf<AwaitedEvent>()
        var query = RecordQuery(
            CORRELATION_INDEX, equals = listOf(TypedValue.Text(trigger.correlationId)), limit = batchSize,
        )
        do {
            val page = records.find(tx, tenantId, EXPECTED, query)
            for (record in page.records) {
                if ((record.fields["expires_at"] as RecordValue.DateTime).value <= now) continue
                val event = AwaitedEvent.fromRow(record, now)
                if (event.eventId == trigger.eventId || event.occurredAt < trigger.occurredAt) continue
                if (relevant.any(event::matches)) accepted += event
            }
            query = query.copy(after = page.next)
        } while (query.after != null)
        return accepted
    }

    fun cleanup(tx: Transaction, tenantId: TenantId): WorkResult {
        val page = records.find(tx, tenantId, EXPECTED, RecordQuery(
            EXPIRY_INDEX, to = Bound(RecordValue.DateTime(clock.now()), inclusive = true), limit = batchSize,
        ))
        val deleted = page.records.count { row ->
            records.delete(tx, tenantId, EXPECTED, listOf(requireNotNull(row.fields.getValue("event_id"))),
                Record(mapOf("expires_at" to row.fields.getValue("expires_at"))))
        }
        return WorkResult(deleted, page.next != null)
    }

    private companion object {
        const val CORRELATIONS = "blf_process_correlation"
        const val EXPECTED = "blf_expected_event"
        const val CORRELATION_INDEX = "blf_expected_event_correlation"
        const val EXPIRY_INDEX = "blf_expected_event_expiry"
    }
}

/** Ereignismetadaten der Instanz, mit Angabe des verbrauchenden Schritts und ohne Ereignisnutzdaten. */
data class AwaitedEvent(
    val eventId: UUID,
    val type: String,
    val change: String?,
    val occurredAt: Instant,
    val causes: CauseSet,
    val consumedBy: String? = null,
    internal val markedAt: Instant = occurredAt,
) {
    internal fun matches(step: Step.WaitForEvent): Boolean =
        consumedBy == null && type == step.eventType && (step.change == null || change == step.change)

    internal fun fields(): Map<String, Any?> = mapOf(
        "eventId" to eventId.toString(),
        "type" to type,
        "change" to change,
        "occurredAt" to occurredAt.toString(),
        "causes" to JsonReader.read(CauseSetCodec.write(causes)),
        "consumedBy" to consumedBy,
        "markedAt" to markedAt.toString(),
    )

    internal companion object {
        fun from(event: EventTrigger, markedAt: Instant) =
            AwaitedEvent(event.eventId, event.type, event.change, event.occurredAt, event.causes, markedAt = markedAt)

        fun fromRow(row: Record, markedAt: Instant) = AwaitedEvent(
            (row.fields["event_id"] as RecordValue.Uuid).value,
            (row.fields["type"] as TypedValue.Text).value,
            (row.fields["change"] as? TypedValue.Text)?.value,
            (row.fields["occurred_at"] as RecordValue.DateTime).value,
            CauseSetCodec.read((row.fields["causes"] as TypedValue.Text).value),
            markedAt = markedAt,
        )

        fun read(row: Record): List<AwaitedEvent> {
            val json = (row.fields["awaited"] as? RecordValue.Json)?.value ?: return emptyList()
            return (JsonReader.read(json) as List<*>).map { value ->
                val event = value as Map<*, *>
                val occurredAt = Instant.parse(event["occurredAt"] as String)
                AwaitedEvent(UUID.fromString(event["eventId"] as String), event["type"] as String,
                    event["change"] as String?, occurredAt,
                    CauseSetCodec.read(CanonicalJson.write(event["causes"])), event["consumedBy"] as String?,
                    (event["markedAt"] as String?)?.let(Instant::parse) ?: occurredAt)
            }
        }

        fun encode(events: List<AwaitedEvent>) = RecordValue.Json(CanonicalJson.write(events.map(AwaitedEvent::fields)))
    }
}
