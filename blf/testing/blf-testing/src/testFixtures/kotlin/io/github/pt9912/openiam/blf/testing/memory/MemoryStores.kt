package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RecalculationStoreBlocks
import io.github.pt9912.openiam.blf.api.RecalculationStoreInputs
import io.github.pt9912.openiam.blf.api.RecalculationStoreStands
import io.github.pt9912.openiam.blf.api.RecalculationStoreJobs
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.testing.OutboxRows
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

internal fun Transaction.memory() = (this as MemoryTransaction).also { it.requireOpen() }

/** Bricht die Transaktion ab und liefert [failure], mit dem die Operation endet (SPEC-441 Nr. 2 a)). */
internal fun <T : Throwable> Transaction.aborting(failure: T): T = (this as MemoryTransaction).abort(failure)

/** `unhandled` kennt kein `after`; allein `limit` trägt eine eingespielte Verletzung. */
private val UNHANDLED_PAGING = Paging(
    Defect.OUTBOX_UNHANDLED_IGNORES_LIMIT, Defect.OUTBOX_UNHANDLED_IGNORES_LIMIT, Defect.OUTBOX_UNHANDLED_IGNORES_LIMIT,
)

/**
 * Zeile der Outbox im Speicher. [content] ist die Zeile mit Nutzinhalt (ohne `handledAt`, das [handledAt] führt) und
 * fehlt nach dem Versand und bei einer Zeile ohne gültiges `CauseSet`; [causes] fehlt bei dieser.
 */
private class OutboxRow(
    val tenantId: TenantId,
    val eventId: UUID,
    val occurredAt: Instant,
    val causes: CauseSet?,
    val messageDigest: String?,
    val content: OutboxEntry?,
    val handledAt: Instant? = null,
    val sentAt: Instant? = null,
) {
    fun copy(
        causes: CauseSet? = this.causes,
        messageDigest: String? = this.messageDigest,
        content: OutboxEntry? = this.content,
        handledAt: Instant? = this.handledAt,
        sentAt: Instant? = this.sentAt,
    ) = OutboxRow(tenantId, eventId, occurredAt, causes, messageDigest, content, handledAt, sentAt)

    fun position() = OutboxPosition(occurredAt, eventId)

    fun entry(withHandledAt: Boolean = true): OutboxEntry? = content?.let {
        OutboxEntry(
            it.eventId, it.aggregateId, occurredAt, it.type, it.key, it.headers, it.traceContext, it.body,
            it.messageDigest, it.causes, if (withHandledAt) handledAt else null,
        )
    }

    /** Eine Zeile ohne Nutzinhalt als Eintrag mit leeren Feldern. */
    fun hollow(): OutboxEntry? = causes?.let {
        OutboxEntry(
            eventId, eventId, occurredAt, "", "", emptyMap(), null, ByteArray(0), messageDigest.orEmpty(), it,
            handledAt,
        )
    }
}

/**
 * `OutboxStore` im Speicher. Eine Zeile ohne gültiges `CauseSet` hat in `unsent` und `unhandled` keinen Eintrag und ist
 * allein über `trace` lesbar; `purgeSent` entfernt Zeilen mit `sentAt` nicht nach `sentUntil`.
 */
class MemoryOutboxStore(private val database: MemoryDatabase) : OutboxStore {
    private val defect = database.defect

    private fun key(tenantId: TenantId, eventId: UUID) = Key("outbox", tenantId.value, eventId)

    private fun rowsOf(tx: Transaction, tenantId: TenantId, ignoreTenant: Boolean) =
        tx.memory().entries("outbox").entries.filter { ignoreTenant || it.key.tenant == tenantId.value }
            .map { it.key to it.value as OutboxRow }

    private fun lookup(tx: Transaction, tenantId: TenantId, eventId: UUID, ignoreTenant: Boolean) =
        rowsOf(tx, tenantId, ignoreTenant).firstOrNull { it.second.eventId == eventId }

    private fun target(tx: Transaction, tenantId: TenantId, eventId: UUID, firstRow: Defect) =
        if (defect == firstRow) {
            rowsOf(tx, tenantId, false).minWithOrNull { left, right ->
                order().compare(left.second.position(), right.second.position())
            }
        } else {
            lookup(tx, tenantId, eventId, defect == Defect.IGNORES_TENANT_WRITE)
        }

    private fun unknown(): Boolean {
        check(defect != Defect.OUTBOX_MARK_UNKNOWN_THROWS) { "unbekannte eventId" }
        return false
    }

    override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        tx.checkScope(defect, tenantId)
        val stored = if (defect == Defect.CHANGES_VALUE) {
            entry.withBody(entry.body.copyOf(entry.body.size - 1))
        } else {
            entry
        }
        val row = OutboxRow(tenantId, entry.eventId, storedTime(entry.occurredAt), entry.causes, entry.messageDigest, stored)
        if (defect == Defect.IGNORES_TENANT_WRITE) {
            val same = rowsOf(tx, tenantId, true).filter { it.second.eventId == entry.eventId }
            same.forEach { tx.memory().remove(it.first) }
        }
        tx.memory().put(key(tenantId, entry.eventId), row)
    }

    private fun storedTime(time: Instant): Instant =
        if (defect == Defect.OUTBOX_TIMES_IN_MICROS) time.truncatedTo(ChronoUnit.MICROS) else time

    private fun OutboxEntry.withBody(body: ByteArray) = OutboxEntry(
        eventId, aggregateId, occurredAt, type, key, headers, traceContext, body, messageDigest, causes, handledAt,
    )

    private fun order(): Comparator<OutboxPosition> {
        val ids = uuidOrder(defect)
        val ascending = Comparator<OutboxPosition> { left, right ->
            val byTime = left.occurredAt.compareTo(right.occurredAt)
            if (byTime != 0) byTime else ids.compare(left.eventId, right.eventId)
        }
        return if (defect == Defect.OUTBOX_UNSENT_NEWEST_FIRST) ascending.reversed() else ascending
    }

    private fun pending(
        rows: List<OutboxRow>,
        after: OutboxPosition?,
        limit: Int,
        paging: Paging = LIST_PAGING,
    ): List<OutboxEntry> {
        val byTime = defect == Defect.OUTBOX_UNSENT_AFTER_BY_TIME && after != null
        val candidates = if (byTime) rows.filter { it.occurredAt.isAfter(after!!.occurredAt) } else rows
        val from = after.takeUnless { byTime }
        val page = candidates.pageAfter(OutboxRow::position, order(), from, limit, defect, paging)
        return page.mapNotNull { it.entry(defect != Defect.OUTBOX_UNSENT_DROPS_HANDLED_AT) ?: it.hollow() }
    }

    override fun unsent(tx: Transaction, tenantId: TenantId, after: OutboxPosition?, limit: Int): List<OutboxEntry> {
        tx.checkScope(defect, tenantId)
        val rows = rowsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).map { it.second }
            .filter { it.sentAt == null && it.content != null }
            .filter { defect != Defect.OUTBOX_UNSENT_SKIPS_HANDLED || it.handledAt == null }
        return pending(rows, after, limit)
    }

    override fun unhandled(tx: Transaction, tenantId: TenantId, limit: Int): List<OutboxEntry> {
        tx.checkScope(defect, tenantId)
        val rows = rowsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).map { it.second }
            .filter { it.content != null || defect == Defect.OUTBOX_UNHANDLED_IGNORES_SENT }
            .filter { defect == Defect.OUTBOX_UNHANDLED_IGNORES_SENT || it.sentAt == null }
            .filter { defect == Defect.OUTBOX_UNHANDLED_IGNORES_HANDLED || it.handledAt == null }
        return pending(rows, null, limit, UNHANDLED_PAGING)
    }

    override fun markHandled(tx: Transaction, tenantId: TenantId, eventId: UUID, handledAt: Instant): Boolean {
        tx.checkScope(defect, tenantId)
        val (key, row) = target(tx, tenantId, eventId, Defect.OUTBOX_MARK_HANDLED_FIRST_ROW) ?: return unknown()
        val again = row.handledAt != null
        if (again && defect != Defect.OUTBOX_HANDLED_AGAIN_OVERWRITES) {
            return defect == Defect.OUTBOX_HANDLED_AGAIN_TRUE
        }
        tx.memory().put(key, row.copy(handledAt = storedTime(handledAt)))
        return !again
    }

    override fun markSent(tx: Transaction, tenantId: TenantId, eventId: UUID, sentAt: Instant): Boolean {
        tx.checkScope(defect, tenantId)
        val (key, row) = target(tx, tenantId, eventId, Defect.OUTBOX_MARK_SENT_FIRST_ROW) ?: return unknown()
        val again = row.sentAt != null
        if (again && defect != Defect.OUTBOX_SENT_AGAIN_OVERWRITES) return defect == Defect.OUTBOX_SENT_AGAIN_TRUE
        tx.memory().put(
            key,
            row.copy(
                sentAt = storedTime(sentAt),
                content = keptContent(row),
                messageDigest = row.messageDigest.takeUnless { defect == Defect.OUTBOX_SENT_DROPS_DIGEST },
                causes = row.causes.takeUnless { defect == Defect.OUTBOX_SENT_DROPS_CAUSES },
            ),
        )
        return !again
    }

    /** Vom Nutzinhalt bleibt nach `markSent` nichts, außer die eingespielte Verletzung lässt etwas stehen. */
    private fun keptContent(row: OutboxRow): OutboxEntry? {
        val content = row.content ?: return null
        fun hollow(headers: Map<String, String>, trace: TraceContext?) = OutboxEntry(
            content.eventId, content.eventId, content.occurredAt, "", "", headers, trace, ByteArray(0),
            content.messageDigest, content.causes,
        )
        return when (defect) {
            Defect.OUTBOX_SENT_KEEPS_CONTENT -> content
            Defect.OUTBOX_SENT_KEEPS_HEADERS -> hollow(content.headers, null)
            Defect.OUTBOX_SENT_KEEPS_TRACE_CONTEXT -> hollow(emptyMap(), content.traceContext)
            else -> null
        }
    }

    override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? {
        tx.checkScope(defect, tenantId)
        val found = if (defect == Defect.OUTBOX_TRACE_IGNORES_EVENT) {
            rowsOf(tx, tenantId, false).minWithOrNull { left, right ->
                order().compare(left.second.position(), right.second.position())
            }
        } else {
            lookup(tx, tenantId, eventId, defect == Defect.IGNORES_TENANT_READ)
        }
        val row = found?.second ?: return null
        if (row.causes == null && defect == Defect.OUTBOX_TRACE_NULL_WITHOUT_CAUSES) return null
        return OutboxTrace(row.eventId, row.occurredAt, row.causes, row.sentAt, row.messageDigest)
    }

    override fun purgeSent(tx: Transaction, tenantId: TenantId, sentUntil: Instant, limit: Int): Int {
        tx.checkScope(defect, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val expired = rowsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_WRITE)
            .filter { (_, row) ->
                val sent = row.sentAt
                when {
                    defect == Defect.OUTBOX_PURGE_REMOVES_UNSENT && sent == null -> true
                    sent == null -> false
                    defect == Defect.PURGE_IGNORES_AGE -> true
                    defect == Defect.OUTBOX_PURGE_EXCLUSIVE -> sent.isBefore(sentUntil)
                    else -> !sent.isAfter(sentUntil)
                }
            }
            .sortedWith { left, right -> order().compare(left.second.position(), right.second.position()) }
        val removed = if (defect == Defect.PURGE_IGNORES_LIMIT) expired else expired.take(limit)
        removed.forEach { tx.memory().remove(it.first) }
        return if (defect == Defect.PURGE_COUNT_IS_LIMIT) limit else removed.size
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        tx.checkScope(defect, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val own = rowsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_WRITE)
        val removed = if (defect == Defect.ERASE_IGNORES_LIMIT) own else own.take(limit)
        removed.forEach { tx.memory().remove(it.first) }
        return if (defect == Defect.ERASE_COUNT_IS_LIMIT) limit else removed.size
    }

    /** Lesemittel des Aufrufers: die festgeschriebenen Zeilen je Mandant mit Nutzinhalt, `sentAt` entfernt ihn. */
    val rows = object : OutboxRows {
        private fun committed(tenantId: TenantId) =
            database.committedEntries("outbox").values.map { it as OutboxRow }.filter { it.tenantId == tenantId }

        override fun entries(tenantId: TenantId) = committed(tenantId).mapNotNull { it.entry() }

        override fun carriesContent(tenantId: TenantId, eventId: UUID) =
            committed(tenantId).any { it.eventId == eventId && it.content != null }

        override fun plantWithoutCauses(tenantId: TenantId, entry: OutboxEntry) {
            val row = OutboxRow(tenantId, entry.eventId, entry.occurredAt, null, entry.messageDigest, null)
            database.apply(mapOf(key(tenantId, entry.eventId) to row))
        }
    }
}

/**
 * `RecalculationStore` im Speicher: die Teile des Ports, je eine Klasse; [Defect] spielt eine Verletzung in jeden
 * Teil ein, den sie betrifft.
 */
class MemoryRecalculationStore private constructor(defect: Defect?, blocks: MemoryRecalculationStoreBlocks) :
    RecalculationStore,
    RecalculationStoreJobs by MemoryRecalculationStoreJobs(defect),
    RecalculationStoreInputs by MemoryRecalculationStoreInputs(defect),
    RecalculationStoreBlocks by blocks,
    PortableRecalculationBlocks by blocks,
    RecalculationStoreStands by MemoryRecalculationStands(defect) {
    constructor(defect: Defect?) : this(defect, MemoryRecalculationStoreBlocks(defect))
}
