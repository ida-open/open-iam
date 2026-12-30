package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.UPGRADE_VORHER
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
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Der Vorschritt `postgresql-record-types.sql` des Adapters konvertiert die alten Referenzspalten der Altform
 * `record-types-legacy.sql` auf einer leeren Datenbank; die Hinwege der Migrationspaare `process-waiting-upgrade`,
 * `process-start-key-upgrade`, `process-original-state-upgrade` und `process-step-deferrals-upgrade` mit dem
 * Nachschritt `postgresql-process-start-key.sql` ergänzen danach das Prozessschema, und der Katalog gleicht dem einer
 * Kopie von `referenzschema`; `iam_account_creation` gleicht nach dem Vorschritt der Tabelle in `upgrade-vorher`, dem
 * Ausgang des Migrationspaars `account-creation-upgrade`.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PostgresRecordMigrationIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val correlation = "AbCdEf-".padEnd(128, 'Z')
    private val expectedCauses =
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://oidc", "a\u0000b")))
    private val causes = CauseSetCodec.write(expectedCauses)
    private val targetGrant =
        mapOf("kind" to "realm-role", "name" to "reports\u0000reader", "qualifier" to "group\u0000id")
    private val targetExternalId = "connector\u0000object"
    private val legacyGrant = """{"kind":"realm-role","name":"reports\u0000reader","qualifier":"group\u0000id"}"""
    private val legacyDesired = """{"assignments":[$legacyGrant],"externalId":null,"matchValue":{"text":"ada"},""" +
        """"objectClass":"user","state":"ACTIVE","subjectId":"$PROCESS"}"""
    private val legacyVerification = """{"assignments":[$legacyGrant],"externalId":"connector\u0000object",""" +
        """"stableId":null,"state":"ACTIVE","verifiedAt":999}"""

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    @Test
    fun `Vorschritt hält alte UUID Zeiten und JSON-Werte in einer Nicht-UTC-Sitzung`() {
        legacy().use { connection ->
            applyMigration(connection)
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT * FROM blf_process_instance").use { rows ->
                    assertTrue(rows.next())
                    assertEquals("bestandsmandant", rows.getString("tenant_id"))
                    assertEquals(64, rows.metaData.getPrecision(rows.findColumn("tenant_id")))
                    assertEquals(UUID.fromString(PROCESS), rows.getObject("instance_id", UUID::class.java))
                    assertEquals(UUID.fromString(TRIGGER), rows.getObject("trigger_event_id", UUID::class.java))
                    assertNull(rows.getObject("subject_id"))
                    assertEquals(TRIGGER_AT, instant(rows, "trigger_occurred_at"))
                    assertEquals(Instant.ofEpochMilli(NEGATIVE), instant(rows, "next_run_at"))
                    assertNull(rows.getObject("lease_until"))
                    assertCauses(rows)
                    assertEquals("jsonb", rows.metaData.getColumnTypeName(rows.findColumn("results")))
                    assertEquals("[3, 1, 2]", rows.getString("results"))
                }
                statement.executeQuery("SELECT * FROM iam_provisioning_order").use { rows ->
                    assertTrue(rows.next())
                    assertEquals(Instant.ofEpochMilli(POSITIVE), instant(rows, "next_run_at"))
                    assertEquals(Instant.ofEpochMilli(-1), instant(rows, "created_at"))
                    assertEquals(Instant.ofEpochMilli(-1001), instant(rows, "visible_until"))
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
        legacy().use { connection ->
            connection.createStatement().use {
                it.execute("UPDATE blf_installation_audit_event SET correlation_id = repeat('x', 129)")
            }
            assertEquals("22001", assertThrows(SQLException::class.java) { applyMigration(connection) }.sqlState)
            assertOldTypes(connection, 1)
            connection.createStatement().use { statement ->
                statement.execute("UPDATE blf_installation_audit_event SET correlation_id = '$correlation'")
                statement.execute("""
                    INSERT INTO blf_process_instance
                        (tenant_id, instance_id, package_id, definition_id, definition_version, package_digest,
                         trigger_event_id, trigger_occurred_at, subject_id, causes, status, correlation_id,
                         current_step, results, step_attempts, next_run_at, lease_version, lease_until)
                    SELECT tenant_id, upper(instance_id), package_id, 'andere-definition', definition_version,
                        package_digest, trigger_event_id, trigger_occurred_at, subject_id, causes, status,
                        correlation_id, current_step, results, step_attempts, next_run_at, lease_version, lease_until
                    FROM blf_process_instance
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

    /**
     * Vorschritt, die vier Prozess-Hinwege und der Nachschritt ergeben den Katalog einer Neuinstallation. Die
     * Bestandsinstanz bekommt ihren gewöhnlichen Startschlüssel; Ereignisversion, Urheber und die übrigen neuen Spalten
     * bleiben SQL-NULL.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Vorschritt und neutrales Prozessupgrade ergeben den Katalog einer Neuinstallation`() {
        val pairs = listOf(
            "process-waiting-upgrade", "process-start-key-upgrade", "process-original-state-upgrade",
            "process-step-deferrals-upgrade",
        )
        val upgrade = pairs.map(PersistenzTestumgebung::hinweg) +
            checkNotNull(javaClass.getResource("/META-INF/open-iam/postgresql-process-start-key.sql")).readText()
        legacy().use { installed ->
            val previousAudit = catalog(installed, AUDIT_TABLES)
            applyMigration(installed)
            val previousProcess = processRow(installed)
            installed.autoCommit = false
            installed.createStatement().use { statement -> upgrade.forEach(statement::execute) }
            val migratedProcess = processRow(installed)
            assertEquals(previousProcess, migratedProcess.filterKeys { it !in PROCESS_UPGRADE_COLUMNS + "start_key" })
            assertEquals("""["ordinary","test","$TRIGGER"]""", migratedProcess["start_key"])
            for (column in PROCESS_UPGRADE_COLUMNS) {
                assertTrue(migratedProcess.containsKey(column), column)
                assertNull(migratedProcess[column], column)
            }
            DriverManager.getConnection(umgebung.datenbank(REFERENZSCHEMA, mandanten = false)).use { generated ->
                assertEquals(catalog(generated, CATALOG_TABLES), catalog(installed, CATALOG_TABLES))
            }
            DriverManager.getConnection(umgebung.datenbank(UPGRADE_VORHER, mandanten = false)).use { before ->
                assertEquals(catalog(before, listOf(CREATION, ORDER)), catalog(installed, listOf(CREATION, ORDER)))
            }
            val correlation = { row: List<String?> -> row[1] == "column" && row[2] == "correlation_id" }
            assertEquals(previousAudit.filterNot(correlation), catalog(installed, AUDIT_TABLES).filterNot(correlation))
            for (table in AUDIT_TABLES) assertCorrelation(installed, table)
            installed.commit()
        }
    }

    /**
     * Der Hinweg `account-creation-upgrade` ergänzt gelieferte Kennung, ausstehendes erstes Aktivieren und die Tabelle
     * der Ausnehmungen und macht die Zielvorgabe des Auftrags optional: Nachweis, Paar und Auftrag des Bestands
     * behalten ihre Werte. `order-suspension-upgrade` ergänzt das Merkmal für einen weiteren Versuch nach Sperre.
     * Die neuen Spalten bleiben SQL-NULL, und der Katalog gleicht dem einer Neuinstallation.
     *
     * @spec SPEC-451 Nr. 5 und Nr. 7 leeres Merkmal für einen weiteren Versuch am Bestand
     * @spec SPEC-365 Nr. 3 a) die Spalten der gelieferten Kennung am Bestand
     */
    @Test
    fun `Upgrade der Kontoanlage erhält Nachweis und Paar und ergibt den Katalog einer Neuinstallation`() {
        DriverManager.getConnection(umgebung.datenbank(UPGRADE_VORHER)).use { installed ->
            installed.createStatement().use { statement ->
                statement.execute("""
                    INSERT INTO $CREATION (tenant_id, target_id, object_id, marker, created_at)
                        VALUES ('bestand', 'target', '$PROCESS', 'marker', '$TRIGGER_AT');
                    INSERT INTO $PAIR (tenant_id, target_id, subject_id, subject_type_id, target_type, desired_version,
                        ever_managed, external_id, stable_id, version)
                        VALUES ('bestand', 'target', '$PROCESS', 'identity', 'active-directory', 3, TRUE, 'cn', 'guid', 5);
                    INSERT INTO $ORDER (tenant_id, attempts, binding_id, causes, command_id, correlation_id, created_at,
                        desired, desired_version, lease_version, mapping_version, next_run_at, order_id, outcome_unknown,
                        read_retries, state, subject_id, subject_person_ids, subject_type_id, target_id, version)
                        VALUES ('bestand', 0, 'target', '$causes', 'command', '$correlation', '$TRIGGER_AT',
                        '$legacyDesired', 1, 0, 1, '$TRIGGER_AT', '$PROCESS', FALSE, 0, 'PENDING', '$PROCESS', '[]',
                        'identity', 'target', 1);
                """.trimIndent())
                val before = listOf(CREATION, PAIR, ORDER).associateWith { singleRow(installed, it) }
                statement.execute(PersistenzTestumgebung.hinweg("account-creation-upgrade"))
                assertEquals(
                    before.getValue(CREATION) + ("delivered_id" to null), singleRow(installed, CREATION),
                )
                assertEquals(before.getValue(PAIR) + ("activation_pending" to null), singleRow(installed, PAIR))
                assertEquals(before.getValue(ORDER).mapValues { it.value?.toString() },
                    singleRow(installed, ORDER).mapValues { it.value?.toString() })
                statement.execute(PersistenzTestumgebung.hinweg("order-suspension-upgrade"))
                val expected = before.getValue(ORDER).mapValues { it.value?.toString() } +
                    ("retry_after_suspension" to null)
                assertEquals(expected, singleRow(installed, ORDER).mapValues { it.value?.toString() })
                assertEquals(1, statement.executeUpdate("UPDATE $ORDER SET desired = NULL"), "ein bereinigter Auftrag")
                statement.execute(
                    "INSERT INTO $CREATION (tenant_id, target_id, object_id, delivered_id, created_at) " +
                        "VALUES ('bestand', 'target', '$TRIGGER', 'geliefert', '$TRIGGER_AT')",
                )
            }
            DriverManager.getConnection(umgebung.datenbank(REFERENZSCHEMA, mandanten = false)).use { generated ->
                val tables = listOf(CREATION, PAIR, ORDER, "iam_account_exemption")
                assertEquals(catalog(generated, tables), catalog(installed, tables))
            }
        }
    }

    private fun instant(rows: ResultSet, column: String): Instant =
        rows.getObject(column, OffsetDateTime::class.java).toInstant()

    private fun processRow(connection: Connection): Map<String, Any?> = singleRow(connection, "blf_process_instance")

    private fun singleRow(connection: Connection, table: String) = connection.createStatement().use { statement ->
        statement.executeQuery("SELECT * FROM $table").use { rows ->
            assertTrue(rows.next())
            val columns = (1..rows.metaData.columnCount).associate { index ->
                rows.metaData.getColumnName(index) to rows.getObject(index)
            }
            assertTrue(!rows.next())
            columns
        }
    }

    private fun catalog(connection: Connection, tables: List<String>): List<List<String?>> =
        connection.createStatement().use { statement ->
            statement.executeQuery(catalogQuery(tables)).use { rows ->
                buildList {
                    while (rows.next()) add((1..4).map(rows::getString))
                }
            }
        }

    private fun legacy(): Connection = DriverManager.getConnection(umgebung.leereDatenbank()).also { connection ->
        connection.createStatement().use { statement ->
            statement.execute("SET TIME ZONE 'America/New_York'")
            statement.execute(PersistenzTestumgebung.altform("record-types-legacy.sql"))
            statement.execute("""
                INSERT INTO blf_process_instance
                    (tenant_id, instance_id, package_id, definition_id, definition_version, package_digest,
                     trigger_event_id, trigger_occurred_at, causes, status, correlation_id, current_step, results,
                     step_attempts, next_run_at, lease_version)
                    VALUES ('bestandsmandant', '$PROCESS', 'paket', 'test', '1', 'digest', '$TRIGGER', '$TRIGGER_AT',
                        '$causes', 'RUNNING', '$correlation', 'step', '[3,1,2]', 0, $NEGATIVE, 0);
                INSERT INTO blf_audit (tenant_id, sequence, audit_id, actor_issuer, actor_principal_id, action,
                    object_kind, object_id, occurred_at, correlation_id, outcome, previous_hash, event_hash,
                    appended_at)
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
        assertEquals(listOf(targetGrant), (JsonReader.read(desired) as Map<*, *>)["assignments"])
        val parsed = JsonReader.read(verification) as Map<*, *>
        assertEquals(targetExternalId, parsed["externalId"])
        assertEquals(listOf(targetGrant), parsed["assignments"])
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
        const val CREATION = "iam_account_creation"
        const val PAIR = "iam_target_pair"
        const val ORDER = "iam_provisioning_order"
        const val PROCESS = "00000000-0000-0000-0000-0000000000ab"
        const val TRIGGER = "00000000-0000-0000-0000-0000000000cd"
        const val NEGATIVE = -86_400_001L
        const val POSITIVE = 1_710_054_000_001L
        val TRIGGER_AT: Instant = Instant.parse("2026-03-29T00:59:59.124567Z")
        val CORRELATION_TABLES =
            listOf("blf_process_instance", "blf_audit", "blf_installation_audit_event", ORDER)
        val PROCESS_UPGRADE_COLUMNS = setOf(
            "awaited", "execution_pending", "execution_generation", "execution_retry_at", "execution_attempts",
            "wait_until", "trigger_object_version", "trigger_causes", "path_changes", "branch_returns", "follow_up_of",
            "original_state", "own_writes", "start_revision", "block_waits", "step_deferrals",
        )
        val AUDIT_TABLES = listOf("blf_audit", "blf_installation_audit_event")
        val CATALOG_TABLES = CORRELATION_TABLES - AUDIT_TABLES - ORDER +
            listOf("blf_process_correlation", "blf_expected_event")

        fun catalogQuery(names: List<String>) = """
            WITH tables AS (
                SELECT c.oid, c.relname FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
                WHERE n.nspname = 'public' AND c.relname IN (${names.joinToString(",") { "'$it'" }})
            )
            SELECT t.relname, 'column' AS part, a.attname AS name,
                concat_ws('|', format_type(a.atttypid, a.atttypmod), a.attnotnull,
                    pg_get_expr(d.adbin, d.adrelid)) AS definition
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
