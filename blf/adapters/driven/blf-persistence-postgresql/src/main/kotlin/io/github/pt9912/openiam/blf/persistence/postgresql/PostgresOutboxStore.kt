package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Types
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.Base64
import java.util.UUID

internal const val NANOS_PER_MICROSECOND = 1_000

/** Outbox nach SPEC-441 Nr. 5. Der erste bestätigte Versand löscht den Nutzinhalt in derselben Zeile. */
class PostgresOutboxStore : OutboxStore {
    override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        tx.jdbc(tenantId).prepareStatement(
            "INSERT INTO blf_outbox (tenant_id, event_id, aggregate_id, occurred_at, occurred_at_submicro, type, " +
                "message_key, headers, trace_context, body, message_digest, causes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
        ).use { statement ->
            statement.setString(1, tenantId.value)
            statement.setObject(2, entry.eventId)
            statement.setObject(3, entry.aggregateId)
            statement.bindInstant(4, entry.occurredAt)
            statement.setString(6, entry.type)
            statement.setString(7, entry.key)
            val legacyBytes = statement.parameterMetaData.getParameterTypeName(10) == "bytea"
            val headers = CanonicalJson.write(entry.headers)
            // Im bytea-Schema kennzeichnet der Zeilenumbruch die JSON-Form des Headers.
            statement.setObject(8, if (legacyBytes) "\n$headers" else headers, Types.OTHER)
            val trace = entry.traceContext?.let {
                CanonicalJson.write(mapOf("traceparent" to it.traceparent, "tracestate" to it.tracestate))
            }
            statement.setObject(9, trace, Types.OTHER)
            if (legacyBytes) {
                statement.setBytes(10, entry.body)
            } else {
                statement.setString(10, Base64.getUrlEncoder().withoutPadding().encodeToString(entry.body))
            }
            statement.setString(11, entry.messageDigest)
            statement.setObject(12, CauseSetCodec.write(entry.causes), Types.OTHER)
            messmarke(PostgresMarke.OUTBOX_INSERT) { statement.executeUpdate() }
        }
    }

    override fun unsent(tx: Transaction, tenantId: TenantId, after: OutboxPosition?, limit: Int): List<OutboxEntry> =
        pending(tx.jdbc(tenantId), tenantId, after, limit, onlyUnhandled = false)

    override fun unhandled(tx: Transaction, tenantId: TenantId, limit: Int): List<OutboxEntry> =
        pending(tx.jdbc(tenantId), tenantId, null, limit, onlyUnhandled = true)

    override fun markHandled(tx: Transaction, tenantId: TenantId, eventId: UUID, handledAt: Instant): Boolean =
        mark(tx.jdbc(tenantId), tenantId, eventId, handledAt,
            "UPDATE blf_outbox SET handled_at = ?, handled_at_submicro = ? " +
                "WHERE tenant_id = ? AND event_id = ? AND handled_at IS NULL AND sent_at IS NULL",
        )

    override fun markSent(tx: Transaction, tenantId: TenantId, eventId: UUID, sentAt: Instant): Boolean =
        mark(tx.jdbc(tenantId), tenantId, eventId, sentAt,
            "UPDATE blf_outbox SET sent_at = ?, sent_at_submicro = ?, " +
                "handled_at = NULL, handled_at_submicro = NULL, aggregate_id = NULL, " +
                "type = NULL, message_key = NULL, headers = NULL, trace_context = NULL, body = NULL " +
                "WHERE tenant_id = ? AND event_id = ? AND sent_at IS NULL",
        )

    override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? =
        tx.jdbc(tenantId).prepareStatement(
            "SELECT occurred_at, occurred_at_submicro, causes, sent_at, sent_at_submicro, message_digest " +
                "FROM blf_outbox WHERE tenant_id = ? AND event_id = ?",
        ).use { statement ->
            statement.setString(1, tenantId.value)
            statement.setObject(2, eventId)
            statement.executeQuery().use { rows ->
                if (!rows.next()) null else OutboxTrace(
                    eventId, checkNotNull(rows.instant("occurred_at")), rows.causes(),
                    rows.instant("sent_at"), rows.getString("message_digest"),
                )
            }
        }

    override fun purgeSent(tx: Transaction, tenantId: TenantId, sentUntil: Instant, limit: Int): Int =
        deleteBatch(
            tx.jdbc(tenantId), tenantId, limit,
            "AND sent_at IS NOT NULL AND ($SENT_ORDER) <= (?, ?) ORDER BY $SENT_ORDER, event_id",
        ) {
            it.bindInstant(2, sentUntil)
            it.setInt(4, limit)
        }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        deleteBatch(tx.jdbc(tenantId), tenantId, limit, "ORDER BY $EVENT_ORDER") { it.setInt(2, limit) }

    private fun pending(
        connection: Connection,
        tenantId: TenantId,
        after: OutboxPosition?,
        limit: Int,
        onlyUnhandled: Boolean,
    ): List<OutboxEntry> {
        require(limit >= 0) { "limit darf nicht negativ sein" }
        if (limit == 0) return emptyList()
        val handled = if (onlyUnhandled) "AND handled_at IS NULL" else ""
        val cursor = if (after != null) "AND ($EVENT_ORDER) > (?, ?, ?)" else ""
        return connection.prepareStatement(
            "SELECT event_id, aggregate_id, occurred_at, occurred_at_submicro, type, message_key, headers, " +
                "trace_context, body, message_digest, causes, handled_at, handled_at_submicro FROM blf_outbox " +
                "WHERE tenant_id = ? AND sent_at IS NULL AND aggregate_id IS NOT NULL $handled $cursor " +
                "ORDER BY $EVENT_ORDER",
        ).use { statement ->
            // Der JDBC-Cursor liest in Gruppen und überspringt Zeilen ohne gültige Urheber vor dem Limit.
            statement.fetchSize = minOf(limit, MAX_FETCH_SIZE)
            statement.setString(1, tenantId.value)
            if (after != null) {
                statement.bindInstant(2, after.occurredAt)
                statement.setObject(4, after.eventId)
            }
            statement.executeQuery().use { rows ->
                buildList {
                    while (size < limit && rows.next()) rows.causes()?.let { add(rows.entry(it)) }
                }
            }
        }
    }

    private fun mark(connection: Connection, tenantId: TenantId, eventId: UUID, at: Instant, sql: String): Boolean =
        connection.prepareStatement(sql).use { statement ->
            statement.bindInstant(1, at)
            statement.setString(3, tenantId.value)
            statement.setObject(4, eventId)
            statement.executeUpdate() == 1
        }

    private fun deleteBatch(
        connection: Connection,
        tenantId: TenantId,
        limit: Int,
        selection: String,
        bind: (PreparedStatement) -> Unit,
    ): Int {
        require(limit > 0) { "limit muss positiv sein" }
        return connection.prepareStatement(
            "WITH batch AS MATERIALIZED (" +
                "SELECT tenant_id, event_id FROM blf_outbox WHERE tenant_id = ? $selection LIMIT ? FOR UPDATE" +
                ") DELETE FROM blf_outbox WHERE (tenant_id, event_id) IN (SELECT tenant_id, event_id FROM batch)",
        ).use { statement ->
            statement.setString(1, tenantId.value)
            bind(statement)
            statement.executeUpdate()
        }
    }

    private fun PreparedStatement.bindInstant(start: Int, instant: Instant) {
        setObject(start, instant.truncatedTo(ChronoUnit.MICROS).atOffset(ZoneOffset.UTC))
        setLong(start + 1, (instant.nano % NANOS_PER_MICROSECOND).toLong())
    }

    private fun ResultSet.instant(column: String): Instant? =
        getObject(column, OffsetDateTime::class.java)?.toInstant()?.plusNanos(getLong("${column}_submicro"))

    private fun ResultSet.causes(): CauseSet? {
        val text = getString("causes")
        if (!isTextColumn("causes")) return normalizedCauses(text)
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

    private fun ResultSet.entry(causes: CauseSet) = OutboxEntry(
        eventId = getObject("event_id", UUID::class.java),
        aggregateId = getObject("aggregate_id", UUID::class.java),
        occurredAt = checkNotNull(instant("occurred_at")),
        type = getString("type"),
        key = getString("message_key"),
        headers = headers(),
        traceContext = getString("trace_context")?.let { text ->
            val fields = JsonReader.read(text) as Map<*, *>
            TraceContext(fields["traceparent"] as String, fields["tracestate"] as String?)
        },
        body = when (val encoded = getObject("body")) {
            is ByteArray -> encoded
            is String -> Base64.getUrlDecoder().decode(encoded)
            else -> error("Outbox-Inhalt hat keinen gültigen Spaltentyp")
        },
        messageDigest = getString("message_digest"),
        causes = causes,
        handledAt = instant("handled_at"),
    )

    private fun ResultSet.headers(): Map<String, String> {
        val text = getString("headers")
        val legacyBytes = metaData.getColumnTypeName(findColumn("body")) == "bytea"
        if (legacyBytes && isTextColumn("headers") && !text.startsWith('\n')) {
            return text.lineSequence().filter { it.isNotEmpty() }.associate {
                it.substringBefore('=') to it.substringAfter('=')
            }
        }
        val fields = JsonReader.read(text) as Map<*, *>
        return fields.entries.associate { (key, value) -> (key as String) to (value as String) }
    }

    private fun ResultSet.isTextColumn(column: String): Boolean =
        metaData.getColumnTypeName(findColumn(column)) == "text"

    private companion object {
        const val MAX_FETCH_SIZE = 128
        const val EVENT_ORDER = "occurred_at, COALESCE(occurred_at_submicro, 0), event_id"
        const val SENT_ORDER = "sent_at, COALESCE(sent_at_submicro, 0)"
        val JSON_ESCAPE = Regex("""\\(?:\\|["bfnrt])""")
        val CAUSE_ESCAPES = mapOf(
            "\\b" to "\\u0008", "\\f" to "\\u000c", "\\n" to "\\u000a", "\\r" to "\\u000d", "\\t" to "\\u0009",
        )
    }
}
