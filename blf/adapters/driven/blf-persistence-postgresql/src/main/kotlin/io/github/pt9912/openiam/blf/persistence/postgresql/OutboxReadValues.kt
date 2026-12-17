package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.util.Base64
import java.util.UUID

internal class OutboxReader(private val reader: (Transaction, TenantId) -> OutboxReadAccess) {
    fun unsent(tx: Transaction, tenantId: TenantId, after: OutboxPosition?, limit: Int): List<OutboxEntry> {
        val access = reader(tx, tenantId)
        return pending(limit) { consume ->
            if (after == null) access.unsentFromStart(tenantId, limit, consume)
            else access.unsentAfter(tenantId, after, limit, consume)
        }
    }

    fun unhandled(tx: Transaction, tenantId: TenantId, limit: Int): List<OutboxEntry> {
        val access = reader(tx, tenantId)
        return pending(limit) { consume -> access.unhandled(tenantId, limit, consume) }
    }

    fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? =
        reader(tx, tenantId).trace(tenantId, eventId) { rows ->
            if (rows.next()) rows.toTrace(eventId) else null
        }

    private fun pending(
        limit: Int,
        read: ((OutboxPendingCursor) -> List<OutboxEntry>) -> List<OutboxEntry>,
    ): List<OutboxEntry> {
        require(limit >= 0) { "limit darf nicht negativ sein" }
        if (limit == 0) return emptyList()
        return read { rows ->
            buildList {
                while (size < limit && rows.next()) rows.causes.toCauseSet()?.let { add(rows.toEntry(it)) }
            }
        }
    }
}

internal fun OutboxPendingCursor.toEntry(causes: CauseSet) = OutboxEntry(
    eventId = eventId,
    aggregateId = aggregateId,
    occurredAt = checkNotNull(occurredAt.toInstant()),
    type = type,
    key = key,
    headers = headers.toHeaders(),
    traceContext = traceContext?.let { text ->
        val fields = JsonReader.read(text) as Map<*, *>
        TraceContext(fields["traceparent"] as String, fields["tracestate"] as String?)
    },
    body = when (val encoded = body) {
        is OutboxBodyValue.Bytes -> encoded.value
        is OutboxBodyValue.Base64Url -> Base64.getUrlDecoder().decode(encoded.value)
    },
    messageDigest = messageDigest,
    causes = causes,
    handledAt = handledAt.toInstant(),
)

internal fun OutboxTraceCursor.toTrace(eventId: UUID) = OutboxTrace(
    eventId, checkNotNull(occurredAt.toInstant()), causes.toCauseSet(), sentAt.toInstant(), optionalMessageDigest,
)

private fun PostgresTimestamp?.toInstant() = this?.let { it.utcMicros.toInstant().plusNanos(it.submicroNanos) }

internal fun OutboxCauseValue.toCauseSet(): CauseSet? {
    if (!isTextColumn) return normalizedCauses(text)
    return try {
        CauseSetCodec.read(text)
    } catch (_: BlfException) {
        normalizedCauses(text)
    }
}

private fun normalizedCauses(text: String): CauseSet? = try {
    // JSONB und daraus migrierter Text führen Leerraum und kürzere Escapes als der CauseSet-Codec.
    val encoded = JSON_ESCAPE.replace(CanonicalJson.write(JsonReader.read(text))) { match ->
        CAUSE_ESCAPES[match.value] ?: match.value
    }
    CauseSetCodec.read(encoded)
} catch (_: BlfException) {
    null
} catch (_: IllegalArgumentException) {
    null
}

private fun OutboxHeaderValue.toHeaders(): Map<String, String> {
    if (textWithByteaBody && !text.startsWith('\n')) {
        return text.lineSequence().filter { it.isNotEmpty() }.associate {
            it.substringBefore('=') to it.substringAfter('=')
        }
    }
    val fields = JsonReader.read(text) as Map<*, *>
    return fields.entries.associate { (key, value) -> (key as String) to (value as String) }
}

private val JSON_ESCAPE = Regex("""\\(?:\\|["bfnrt])""")
private val CAUSE_ESCAPES = mapOf(
    "\\b" to "\\u0008", "\\f" to "\\u000c", "\\n" to "\\u000a", "\\r" to "\\u000d", "\\t" to "\\u0009",
)
