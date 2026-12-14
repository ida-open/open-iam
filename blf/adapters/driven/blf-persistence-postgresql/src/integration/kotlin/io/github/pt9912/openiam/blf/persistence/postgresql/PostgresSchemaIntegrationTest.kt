package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.SCHEMAABLEITUNG
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Das abgeleitete Schema der Typen `schema_device` und `schema_target` mit der Modulressource `durchstich-record`
 * trägt den PostgreSQL-Nachweis nach LH-QA-34: Die Ableitung aus dem Snapshot ist zweimal byte-gleich und gleicht
 * `schema.yaml` des Paars `schemaableitung`, und dessen DDL trennt Mandanten und setzt Schlüssel, Index und erzeugte
 * Constraints durch.
 */
@ExtendWith(MitPersistenzUmgebung::class)
class PostgresSchemaIntegrationTest {
    /**
     * @spec LH-QA-34 · reproduzierbare Ableitung aus demselben Snapshot
     * @spec SPEC-256 Nr. 2 bis 4, 10 und 11 · Tabellen, Schlüssel, Indizes und Mandant
     * @spec SPEC-446 Nr. 2 · Zugriff allein auf deklarierte Tabellen
     */
    @Test
    fun `abgeleitetes Schema trennt Mandanten und setzt Schlüssel und Index durch`(
        umgebung: PersistenzTestumgebung,
    ) {
        val first = schemaFromSnapshot()
        val second = schemaFromSnapshot()
        assertArrayEquals(first.toByteArray(), second.toByteArray())
        assertEquals(first.persistenceSchemaDigest, second.persistenceSchemaDigest)
        val fixture = checkNotNull(javaClass.getResourceAsStream("/ddl/$SCHEMAABLEITUNG/schema.yaml")).use {
            it.readAllBytes()
        }
        assertArrayEquals(fixture, first.toByteArray(), "das installierte DDL stammt aus diesem neutralen Schema")
        val probeUrl = umgebung.datenbank(SCHEMAABLEITUNG, mandanten = false)
        DriverManager.getConnection(probeUrl).use { connection ->
            checkTenantKeys(connection)
            checkIndex(connection)
            checkGeneratedConstraints(connection)
        }
        checkInstallationTables(probeUrl)
    }

    private fun checkInstallationTables(jdbcUrl: String) {
        val installation = "blf_installation_durchstich_record"
        val adapterTable = "blf_installation_audit_event"
        DriverManager.getConnection(jdbcUrl).use { connection ->
            assertEquals(listOf("0"), connection.values("SELECT count(*) FROM $adapterTable"))
        }
        val configured = PostgresRecordStore(
            DdlFixtureQuellen.modulKopien(SCHEMAABLEITUNG), listOf(DdlFixtureQuellen.SYSTEM_RECORD_MODUL),
        )
        val unconfigured = PostgresRecordStore()
        val unitOfWork = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
        val query = RecordQuery(limit = 1)
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            assertEquals(0L, configured.count(tx, null, installation, query))
            assertThrows(ScopeViolation::class.java) { configured.count(tx, null, adapterTable, query) }
            assertThrows(ScopeViolation::class.java) { unconfigured.count(tx, null, installation, query) }
        }
    }

    private fun schemaFromSnapshot() = PostgresSchema.derive(
        DdlFixtureQuellen.schemaAbleitungTypes, DdlFixtureQuellen.modulKopien(SCHEMAABLEITUNG),
        listOf(DdlFixtureQuellen.SYSTEM_RECORD_MODUL),
    )

    private fun checkTenantKeys(connection: Connection) {
        connection.execute(
            "INSERT INTO obj_schema_target (tenant_id, id, schema_version, version) VALUES ('b', '$targetId', 'v', 1)",
        )
        connection.execute(device("a", deviceId))
        connection.execute(device("b", deviceId))
        val query = "SELECT tenant_id FROM obj_schema_device WHERE id = '$deviceId' ORDER BY tenant_id"
        assertEquals(listOf("a", "b"), connection.values(query))
        val duplicate = assertThrows(SQLException::class.java) { connection.execute(device("a", targetId)) }
        assertEquals("23P01", duplicate.sqlState)
        assertEquals("23503", assertThrows(SQLException::class.java) { connection.execute(relation("a")) }.sqlState)
        connection.execute(relation("b"))
    }

    private fun checkIndex(connection: Connection) {
        val index = "ux_${Sha256.hex("obj_schema_device.a_code").take(16)}"
        val query = "EXPLAIN SELECT id FROM obj_schema_device WHERE tenant_id = 'a' " +
            "AND tenant_id IS NOT NULL AND a_code IS NOT NULL " +
            "AND JSON_ARRAY(tenant_id, a_code NULL ON NULL RETURNING jsonb) = " +
            "JSON_ARRAY('a'::text, to_jsonb('shared'::text) NULL ON NULL RETURNING jsonb)"
        connection.execute("SET enable_seqscan = off")
        assertTrue(connection.values(query).any { index in it })
        connection.execute("ALTER TABLE obj_schema_device DROP CONSTRAINT $index")
        assertFalse(connection.values(query).any { index in it })
    }

    private fun checkGeneratedConstraints(connection: Connection) {
        val invalidState = assertThrows(SQLException::class.java) {
            connection.execute(
                "UPDATE obj_schema_device SET a_state = 'UNKNOWN' WHERE tenant_id = 'a' AND id = '$deviceId'",
            )
        }
        assertEquals("23514", invalidState.sqlState)
        assertTrue(invalidState.message.orEmpty().contains("ck_a_state"))

        val headInsert = "INSERT INTO blf_installation_audit_head (singleton, installation_id, root_hash, sequence) "
        connection.execute(headInsert + "VALUES (TRUE, 'schema-probe', 'probe-root', 0)")
        assertEquals(
            listOf("schema-probe"),
            connection.values("SELECT installation_id FROM blf_installation_audit_head WHERE singleton = TRUE"),
        )
        assertEquals(
            listOf("ck_blf_installation_audit_singleton"),
            connection.values(
                "SELECT conname FROM pg_constraint WHERE conrelid = 'blf_installation_audit_head'::regclass " +
                    "AND contype = 'c'",
            ),
        )
        val extraHead = assertThrows(SQLException::class.java) {
            connection.execute(headInsert + "VALUES (FALSE, 'schema-probe', 'probe-root', 0)")
        }
        assertEquals("23514", extraHead.sqlState)
        assertTrue(extraHead.message.orEmpty().contains("ck_blf_installation_audit_singleton"))
    }

    private fun device(tenant: String, id: String): String =
        "INSERT INTO obj_schema_device (tenant_id, id, schema_version, version, a_code, a_state) " +
            "VALUES ('$tenant', '$id', 'v', 1, to_jsonb('shared'::text), 'ACTIVE')"

    private fun relation(tenant: String): String =
        "INSERT INTO rel_schema_device_target (tenant_id, relation_id, source_id, target_id, version) " +
            "VALUES ('$tenant', '$targetId', '$deviceId', '$targetId', 1)"

    private fun Connection.execute(sql: String) = createStatement().use { it.execute(sql) }

    private fun Connection.values(sql: String): List<String> = createStatement().use { statement ->
        statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
    }

    private val deviceId = "00000000-0000-0000-0000-000000000001"
    private val targetId = "00000000-0000-0000-0000-000000000002"
}
