package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.OutboxRows
import io.github.pt9912.openiam.blf.testing.OutboxStoreContract
import io.github.pt9912.openiam.blf.testing.OutboxStoreSubject
import java.nio.file.Path
import java.sql.DriverManager
import java.sql.SQLException
import java.sql.Types
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/** Outbox-Vertrag auf dem abgeleiteten Grundschema und Lesbarkeit vorhandener Durchstichdaten. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PostgresOutboxStoreDurchstichTest {
    private lateinit var jdbcUrl: String
    private val unit = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
    private val store = PostgresOutboxStore()
    private val causes = CauseSet.of(
        setOf(CauseOrigin.COMMAND),
        setOf(ActorRecord("https://idp", "principal\twith space\nline\\n")),
    )
    private val trace = TraceContext("00-0123456789abcdef0123456789abcdef-0123456789abcdef-01", "state=value")
    private val headers = mapOf("messageId" to "middle=quote\"\nlast", "content-type" to "application/json")
    private val body = byteArrayOf(-5, -1, 42, -128)
    private val rows = DatabaseRows()

    @BeforeAll
    fun prepare(@TempDir work: Path) {
        val schema = PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList())
        jdbcUrl = installDerivedSchema("outbox_store", schema, work)
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.prepareStatement(
                "INSERT INTO blf_tenant (tenant_id, since, state, locks, version) " +
                    "VALUES (?, '2030-01-02T03:04:05Z', 'ACTIVE', '', 1)",
            ).use { statement ->
                for (id in listOf(ContractTenants.A, ContractTenants.B)) {
                    statement.setString(1, id.value)
                    statement.addBatch()
                }
                statement.executeBatch()
            }
        }
    }

    @Test
    fun `OutboxStore erfüllt den Persistenzvertrag auf dem abgeleiteten Grundschema`() {
        OutboxStoreContract.run("postgresql") {
            DriverManager.getConnection(jdbcUrl).use { connection ->
                connection.prepareStatement("DELETE FROM blf_outbox WHERE tenant_id IN (?, ?)").use { statement ->
                    statement.setString(1, ContractTenants.A.value)
                    statement.setString(2, ContractTenants.B.value)
                    statement.executeUpdate()
                }
            }
            OutboxStoreSubject(unit, store, rows)
        }.assertPassed()
    }

    @Test
    fun `Abgeleitete Submikrosekunden-CHECKs erlauben NULL und beide Grenzen und weisen Überläufe ab`() {
        val tenant = TenantId("outbox-range")
        val record = entry(UUID(7, 1), Instant.parse("2030-01-02T03:04:05Z"))
        tx(tenant) { store.append(it, tenant, record) }
        DriverManager.getConnection(jdbcUrl).use { connection ->
            for (column in listOf("handled_at_submicro", "occurred_at_submicro", "sent_at_submicro")) {
                connection.prepareStatement("UPDATE blf_outbox SET $column = ? WHERE tenant_id = ? AND event_id = ?")
                    .use { statement ->
                        statement.setString(2, tenant.value)
                        statement.setObject(3, record.eventId)
                        for (value in listOf(null, 0L, 999L)) {
                            statement.setObject(1, value, Types.BIGINT)
                            assertEquals(1, statement.executeUpdate(), "$column akzeptiert $value")
                        }
                        for (value in listOf(-1L, 1_000L)) {
                            statement.setLong(1, value)
                            val failure = assertThrows(SQLException::class.java) { statement.executeUpdate() }
                            assertEquals("23514", failure.sqlState, "$column weist $value ab")
                            assertTrue(failure.message.orEmpty().contains("ck_blf_outbox_$column"))
                        }
                    }
            }
        }
    }

    @Test
    fun `Keyset ordnet in einer Mikrosekunde nach Nanosekunden und UUID-Bytes`() {
        val tenant = TenantId("outbox-order")
        val at = Instant.parse("2030-01-02T03:04:05.123456500Z")
        val earlier = entry(UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff"), at.minusNanos(1))
        val lower = entry(UUID.fromString("7fffffff-ffff-ffff-ffff-ffffffffffff"), at)
        val higher = entry(UUID.fromString("80000000-0000-0000-0000-000000000000"), at)
        val later = entry(UUID(0, 0), at.plusNanos(1))
        val corrupt = entry(UUID(0, 1), at.minusNanos(2))
        tx(tenant) { transaction ->
            for (record in listOf(later, higher, earlier, lower, corrupt)) store.append(transaction, tenant, record)
        }
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.prepareStatement("UPDATE blf_outbox SET causes = '{}' WHERE tenant_id = ? AND event_id = ?").use {
                it.setString(1, tenant.value)
                it.setObject(2, corrupt.eventId)
                assertEquals(1, it.executeUpdate())
            }
        }
        tx(tenant) { transaction ->
            val expected = listOf(earlier, lower, higher, later)
            assertEquals(expected.map { it.eventId }, store.unsent(transaction, tenant, null, 4).map { it.eventId })
            assertEquals(listOf(earlier.eventId), store.unhandled(transaction, tenant, 1).map { it.eventId })
            val afterLower = OutboxPosition(lower.occurredAt, lower.eventId)
            val afterHigher = OutboxPosition(higher.occurredAt, higher.eventId)
            assertEquals(listOf(higher.eventId), store.unsent(transaction, tenant, afterLower, 1).map { it.eventId })
            assertEquals(listOf(later.eventId), store.unsent(transaction, tenant, afterHigher, 2).map { it.eventId })
            val withoutRow = OutboxPosition(at, UUID.fromString("80000000-0000-0000-0000-000000000001"))
            assertEquals(listOf(later.eventId), store.unsent(transaction, tenant, withoutRow, 2).map { it.eventId })
            assertNull(store.trace(transaction, tenant, corrupt.eventId)?.causes)
        }
    }

    @Test
    fun `Versand löscht Nutzdaten und Aufbewahrung schließt die exakte Nanosekundengrenze ein`() {
        val tenant = TenantId("outbox-retention")
        val at = Instant.parse("2030-01-02T03:04:05.123456999Z")
        val until = at.plusSeconds(1).minusNanos(1)
        val before = entry(UUID(1, 4), at)
        val equal = entry(UUID(1, 3), at)
        val after = entry(UUID(1, 2), at)
        val open = entry(UUID(1, 1), at)
        tx(tenant) { transaction ->
            for (record in listOf(after, equal, before, open)) store.append(transaction, tenant, record)
        }
        assertCanonicalStorage(tenant, equal.eventId)
        tx(tenant) { transaction ->
            val read = store.unsent(transaction, tenant, null, 4).first()
            assertEntry(open, read)
            assertNull(read.handledAt)
            assertTrue(store.markHandled(transaction, tenant, open.eventId, at))
            assertFalse(store.markHandled(transaction, tenant, open.eventId, at.plusNanos(1)))
            assertEquals(at, store.unsent(transaction, tenant, null, 4).first().handledAt)
            assertTrue(store.markSent(transaction, tenant, before.eventId, until.minusNanos(1)))
            assertTrue(store.markSent(transaction, tenant, equal.eventId, until))
            assertTrue(store.markSent(transaction, tenant, after.eventId, until.plusNanos(1)))
            assertFalse(store.markSent(transaction, tenant, equal.eventId, until.plusSeconds(1)))
        }
        assertFalse(rows.carriesContent(tenant, equal.eventId))
        tx(tenant) { transaction ->
            assertEquals(
                OutboxTrace(equal.eventId, at, causes, until, equal.messageDigest),
                store.trace(transaction, tenant, equal.eventId),
            )
            assertThrows(IllegalArgumentException::class.java) { store.eraseTenant(transaction, tenant, 0) }
            assertThrows(IllegalArgumentException::class.java) { store.purgeSent(transaction, tenant, until, 0) }
            assertEquals(1, store.purgeSent(transaction, tenant, until, 1))
            assertNull(store.trace(transaction, tenant, before.eventId))
            assertEquals(1, store.purgeSent(transaction, tenant, until, 5))
            assertNull(store.trace(transaction, tenant, equal.eventId))
            assertEquals(0, store.purgeSent(transaction, tenant, until, 5))
            assertEquals(until.plusNanos(1), store.trace(transaction, tenant, after.eventId)?.sentAt)
            assertEquals(listOf(open.eventId), store.unsent(transaction, tenant, null, 5).map { it.eventId })
        }
    }

    @Test
    fun `Versand entfernt beide Bearbeitungsfelder und lässt sie nicht erneut setzen`() {
        val tenant = TenantId("outbox-sent-handling")
        val at = Instant.parse("2030-01-02T03:04:05.123456999Z")
        val handledFirst = entry(UUID(4, 1), at)
        val sentFirst = entry(UUID(4, 2), at)
        tx(tenant) { transaction ->
            store.append(transaction, tenant, handledFirst)
            store.append(transaction, tenant, sentFirst)
            assertTrue(store.markHandled(transaction, tenant, handledFirst.eventId, at))
        }
        assertEquals(at.minusNanos(999) to 999L, handlingColumns(tenant, handledFirst.eventId))
        val sentAt = at.plusNanos(1)
        tx(tenant) { transaction ->
            assertTrue(store.markSent(transaction, tenant, handledFirst.eventId, sentAt))
            assertTrue(store.markSent(transaction, tenant, sentFirst.eventId, sentAt))
        }
        val afterShipping = handlingColumns(tenant, handledFirst.eventId)
        val (markedAfterSending, markedAgain) = tx(tenant) { transaction ->
            store.markHandled(transaction, tenant, sentFirst.eventId, sentAt.plusNanos(1)) to
                store.markHandled(transaction, tenant, handledFirst.eventId, sentAt.plusNanos(1))
        }
        assertAll(
            { assertEquals(null to null, afterShipping, "Versand löscht Bearbeitungsfelder") },
            { assertFalse(markedAfterSending, "Bearbeiten nach Versand liefert false") },
            { assertFalse(markedAgain, "erneutes Bearbeiten nach Versand liefert false") },
            { assertEquals(null to null, handlingColumns(tenant, sentFirst.eventId), "keine neuen Bearbeitungsfelder") },
        )
        for (record in listOf(handledFirst, sentFirst)) {
            assertEquals(null to null, handlingColumns(tenant, record.eventId))
            assertEquals(
                OutboxTrace(record.eventId, at, causes, sentAt, record.messageDigest),
                tx(tenant) { store.trace(it, tenant, record.eventId) },
            )
        }
    }

    @Test
    fun `U+0000 in Urhebern Headern und Trace bleibt als JSON-Text erhalten`() {
        val tenant = TenantId("outbox-json-text")
        val record = nulEntry(UUID(5, 1), Instant.parse("2030-01-02T03:04:05Z"))
        tx(tenant) { store.append(it, tenant, record) }
        tx(tenant) { assertEntry(record, store.unsent(it, tenant, null, 1).single()) }
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.prepareStatement(
                "SELECT causes, headers, trace_context FROM blf_outbox WHERE tenant_id = ? AND event_id = ?",
            ).use { statement ->
                statement.setString(1, tenant.value)
                statement.setObject(2, record.eventId)
                statement.executeQuery().use { result ->
                    assertTrue(result.next())
                    assertEquals(List(3) { "text" }, (1..3).map(result.metaData::getColumnTypeName))
                    assertEquals(CauseSetCodec.write(record.causes), result.getString("causes"))
                    assertEquals(CanonicalJson.write(record.headers), result.getString("headers"))
                    val trace = checkNotNull(record.traceContext)
                    assertEquals(
                        CanonicalJson.write(mapOf("traceparent" to trace.traceparent, "tracestate" to trace.tracestate)),
                        result.getString("trace_context"),
                    )
                }
            }
        }
        val sentAt = record.occurredAt.plusNanos(1)
        tx(tenant) { assertTrue(store.markSent(it, tenant, record.eventId, sentAt)) }
        assertEquals(
            OutboxTrace(record.eventId, record.occurredAt, record.causes, sentAt, record.messageDigest),
            tx(tenant) { store.trace(it, tenant, record.eventId) },
        )
    }

    @Test
    fun `Alte JSONB-Zeile bleibt vor und nach der Umwandlung zu Text lesbar`() {
        val schema = "outbox_previous_jsonb"
        val table = "$schema.blf_outbox"
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.createStatement().use { statement ->
                statement.execute("CREATE SCHEMA $schema; CREATE TABLE $table (LIKE public.blf_outbox INCLUDING ALL)")
                statement.execute(
                    "ALTER TABLE $table ALTER COLUMN causes TYPE jsonb USING causes::jsonb, " +
                        "ALTER COLUMN headers TYPE jsonb USING headers::jsonb, " +
                        "ALTER COLUMN trace_context TYPE jsonb USING trace_context::jsonb",
                )
            }
        }
        val historical = PostgresUnitOfWork { DriverManager.getConnection("$jdbcUrl&currentSchema=$schema") }
        val tenant = TenantId("outbox-historical")
        val scope = TransactionScope.Tenant(tenant)
        val record = entry(UUID(6, 1), Instant.parse("2030-01-02T03:04:05Z"))
        historical.execute(scope) { store.append(it, tenant, record) }
        historical.execute(scope) { assertEntry(record, store.unsent(it, tenant, null, 1).single()) }
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.createStatement().use {
                it.execute(
                    "ALTER TABLE $table ALTER COLUMN causes TYPE text USING causes::text, " +
                        "ALTER COLUMN headers TYPE text USING headers::text, " +
                        "ALTER COLUMN trace_context TYPE text USING trace_context::text",
                )
            }
        }
        historical.execute(scope) { assertEntry(record, store.unsent(it, tenant, null, 1).single()) }
    }

    @Test
    fun `Vorhandene bytea-Zeile mit Textheadern bleibt lesbar und versendbar`() {
        val legacyUrl = checkNotNull(System.getProperty("openiam.durchstich.jdbcUrl"))
        val tenant = TenantId("outbox-legacy")
        val at = Instant.parse("2030-01-02T03:04:05.123456Z")
        val event = entry(UUID(2, 1), at)
        DriverManager.getConnection(legacyUrl).use { connection ->
            connection.createStatement().use { it.execute(Basiskomposition.schema()) }
            connection.prepareStatement(
                "INSERT INTO blf_outbox (tenant_id, event_id, aggregate_id, occurred_at, type, message_key, " +
                    "headers, body, message_digest, causes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            ).use {
                it.setString(1, tenant.value)
                it.setObject(2, event.eventId)
                it.setObject(3, event.aggregateId)
                it.setObject(4, at.atOffset(ZoneOffset.UTC))
                it.setString(5, event.type)
                it.setString(6, event.key)
                it.setString(7, "content-type=application/json\nmessageId=alte=Kennung")
                it.setBytes(8, body)
                it.setString(9, event.messageDigest)
                it.setString(10, CauseSetCodec.write(causes))
                it.executeUpdate()
            }
        }
        val legacy = PostgresUnitOfWork { DriverManager.getConnection(legacyUrl) }
        legacy.execute(TransactionScope.Tenant(tenant)) { transaction ->
            val read = store.unsent(transaction, tenant, null, 1).single()
            assertEquals(mapOf("content-type" to "application/json", "messageId" to "alte=Kennung"), read.headers)
            assertArrayEquals(body, read.body)
            assertEquals(causes, read.causes)
            assertEquals(at, read.occurredAt)
            assertTrue(store.markSent(transaction, tenant, event.eventId, at.plusNanos(1)))
            assertEquals(at.plusNanos(1), store.trace(transaction, tenant, event.eventId)?.sentAt)
            val fresh = nulEntry(UUID(2, 2), at.plusNanos(2))
            store.append(transaction, tenant, fresh)
            assertEntry(fresh, store.unsent(transaction, tenant, null, 1).single())
        }
    }

    private fun assertCanonicalStorage(tenant: TenantId, eventId: UUID) {
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.prepareStatement(
                "SELECT body, headers, trace_context FROM blf_outbox WHERE tenant_id = ? AND event_id = ?",
            ).use { statement ->
                statement.setString(1, tenant.value)
                statement.setObject(2, eventId)
                statement.executeQuery().use { result ->
                    assertTrue(result.next())
                    assertEquals("-_8qgA", result.getString("body"))
                    assertEquals(headers, JsonReader.read(result.getString("headers")))
                    assertEquals(
                        mapOf("traceparent" to trace.traceparent, "tracestate" to trace.tracestate),
                        JsonReader.read(result.getString("trace_context")),
                    )
                }
            }
        }
    }

    private fun assertEntry(expected: OutboxEntry, actual: OutboxEntry) {
        assertEquals(expected.eventId, actual.eventId)
        assertEquals(expected.aggregateId, actual.aggregateId)
        assertEquals(expected.occurredAt, actual.occurredAt)
        assertEquals(expected.type, actual.type)
        assertEquals(expected.key, actual.key)
        assertEquals(expected.headers, actual.headers)
        assertEquals(expected.traceContext, actual.traceContext)
        assertArrayEquals(expected.body, actual.body)
        assertEquals(expected.messageDigest, actual.messageDigest)
        assertEquals(expected.causes, actual.causes)
    }

    private fun handlingColumns(tenant: TenantId, eventId: UUID): Pair<Instant?, Long?> =
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.prepareStatement(
                "SELECT handled_at, handled_at_submicro FROM blf_outbox WHERE tenant_id = ? AND event_id = ?",
            ).use { statement ->
                statement.setString(1, tenant.value)
                statement.setObject(2, eventId)
                statement.executeQuery().use { result ->
                    assertTrue(result.next())
                    result.getObject(1, OffsetDateTime::class.java)?.toInstant() to (result.getObject(2) as Long?)
                }
            }
        }

    private fun nulEntry(id: UUID, at: Instant): OutboxEntry {
        val actor = ActorRecord("https://idp", "principal\u0000end")
        return OutboxEntry(
            id, UUID(3, 0), at, "Example.v1", "key", mapOf("name\u0000key" to "value\u0000end"),
            TraceContext("trace\u0000parent", "trace\u0000state"), body, "digest-$id",
            CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actor)),
        )
    }

    private fun entry(id: UUID, at: Instant) = OutboxEntry(
        id, UUID(3, 0), at, "Example.v1", "key", headers, trace, body, "digest-$id", causes, Instant.EPOCH,
    )

    private fun <T> tx(tenant: TenantId, work: (Transaction) -> T): T =
        unit.execute(TransactionScope.Tenant(tenant), work)

    private inner class DatabaseRows : OutboxRows {
        override fun entries(tenantId: TenantId): List<OutboxEntry> =
            tx(tenantId) { store.unsent(it, tenantId, null, Int.MAX_VALUE) }

        override fun carriesContent(tenantId: TenantId, eventId: UUID): Boolean =
            DriverManager.getConnection(jdbcUrl).use { connection ->
                connection.prepareStatement(
                    "SELECT aggregate_id IS NOT NULL OR type IS NOT NULL OR message_key IS NOT NULL OR " +
                        "headers IS NOT NULL OR trace_context IS NOT NULL OR body IS NOT NULL FROM blf_outbox " +
                        "WHERE tenant_id = ? AND event_id = ?",
                ).use { statement ->
                    statement.setString(1, tenantId.value)
                    statement.setObject(2, eventId)
                    statement.executeQuery().use { it.next() && it.getBoolean(1) }
                }
            }

        override fun plantWithoutCauses(tenantId: TenantId, entry: OutboxEntry) {
            DriverManager.getConnection(jdbcUrl).use { connection ->
                connection.prepareStatement(
                    "INSERT INTO blf_outbox (tenant_id, event_id, occurred_at, causes, message_digest) " +
                        "VALUES (?, ?, ?, '{}', ?)",
                ).use { statement ->
                    statement.setString(1, tenantId.value)
                    statement.setObject(2, entry.eventId)
                    statement.setObject(3, entry.occurredAt.atOffset(ZoneOffset.UTC))
                    statement.setString(4, entry.messageDigest)
                    statement.executeUpdate()
                }
            }
        }
    }
}
