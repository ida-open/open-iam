package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import java.sql.DriverManager
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/** Zeitpunkte und Aufbewahrung des CommandStore auf dem produktiven Adapter und dem DDL-Fixture `grundschema`. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PostgresCommandStoreIntegrationTest {
    private lateinit var jdbcUrl: String
    private val unit = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
    private val store = PostgresCommandStore()

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        jdbcUrl = umgebung.datenbank(GRUNDSCHEMA, mandanten = false)
    }

    @Test
    fun `CommandStore bewahrt Nanosekunden beim Schreiben und Ersetzen`() {
        val tenant = TenantId("precision-roundtrip")
        val beforeEpoch = record(tenant, "before-epoch", Instant.parse("1969-12-31T23:59:59.999999999Z"))
        val precise = record(tenant, "precision", Instant.parse("2026-01-01T00:00:00.123456999Z"))
        val replaced = precise.copy(createdAt = Instant.parse("2026-01-01T00:00:00.123456Z"))
        val scope = TransactionScope.Tenant(tenant)
        unit.execute(scope) { tx ->
            store.put(tx, tenant, beforeEpoch)
            store.put(tx, tenant, precise)
        }
        unit.execute(scope) { tx ->
            assertEquals(beforeEpoch, store.lock(tx, tenant, beforeEpoch.key), "Nanosekunden vor dem Unix-Epoch")
            assertEquals(precise, store.lock(tx, tenant, precise.key), "Nanosekunden nach Commit")
            store.put(tx, tenant, replaced)
        }
        unit.execute(scope) { tx ->
            assertEquals(replaced, store.lock(tx, tenant, replaced.key), "Zeitpunkt beim Ersetzen auf Mikrosekunde")
        }
    }

    /** @spec SPEC-441 Nr. 8 a) · strikt vor der Löschgrenze */
    @Test
    fun `CommandStore löscht auch innerhalb einer Mikrosekunde strikt vor der Grenze und älteste zuerst`() {
        val tenant = TenantId("precision-retention")
        val microsecond = Instant.parse("2026-01-01T00:00:00.123456000Z")
        val legacy = record(tenant, "z-legacy", microsecond)
        val oldestNanos = record(tenant, "y-oldest-nanos", microsecond.plusNanos(1))
        val laterNanos = record(tenant, "a-later-nanos", microsecond.plusNanos(2))
        val equal = record(tenant, "b-equal", microsecond.plusNanos(3))
        val after = record(tenant, "c-after", microsecond.plusNanos(4))
        val scope = TransactionScope.Tenant(tenant)
        unit.execute(scope) { tx ->
            for (record in listOf(laterNanos, after, equal, oldestNanos, legacy)) store.put(tx, tenant, record)
        }
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.prepareStatement(
                "UPDATE blf_command SET created_at_submicro = NULL WHERE tenant_id = ? AND command_id = ?",
            ).use { statement ->
                statement.setString(1, tenant.value)
                statement.setString(2, legacy.key.commandId)
                assertEquals(1, statement.executeUpdate())
            }
        }
        unit.execute(scope) { tx ->
            assertEquals(
                legacy, store.lock(tx, tenant, legacy.key), "vorhandener Mikrosekundenwert ohne Nanosekundenrest",
            )
            assertEquals(1, store.purge(tx, tenant, equal.createdAt, 1), "Grenze innerhalb derselben Mikrosekunde")
            assertNull(store.lock(tx, tenant, legacy.key), "ältester Datensatz im ersten Löschbatch")
            assertEquals(1, store.purge(tx, tenant, equal.createdAt, 1))
            assertNull(store.lock(tx, tenant, oldestNanos.key), "Nanosekundenrest ordnet den zweiten Löschbatch")
            assertEquals(1, store.purge(tx, tenant, equal.createdAt, 10))
            assertNull(store.lock(tx, tenant, laterNanos.key))
            assertEquals(0, store.purge(tx, tenant, equal.createdAt, 10))
            assertEquals(equal, store.lock(tx, tenant, equal.key), "Datensatz genau an der Grenze bleibt erhalten")
            assertEquals(after, store.lock(tx, tenant, after.key), "Datensatz nach der Grenze bleibt erhalten")
        }
    }

    private fun record(tenant: TenantId, id: String, createdAt: Instant): CommandRecord {
        val key = CommandKey(tenant, CommandCaller.Principal("precision-issuer", "precision"), "precision", id)
        return CommandRecord(key, createdAt, null, null, emptyList(), "{}", emptyList())
    }
}
