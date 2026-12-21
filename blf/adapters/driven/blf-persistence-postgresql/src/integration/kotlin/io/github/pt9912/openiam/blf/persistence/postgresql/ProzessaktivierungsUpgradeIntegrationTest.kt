package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.PROZESSAKTIVIERUNG_VORHER
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.ddl
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/** Der externe Einrichtungsweg prüft echte alte Katalogquittungen und installiert nur die beiden neuen Tabellen. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class ProzessaktivierungsUpgradeIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val tenant = ContractTenants.A
    private val scope = TransactionScope.Tenant(tenant)
    private val records = PostgresRecordStore(DdlFixtureQuellen.modulKopien("referenzschema"), listOf("blf-process", "blf-catalog"))

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /** @spec SPEC-005 Nr. 6 Der Wirkbeginn einer aktiven Definition stammt aus der Aktivierung. */
    @Test
    fun `aktiver Prozess stoppt Einrichtung ohne Daten- oder DDL-Aenderung`() {
        val url = umgebung.datenbank(PROZESSAKTIVIERUNG_VORHER)
        stand(url, activeProcess = true)
        val before = snapshot(url)
        val catalog = catalog(url)
        val error = assertThrows(IllegalStateException::class.java) { install(url) }
        assertTrue(error.message.orEmpty().contains(tenant.value))
        assertTrue(error.message.orEmpty().contains("frist/2"))
        assertEquals(before, snapshot(url))
        assertEquals(catalog, catalog(url))
    }

    /** @spec SPEC-463 Nr. 3 und Nr. 4 Kanonischer Inhalt und Digest des aktiven Stands müssen übereinstimmen. */
    @Test
    fun `unklarer aktiver Stand stoppt Einrichtung`() {
        val url = umgebung.datenbank(PROZESSAKTIVIERUNG_VORHER)
        stand(url, activeProcess = false)
        umgebung.sql(url, "UPDATE blf_rule_package_receipt SET content = '{}' WHERE version = '2'")
        val before = snapshot(url)
        val catalog = catalog(url)
        val error = assertThrows(IllegalStateException::class.java) { install(url) }
        assertTrue(error.message.orEmpty().contains("unklarer Stand"))
        assertEquals(before, snapshot(url))
        assertEquals(catalog, catalog(url))
    }

    /**
     * @spec SPEC-005 Nr. 3 Gebundene alte Instanz und Stand bleiben erhalten.
     * @spec SPEC-256 Nr. 6 Aus der Modulressource erzeugtes Schema.
     */
    @Test
    fun `frueherer Prozessstand und wartende Instanz bleiben beim Upgrade erhalten`() {
        for (history in listOf(false, true)) {
            val url = umgebung.datenbank(PROZESSAKTIVIERUNG_VORHER)
            stand(url, activeProcess = false, history = history)
            val before = snapshot(url)
            install(url)
            assertEquals(before, snapshot(url))
            assertEquals(listOf("0"), values(url, "SELECT count(*) FROM blf_process_abort"))
            assertEquals(listOf("0"), values(url, "SELECT count(*) FROM blf_process_effective"))
            val fresh = umgebung.datenbank(REFERENZSCHEMA)
            assertEquals(catalog(fresh), catalog(url))
        }
    }

    /** @spec SPEC-256 Nr. 6 Die schema-abgeleitete Ergänzung umfasst beide neuen Tabellen. */
    @Test
    fun `bereits vorhandene eine oder beide Zieltabellen stoppen die Einrichtung`() {
        for (remove in listOf(null, "blf_process_abort", "blf_process_effective")) {
            val url = umgebung.datenbank(PROZESSAKTIVIERUNG_VORHER)
            stand(url, activeProcess = false)
            umgebung.sql(url, ddl("prozessaktivierung"))
            if (remove != null) umgebung.sql(url, "DROP TABLE $remove")
            val before = snapshot(url)
            val catalog = catalog(url)
            val error = assertThrows(IllegalStateException::class.java) { install(url) }
            assertTrue(error.message.orEmpty().contains("Zieltabelle bereits vorhanden"))
            assertEquals(before, snapshot(url))
            assertEquals(catalog, catalog(url))
        }
    }

    private fun stand(url: String, activeProcess: Boolean, history: Boolean = false) {
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val old = RulePackageReader.read(file("1", true), null)
        val active = RulePackageReader.read(file("2", activeProcess), null)
        unit.execute(scope) { tx ->
            if (history) {
                records.insert(tx, tenant, "blf_rule_package_receipt", receipt(old.canonical, old.digest, "1", 1))
                records.insert(tx, tenant, "blf_rule_package_lifecycle", lifecycle(old.digest, "1", "RETIRED"))
                records.insert(tx, tenant, "blf_process_instance", Record(mapOf(
                    "instance_id" to RecordValue.Uuid(UUID(0, 1)), "package_id" to text("frist"),
                    "definition_id" to text("a"), "definition_version" to text("1"), "package_digest" to text(old.digest),
                    "trigger_event_id" to RecordValue.Uuid(UUID(0, 2)), "trigger_occurred_at" to RecordValue.DateTime(Instant.EPOCH),
                    "causes" to text("{}"), "status" to text("RUNNING"), "correlation_id" to text("c"),
                    "current_step" to text("wait"), "results" to RecordValue.Json("[]"), "step_attempts" to TypedValue.Integer(0),
                    "next_run_at" to RecordValue.DateTime(Instant.EPOCH), "lease_version" to TypedValue.Integer(0),
                )))
            }
            records.insert(tx, tenant, "blf_rule_package_receipt", receipt(active.canonical, active.digest, "2", 2))
            records.insert(tx, tenant, "blf_rule_package_lifecycle", lifecycle(active.digest, "2", "PUBLISHED"))
            records.insert(tx, tenant, "blf_rule_package_state", Record(mapOf(
                "package_id" to text("frist"), "state_key" to text("package:frist"), "active_version" to text("2"),
                "active_digest" to text(active.digest), "active_sequence" to TypedValue.Integer(2),
                "highest_sequence" to TypedValue.Integer(2), "revision" to TypedValue.Integer(1),
            )))
        }
    }

    private fun file(version: String, withProcess: Boolean): ByteArray {
        val process = if (withProcess) """[{"id":"a","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity"},
            "steps":[{"stepId":"wait","type":"WAIT_FOR_TIMER","durationSeconds":"30"}]}]""" else "[]"
        return """{"formatVersion":"1","packageId":"frist","version":"$version","schemaRefs":["identity"],
            "processes":$process}""".toByteArray()
    }

    private fun receipt(content: String, digest: String, version: String, sequence: Long) = Record(mapOf(
        "package_id" to text("frist"), "version" to text(version), "digest" to text(digest), "content" to text(content),
        "received_at" to text(Instant.EPOCH.toString()), "sequence" to TypedValue.Integer(sequence), "signatures" to text("[]"),
    ))

    private fun lifecycle(digest: String, version: String, status: String) = Record(mapOf(
        "package_id" to text("frist"), "version" to text(version), "digest" to text(digest), "status" to text(status),
    ))

    private fun install(url: String) = DriverManager.getConnection(url).use {
        PostgresProcessActivationUpgrade.install(it, ddl("prozessaktivierung"))
    }

    private fun snapshot(url: String) = listOf("blf_rule_package_state", "blf_rule_package_lifecycle",
        "blf_rule_package_receipt", "blf_process_instance", "blf_tenant").associateWith { table ->
        values(url, "SELECT row_to_json(t)::text FROM $table AS t ORDER BY 1")
    }

    private fun values(url: String, sql: String): List<String> = DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
    }

    private fun catalog(url: String) = values(url, """
        SELECT 'relation:' || c.relname || ':' || c.relkind::text
            FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace WHERE n.nspname = 'public'
        UNION ALL
        SELECT 'column:' || c.relname || ':' || a.attname || ':' || format_type(a.atttypid, a.atttypmod)
                || ':' || a.attnotnull::text || ':' || COALESCE(pg_get_expr(d.adbin, d.adrelid), '')
            FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
            JOIN pg_attribute a ON a.attrelid = c.oid
            LEFT JOIN pg_attrdef d ON d.adrelid = c.oid AND d.adnum = a.attnum
            WHERE n.nspname = 'public' AND a.attnum > 0 AND NOT a.attisdropped
        UNION ALL
        SELECT 'constraint:' || c.relname || ':' || k.conname || ':' || pg_get_constraintdef(k.oid)
            FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
            JOIN pg_constraint k ON k.conrelid = c.oid WHERE n.nspname = 'public'
        UNION ALL
        SELECT 'index:' || indexname || ':' || indexdef FROM pg_indexes WHERE schemaname = 'public'
        ORDER BY 1
    """.trimIndent())

    private fun text(value: String) = TypedValue.Text(value)
}
