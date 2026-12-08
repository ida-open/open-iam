package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet
import java.sql.SQLException
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Der PostgreSQL-Vorschritt konvertiert die alten Referenzspalten gemeinsam. */
class PostgresRecordMigrationDurchstichTest {
    private val correlation = "AbCdEf-".padEnd(128, 'Z')
    private val expectedCauses = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://oidc", "a\u0000b")))
    private val causes = CauseSetCodec.write(expectedCauses)

    @Test
    fun `Vorschritt hält alte UUID Zeiten und JSON-Werte in einer Nicht-UTC-Sitzung`() {
        legacy("record_migration_positive").use { connection ->
            applyMigration(connection)
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT * FROM blf_process_instance").use { rows ->
                    assertTrue(rows.next())
                    assertEquals("bestandsmandant", rows.getString("tenant_id"))
                    assertEquals(64, rows.metaData.getPrecision(rows.findColumn("tenant_id")))
                    assertEquals(UUID.fromString(PROCESS), rows.getObject("instance_id", UUID::class.java))
                    assertEquals(UUID.fromString(TRIGGER), rows.getObject("trigger_event_id", UUID::class.java))
                    assertNull(rows.getObject("subject_id"))
                    assertEquals(TRIGGER_AT, rows.getObject("trigger_occurred_at", OffsetDateTime::class.java).toInstant())
                    assertEquals(Instant.ofEpochMilli(NEGATIVE), rows.getObject("next_run_at", OffsetDateTime::class.java).toInstant())
                    assertNull(rows.getObject("lease_until"))
                    assertCauses(rows)
                    assertEquals("jsonb", rows.metaData.getColumnTypeName(rows.findColumn("results")))
                    assertEquals("[3, 1, 2]", rows.getString("results"))
                }
                statement.executeQuery("SELECT * FROM iam_provisioning_order").use { rows ->
                    assertTrue(rows.next())
                    assertEquals(Instant.ofEpochMilli(POSITIVE), rows.getObject("next_run_at", OffsetDateTime::class.java).toInstant())
                    assertEquals(Instant.ofEpochMilli(-1), rows.getObject("created_at", OffsetDateTime::class.java).toInstant())
                    assertEquals(Instant.ofEpochMilli(-1001), rows.getObject("visible_until", OffsetDateTime::class.java).toInstant())
                    assertNull(rows.getObject("lease_until"))
                    assertEquals("[\"x\", \"y\"]", rows.getString("subject_person_ids"))
                    assertEquals("null", rows.getString("verification"))
                    assertEquals("jsonb", rows.metaData.getColumnTypeName(rows.findColumn("desired")))
                    assertEquals("{\"grants\": [1, 2]}", rows.getString("desired"))
                    assertCauses(rows)
                }
                statement.executeQuery("SELECT created_at FROM iam_account_creation").use { rows ->
                    assertTrue(rows.next())
                    assertEquals(Instant.ofEpochMilli(999), rows.getObject(1, OffsetDateTime::class.java).toInstant())
                }
            }
            for (table in CORRELATION_TABLES) assertCorrelation(connection, table)
        }
    }

    @Test
    fun `Überlänge UUID-Kollision und später JSON-Fehler lassen den alten Stand bestehen`() {
        legacy("record_migration_rollback").use { connection ->
            connection.createStatement().use { it.execute("UPDATE blf_installation_audit_event SET correlation_id = repeat('x', 129)") }
            assertEquals("22001", assertThrows(SQLException::class.java) { applyMigration(connection) }.sqlState)
            assertOldTypes(connection, 1)
            connection.createStatement().use { statement ->
                statement.execute("UPDATE blf_installation_audit_event SET correlation_id = '$correlation'")
                statement.execute("""
                    INSERT INTO blf_process_instance
                    SELECT tenant_id, upper(instance_id), trigger_event_id, subject_id, trigger_occurred_at, results,
                        correlation_id, next_run_at, lease_until, causes, 'andere-definition' FROM blf_process_instance
                """.trimIndent())
            }
            assertEquals("23505", assertThrows(SQLException::class.java) { applyMigration(connection) }.sqlState)
            assertOldTypes(connection, 2)
            connection.createStatement().use { statement ->
                statement.execute("DELETE FROM blf_process_instance WHERE definition_id = 'andere-definition'")
                statement.execute("UPDATE iam_provisioning_order SET desired = '['")
            }
            assertEquals("22P02", assertThrows(SQLException::class.java) { applyMigration(connection) }.sqlState)
            assertOldTypes(connection, 1)
        }
    }

    private fun legacy(name: String): Connection = DriverManager.getConnection(createProbeDatabase(name)).also { connection ->
        connection.createStatement().use { statement ->
            statement.execute("SET TIME ZONE 'America/New_York'")
            statement.execute(LEGACY)
            statement.execute("""
                INSERT INTO blf_process_instance VALUES ('bestandsmandant', '$PROCESS', '$TRIGGER', NULL, '$TRIGGER_AT', '[3,1,2]',
                    '$correlation', $NEGATIVE, NULL, '$causes', 'test');
                INSERT INTO blf_audit VALUES ('$correlation');
                INSERT INTO blf_installation_audit_event VALUES ('$correlation');
                INSERT INTO iam_provisioning_order VALUES ('$correlation', '["x","y"]', 'null', '{"grants":[1,2]}', '$causes',
                    -1, $POSITIVE, NULL, -1001);
                INSERT INTO iam_account_creation VALUES (999);
            """.trimIndent())
        }
    }

    private fun applyMigration(connection: Connection) {
        val migration = checkNotNull(javaClass.getResource("/META-INF/open-iam/postgresql-record-types.sql")).readText()
        connection.createStatement().use { it.execute(migration) }
    }

    private fun assertOldTypes(connection: Connection, processCount: Long) {
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT count(*), pg_typeof(min(next_run_at))::text FROM blf_process_instance").use {
                assertTrue(it.next())
                assertEquals(processCount, it.getLong(1))
                assertEquals("bigint", it.getString(2))
            }
            statement.executeQuery("SELECT pg_typeof(desired)::text FROM iam_provisioning_order").use {
                assertTrue(it.next())
                assertEquals("text", it.getString(1))
            }
            statement.executeQuery("SELECT pg_typeof(created_at)::text FROM iam_account_creation").use {
                assertTrue(it.next())
                assertEquals("bigint", it.getString(1))
            }
        }
    }

    private fun assertCauses(rows: ResultSet) {
        assertEquals("text", rows.metaData.getColumnTypeName(rows.findColumn("causes")))
        val stored = rows.getString("causes")
        assertEquals(causes, stored)
        assertEquals(expectedCauses, CauseSetCodec.read(stored))
    }

    private fun assertCorrelation(connection: Connection, table: String) {
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT correlation_id FROM $table LIMIT 1").use { rows ->
                assertTrue(rows.next())
                assertEquals(correlation, rows.getString(1))
                assertEquals("varchar", rows.metaData.getColumnTypeName(1))
                assertEquals(128, rows.metaData.getPrecision(1))
            }
        }
    }

    private companion object {
        const val PROCESS = "00000000-0000-0000-0000-0000000000ab"
        const val TRIGGER = "00000000-0000-0000-0000-0000000000cd"
        const val NEGATIVE = -86_400_001L
        const val POSITIVE = 1_710_054_000_001L
        val TRIGGER_AT: Instant = Instant.parse("2026-03-29T00:59:59.124567Z")
        val CORRELATION_TABLES = listOf("blf_process_instance", "blf_audit", "blf_installation_audit_event", "iam_provisioning_order")
        val LEGACY = """
            CREATE TABLE blf_process_instance (
                tenant_id text NOT NULL, instance_id text NOT NULL, trigger_event_id text NOT NULL, subject_id text,
                trigger_occurred_at text NOT NULL, results text NOT NULL, correlation_id text NOT NULL,
                next_run_at bigint NOT NULL, lease_until bigint, causes text NOT NULL, definition_id text NOT NULL,
                PRIMARY KEY (tenant_id, instance_id), UNIQUE (tenant_id, definition_id, trigger_event_id)
            );
            CREATE TABLE blf_audit (correlation_id text NOT NULL);
            CREATE TABLE blf_installation_audit_event (correlation_id text NOT NULL);
            CREATE TABLE iam_provisioning_order (
                correlation_id text NOT NULL, subject_person_ids text NOT NULL, verification text, desired text NOT NULL,
                causes text NOT NULL, created_at bigint NOT NULL, next_run_at bigint NOT NULL,
                lease_until bigint, visible_until bigint
            );
            CREATE TABLE iam_account_creation (created_at bigint NOT NULL);
        """.trimIndent()
    }
}
