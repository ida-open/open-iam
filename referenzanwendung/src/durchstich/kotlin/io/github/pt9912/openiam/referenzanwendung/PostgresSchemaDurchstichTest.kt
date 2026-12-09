package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.Unique
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Die aus Typmodulen abgeleitete Datei trägt den PostgreSQL-Nachweis nach LH-QA-34. */
class PostgresSchemaDurchstichTest {
    @TempDir
    lateinit var work: Path

    @Test
    fun `abgeleitetes Schema trennt Mandanten und setzt Schlüssel und Index durch`() {
        val first = schemaFromRegisteredTypes()
        val second = schemaFromRegisteredTypes()
        assertArrayEquals(first.toByteArray(), second.toByteArray())
        assertEquals(first.persistenceSchemaDigest, second.persistenceSchemaDigest)
        val probeUrl = installDerivedSchema("schema_ableitung", first, work)
        DriverManager.getConnection(probeUrl).use { connection ->
            checkTenantKeys(connection)
            checkIndex(connection)
            checkGeneratedConstraints(connection)
        }
        checkInstallationTables(probeUrl)
    }

    @Test
    fun `Produktdatenbank enthält die IAM-Modultabellen und das Command-Schema`() {
        val expected = listOf(
            "blf_command.created_at:timestamp with time zone",
            "blf_command.created_at_submicro:bigint",
            "iam_account_creation.marker:text",
            "iam_identity_lifecycle.ever_active:boolean",
            "iam_provisioning_order.desired_version:bigint",
            "iam_role_assignment.live_key:text",
            "iam_target_pair.stable_id:text",
        )
        val url = checkNotNull(System.getProperty("openiam.durchstich.jdbcUrl"))
        DriverManager.getConnection(url).use { connection ->
            val cases = expected.joinToString { "'${it.substringBefore(':')}'" }
            val actual = connection.values(
                "SELECT table_name || '.' || column_name || ':' || data_type FROM information_schema.columns " +
                    "WHERE table_schema = 'public' AND table_name || '.' || column_name IN ($cases) ORDER BY 1",
            )
            assertEquals(expected.sorted(), actual)
            assertEquals(listOf("iam_role_assignment_live_key", "iam_provisioning_order_target_subject_version").sorted(),
                connection.values(
                    "SELECT indexname FROM pg_indexes WHERE schemaname = 'public' AND indexdef LIKE 'CREATE UNIQUE%' " +
                        "AND indexname IN ('iam_role_assignment_live_key', " +
                        "'iam_provisioning_order_target_subject_version') ORDER BY 1",
                ))
        }
    }

    private fun checkInstallationTables(jdbcUrl: String) {
        val installation = "blf_installation_durchstich_record"
        val adapterTable = "blf_installation_audit_event"
        DriverManager.getConnection(jdbcUrl).use { connection ->
            assertEquals(listOf("0"), connection.values("SELECT count(*) FROM $adapterTable"))
        }
        val configured = PostgresRecordStore(javaClass.classLoader, listOf("durchstich-record"))
        val unconfigured = PostgresRecordStore()
        val unitOfWork = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
        val query = RecordQuery(limit = 1)
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            assertEquals(0L, configured.count(tx, null, installation, query))
            assertThrows(ScopeViolation::class.java) { configured.count(tx, null, adapterTable, query) }
            assertThrows(ScopeViolation::class.java) { unconfigured.count(tx, null, installation, query) }
        }
    }

    private fun schemaFromRegisteredTypes() = PostgresSchema.derive(
        TypeRegistry.register(listOf(ProbeModule())).snapshots, javaClass.classLoader, listOf("durchstich-record"),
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

    class ProbeModule : TypeModuleProvider {
        override val types = listOf(Device::class.java, Target::class.java)
    }

    @ObjectType("schema_device")
    @Relation(id = "schema_device_target", target = "schema_target")
    data class Device(@Unique val code: String, val state: State)

    enum class State { LOCKED, ACTIVE }

    @ObjectType("schema_target")
    class Target
}
