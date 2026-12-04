package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.time.Instant
import java.util.UUID

/*
 * Hilfen der Fälle von `OutboxStore`: bilden Zeilen und lesen den Zustand eines Mandanten über die Operationen des
 * Ports und die Mittel des Aufrufers (`OutboxRows`).
 */

internal val OUTBOX_AT: Instant = Instant.parse("2030-01-02T03:04:05.123456Z")
internal val OUTBOX_FUTURE: Instant = Instant.parse("2040-01-01T00:00:00Z")
internal const val OUTBOX_LIMIT = 100

internal val OUTBOX_CAUSES: CauseSet =
    CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp", "contract-principal")))

/** Eine Zeile mit allen Feldern; [body] bestimmt auch den Prüfwert, damit jede Zeile eine eigene trägt. */
internal fun outboxEntry(
    eventId: UUID,
    body: String,
    occurredAt: Instant = OUTBOX_AT,
    handledAt: Instant? = null,
) = OutboxEntry(
    eventId = eventId,
    aggregateId = contractId(900 + eventId.leastSignificantBits),
    occurredAt = occurredAt,
    type = "contract.event.v1",
    key = "key-${eventId.leastSignificantBits}",
    headers = mapOf("h1" to "v1", "h2" to "v2"),
    traceContext = TraceContext("00-0af7651916cd43dd8448eb211c80319c-b7ad6b7169203331-01", "vendor=1"),
    body = body.toByteArray(),
    messageDigest = "digest-$body",
    causes = OUTBOX_CAUSES,
    handledAt = handledAt,
)

/** Die Felder einer Zeile als Wert, damit zwei Zeilen vergleichbar sind (`OutboxEntry` trägt ein `ByteArray`). */
internal data class OutboxView(
    val eventId: UUID,
    val aggregateId: UUID,
    val occurredAt: Instant,
    val type: String,
    val key: String,
    val headers: Map<String, String>,
    val traceContext: TraceContext?,
    val body: List<Byte>,
    val messageDigest: String,
    val causes: CauseSet,
    val handledAt: Instant?,
)

internal fun OutboxEntry.view() = OutboxView(
    eventId, aggregateId, occurredAt, type, key, headers, traceContext, body.toList(), messageDigest, causes, handledAt,
)

internal fun List<OutboxEntry>.views() = map { it.view() }

internal fun OutboxEntry.position() = OutboxPosition(occurredAt, eventId)

internal fun OutboxStoreSubject.append(tenantId: TenantId, vararg entries: OutboxEntry) =
    unitOfWork.inTenant(tenantId) { tx -> entries.forEach { store.append(tx, tenantId, it) } }

internal fun OutboxStoreSubject.unsent(tenantId: TenantId, after: OutboxPosition? = null, limit: Int = OUTBOX_LIMIT) =
    unitOfWork.read(tenantId) { tx -> store.unsent(tx, tenantId, after, limit) }

internal fun OutboxStoreSubject.unhandled(tenantId: TenantId, limit: Int = OUTBOX_LIMIT) =
    unitOfWork.read(tenantId) { tx -> store.unhandled(tx, tenantId, limit) }

internal fun OutboxStoreSubject.traceOf(tenantId: TenantId, eventId: UUID): OutboxTrace? =
    unitOfWork.read(tenantId) { tx -> store.trace(tx, tenantId, eventId) }

internal fun OutboxStoreSubject.markHandled(tenantId: TenantId, eventId: UUID, at: Instant) =
    unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx -> store.markHandled(tx, tenantId, eventId, at) }

internal fun OutboxStoreSubject.markSent(tenantId: TenantId, eventId: UUID, at: Instant) =
    unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx -> store.markSent(tx, tenantId, eventId, at) }

internal fun OutboxStoreSubject.purgeSent(tenantId: TenantId, sentUntil: Instant, limit: Int) =
    unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx -> store.purgeSent(tx, tenantId, sentUntil, limit) }

/** Sammelt `unsent` in Seiten zu [size] ab `after = null`, bis eine leer ist; keine Seite hat mehr als [size]. */
internal fun OutboxStoreSubject.collectUnsent(tenantId: TenantId, size: Int): List<OutboxEntry> = buildList {
    var after: OutboxPosition? = null
    repeat(MAX_PAGE_CALLS) {
        val next = unsent(tenantId, after, size)
        oracle(next.size <= size) { "eine Seite von unsent mit limit $size trägt ${next.size} Zeilen ($tenantId)" }
        if (next.isEmpty()) return@buildList
        addAll(next)
        after = next.last().position()
    }
    throw ContractViolation("die Seiten von unsent enden nicht nach $MAX_PAGE_CALLS Abrufen ($tenantId)")
}

/** Ruft `eraseTenant` mit [limit], bis es 0 nennt; jede Zahl ist höchstens [limit]. */
internal fun OutboxStoreSubject.drain(tenantId: TenantId, limit: Int): List<Int> = buildList {
    repeat(MAX_PAGE_CALLS) {
        val erased = unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
            store.eraseTenant(tx, tenantId, limit)
        }
        oracle(erased <= limit) { "eraseTenant mit limit $limit nannte $erased" }
        add(erased)
        if (erased == 0) return@buildList
    }
    throw ContractViolation("eraseTenant nennt nach $MAX_PAGE_CALLS Aufrufen weiter Zeilen")
}

/** Der Zustand der Zeilen [ids] eines Mandanten, wie ihn die Operationen und die Mittel des Aufrufers zeigen. */
internal data class OutboxStand(
    val entries: List<OutboxView>,
    val traces: List<OutboxTrace?>,
    val content: List<Boolean>,
    val unsent: List<OutboxView>,
)

internal fun OutboxStoreSubject.stand(tenantId: TenantId, ids: List<UUID>) = OutboxStand(
    rows.entries(tenantId).views().sortedBy { it.eventId }, ids.map { traceOf(tenantId, it) },
    ids.map { rows.carriesContent(tenantId, it) }, unsent(tenantId).views(),
)
