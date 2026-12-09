package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.provisioning.TargetObjectJson
import java.nio.file.Path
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
import org.junit.jupiter.api.io.TempDir

/** Der Vorschritt konvertiert die alten Referenzspalten, d-migrate ergänzt das Prozessschema. */
class PostgresRecordMigrationDurchstichTest {
    private val correlation = "AbCdEf-".padEnd(128, 'Z')
    private val expectedCauses = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://oidc", "a\u0000b")))
    private val causes = CauseSetCodec.write(expectedCauses)
    private val targetGrant = TargetGrant("realm-role", "reports\u0000reader", "group\u0000id")
    private val targetExternalId = "connector\u0000object"
    private val legacyGrant = """{"kind":"realm-role","name":"reports\u0000reader","qualifier":"group\u0000id"}"""
    private val legacyDesired = """{"assignments":[$legacyGrant],"externalId":null,"matchValue":{"text":"ada"},"objectClass":"user","state":"ACTIVE","subjectId":"$PROCESS"}"""
    private val legacyVerification = """{"assignments":[$legacyGrant],"externalId":"connector\u0000object","stableId":null,"state":"ACTIVE","verifiedAt":999}"""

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
                    assertTargetDocuments(rows)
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
                        (tenant_id, instance_id, package_id, definition_id, definition_version, package_digest,
                         trigger_event_id, trigger_occurred_at, subject_id, causes, status, correlation_id, current_step,
                         results, step_attempts, next_run_at, lease_version, lease_until)
                    SELECT tenant_id, upper(instance_id), package_id, 'andere-definition', definition_version, package_digest,
                        trigger_event_id, trigger_occurred_at, subject_id, causes, status, correlation_id, current_step,
                        results, step_attempts, next_run_at, lease_version, lease_until FROM blf_process_instance
                """.trimIndent())
            }
            assertEquals("23505", assertThrows(SQLException::class.java) { applyMigration(connection) }.sqlState)
            assertOldTypes(connection, 2)
            connection.createStatement().use { statement ->
                statement.execute("DELETE FROM blf_process_instance WHERE definition_id = 'andere-definition'")
                statement.execute("UPDATE iam_provisioning_order SET subject_person_ids = '['")
            }
            assertEquals("22P02", assertThrows(SQLException::class.java) { applyMigration(connection) }.sqlState)
            assertOldTypes(connection, 1)
        }
    }

    @Test
    fun `Vorschritt und neutrales Prozessupgrade ergeben den Katalog einer Neuinstallation`(@TempDir work: Path) {
        val before = schemaResource("/schema/blf-process-before-waiting.yaml")
        val after = schemaResource("/META-INF/open-iam/schema/blf-process.yaml")
        val (upgrade, _) = generatePostgresMigration(work, before, after)
        legacy("record_migration_catalog").use { installed ->
            applyMigration(installed)
            val previousProcess = processRow(installed)
            installed.autoCommit = false
            installed.createStatement().use { it.execute(upgrade) }
            val migratedProcess = processRow(installed)
            assertEquals(previousProcess, migratedProcess.filterKeys { it !in PROCESS_UPGRADE_COLUMNS })
            for (column in PROCESS_UPGRADE_COLUMNS) {
                assertTrue(migratedProcess.containsKey(column), column)
                assertNull(migratedProcess[column], column)
            }
            val generatedUrl = checkNotNull(System.getProperty("openiam.durchstich.jdbcUrl"))
            DriverManager.getConnection(generatedUrl).use { generated ->
                assertEquals(catalog(generated), catalog(installed))
            }
            installed.commit()
        }
    }

    private fun processRow(connection: Connection): Map<String, Any?> = connection.createStatement().use { statement ->
        statement.executeQuery("SELECT * FROM blf_process_instance").use { rows ->
            assertTrue(rows.next())
            val columns = (1..rows.metaData.columnCount).associate { index ->
                rows.metaData.getColumnName(index) to rows.getObject(index)
            }
            assertTrue(!rows.next())
            columns
        }
    }

    private fun catalog(connection: Connection): List<List<String?>> = connection.createStatement().use { statement ->
        statement.executeQuery(CATALOG_QUERY).use { rows ->
            buildList {
                while (rows.next()) add((1..4).map(rows::getString))
            }
        }
    }

    private fun legacy(name: String): Connection = DriverManager.getConnection(createProbeDatabase(name)).also { connection ->
        connection.createStatement().use { statement ->
            statement.execute("SET TIME ZONE 'America/New_York'")
            val schema = checkNotNull(javaClass.getResource("/schema/record-types-legacy.sql")).readText()
            statement.execute(schema)
            statement.execute("""
                INSERT INTO blf_process_instance
                    (tenant_id, instance_id, package_id, definition_id, definition_version, package_digest,
                     trigger_event_id, trigger_occurred_at, causes, status, correlation_id, current_step, results,
                     step_attempts, next_run_at, lease_version)
                    VALUES ('bestandsmandant', '$PROCESS', 'paket', 'test', '1', 'digest', '$TRIGGER', '$TRIGGER_AT',
                        '$causes', 'RUNNING', '$correlation', 'step', '[3,1,2]', 0, $NEGATIVE, 0);
                INSERT INTO blf_audit (tenant_id, sequence, audit_id, actor_issuer, actor_principal_id, action,
                    object_kind, object_id, occurred_at, correlation_id, outcome, previous_hash, event_hash, appended_at)
                    VALUES ('bestandsmandant', 1, '$PROCESS', 'test', 'actor', 'write', 'OBJECT', '$PROCESS',
                        '$TRIGGER_AT', '$correlation', 'EXECUTED', 'prev', 'head', 'epoch');
                INSERT INTO blf_installation_audit_event (installation_id, sequence, audit_id, action, occurred_at,
                    correlation_id, outcome, previous_hash, event_hash, appended_at, payload)
                    VALUES ('test', 1, '$TRIGGER', 'write', '$TRIGGER_AT', '$correlation', 'EXECUTED',
                        'prev', 'head', 'epoch', '{}');
                INSERT INTO iam_provisioning_order (tenant_id, attempts, binding_id, causes, command_id, correlation_id,
                    created_at, desired, desired_version, lease_version, mapping_version, next_run_at, order_id,
                    outcome_unknown, read_retries, state, subject_id, subject_person_ids, subject_type_id, target_id,
                    verification, version, visible_until)
                    VALUES ('bestandsmandant', 0, 'target', '$causes', 'command', '$correlation', -1, '$legacyDesired',
                        1, 0, 1, $POSITIVE, '$PROCESS', FALSE, 0, 'PENDING', '$PROCESS', '["x","y"]', 'identity',
                        'target', '$legacyVerification', 1, -1001);
                INSERT INTO iam_account_creation (tenant_id, target_id, object_id, marker, created_at)
                    VALUES ('bestandsmandant', 'target', '$PROCESS', 'marker', 999);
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
            statement.executeQuery("SELECT pg_typeof(subject_person_ids)::text FROM iam_provisioning_order").use {
                assertTrue(it.next())
                assertEquals("text", it.getString(1))
            }
            statement.executeQuery("SELECT pg_typeof(created_at)::text FROM iam_account_creation").use {
                assertTrue(it.next())
                assertEquals("bigint", it.getString(1))
            }
        }
    }

    private fun assertTargetDocuments(rows: ResultSet) {
        val desired = rows.getString("desired")
        val verification = rows.getString("verification")
        for (column in listOf("desired", "verification")) {
            assertEquals("text", rows.metaData.getColumnTypeName(rows.findColumn(column)))
        }
        assertEquals(legacyDesired, desired)
        assertEquals(legacyVerification, verification)
        assertEquals(listOf(targetGrant), TargetObjectJson.read(desired).assignments)
        val parsed = JsonReader.read(verification) as Map<*, *>
        assertEquals(targetExternalId, parsed["externalId"])
        assertEquals(targetGrant, TargetObjectJson.grant((parsed["assignments"] as List<*>).single() as Map<*, *>))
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
        val PROCESS_UPGRADE_COLUMNS = setOf("awaited", "execution_pending", "execution_generation", "execution_retry_at",
            "execution_attempts", "wait_until")
        val CATALOG_TABLES = CORRELATION_TABLES + listOf("iam_account_creation", "blf_process_correlation", "blf_expected_event")
        val CATALOG_QUERY = """
            WITH tables AS (
                SELECT c.oid, c.relname FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
                WHERE n.nspname = 'public' AND c.relname IN (${CATALOG_TABLES.joinToString(",") { "'$it'" }})
            )
            SELECT t.relname, 'column' AS part, a.attname AS name,
                concat_ws('|', format_type(a.atttypid, a.atttypmod), a.attnotnull, pg_get_expr(d.adbin, d.adrelid)) AS definition
            FROM tables t JOIN pg_attribute a ON a.attrelid = t.oid
            LEFT JOIN pg_attrdef d ON d.adrelid = t.oid AND d.adnum = a.attnum
            WHERE a.attnum > 0 AND NOT a.attisdropped
            UNION ALL
            SELECT t.relname, 'constraint', c.conname, pg_get_constraintdef(c.oid)
            FROM tables t JOIN pg_constraint c ON c.conrelid = t.oid WHERE c.contype <> 'n'
            UNION ALL
            SELECT t.relname, 'index', c.relname, pg_get_indexdef(i.indexrelid)
            FROM tables t JOIN pg_index i ON i.indrelid = t.oid JOIN pg_class c ON c.oid = i.indexrelid
            ORDER BY relname, part, name
        """.trimIndent()
    }
}
