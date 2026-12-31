package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.SCHEMAABLEITUNG
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.SQLException
import java.util.UUID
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
     * @spec LH-FA-34 Happy · Reproduzierbares Schema, Adapter-Rundreise und wirksame Eindeutigkeit mit Index.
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
        val adapter = PostgresRegisteredObjectStore(DdlFixtureQuellen.schemaAbleitungTypes)
        val unit = PostgresUnitOfWork { DriverManager.getConnection(probeUrl) }
        roundTrip(unit, adapter, schemaDevice("happy-rundreise"))
        DriverManager.getConnection(probeUrl).use { connection ->
            checkTenantKeys(connection)
            checkIndex(connection)
            checkGeneratedConstraints(connection)
        }
        checkInstallationTables(probeUrl)
    }

    /** @spec LH-FA-34 Negative · Der Objektadapter benötigt beim Aufbau und im Betrieb allein die DML-Rolle. */
    @Test
    fun `Objektadapter startet und arbeitet mit DML-Rechten ohne Schemaverkehr`(umgebung: PersistenzTestumgebung) {
        val url = umgebung.datenbank(SCHEMAABLEITUNG, mandanten = false)
        configureDmlRole(umgebung, url)
        val before = DriverManager.getConnection(url).use { admin ->
            checkDmlRole(admin)
            admin.publicCatalog()
        }
        assertTrue("relation:obj_schema_device:r" in before)

        val jdbc = ObservedSchemaConnections { umgebung.connectionAs(url, DML_ROLE) }
        val unit = PostgresUnitOfWork(jdbc::open)
        val adapter = PostgresRegisteredObjectStore(DdlFixtureQuellen.schemaAbleitungTypes)
        assertTrue(jdbc.traces.isEmpty(), "der Aufbau fordert keine JDBC-Verbindung zur Schemaprüfung an")
        roundTrip(unit, adapter, schemaDevice("betrieb-rundreise"))

        val insert = "INSERT INTO obj_schema_device (tenant_id, id, schema_version, version, a_code, a_state) " +
            "VALUES (?, ?, ?, ?, ?, ?)"
        val history = "INSERT INTO obj_schema_device_history (tenant_id, id, schema_version, version, state) " +
            "VALUES (?, ?, ?, ?, ?)"
        val read = "SELECT * FROM obj_schema_device WHERE tenant_id = ? AND id = ?"
        val lock = "SELECT pg_advisory_xact_lock(?)"
        val readStand = "SELECT causes, setup, confirmed_from, confirmed_by FROM blf_stand_cause " +
            "WHERE tenant_id = ? AND stand_key = ?"
        val writeStand = "INSERT INTO blf_stand_cause (tenant_id, stand_key, object_type_id, object_id, " +
            "related_object_id, causes, setup, confirmed_from) VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON CONFLICT (tenant_id, stand_key) " +
            "DO UPDATE SET causes = excluded.causes, setup = excluded.setup"
        val positionStatements = List(3) { listOf(lock, readStand, writeStand) }.flatten()
        val positionExecutions = List(3) {
            listOf("execute" to lock, "executeQuery" to readStand, "executeUpdate" to writeStand)
        }.flatten()
        val start = listOf("setAutoCommit", "setTransactionIsolation")
        val end = listOf("commit", "close")
        val insertion = listOf(insert, history) + positionStatements
        assertEquals(
            listOf(
                SchemaConnectionTrace(
                    start + insertion.map { "prepareStatement" } + end,
                    insertion,
                    listOf("executeUpdate" to insert, "executeUpdate" to history) + positionExecutions,
                ),
                SchemaConnectionTrace(start + "prepareStatement" + end, listOf(read), listOf("executeQuery" to read)),
            ),
            jdbc.traces,
            "Schreib- und Lesetransaktion verwenden allein die erwarteten JDBC-Anweisungen",
        )
        DriverManager.getConnection(url).use { admin ->
            checkDmlRole(admin)
            assertEquals(before, admin.publicCatalog())
        }
    }

    private fun roundTrip(unit: PostgresUnitOfWork, adapter: PostgresRegisteredObjectStore, expected: ObjectInstance) {
        val scope = TransactionScope.Tenant(expected.tenantId)
        unit.execute(scope) { tx -> adapter.insertFixture(tx, expected.tenantId, expected) }
        val observed = unit.execute(scope) { tx ->
            adapter.find(tx, expected.tenantId, expected.typeId, expected.id, forUpdate = false)
        }
        assertEquals(expected, observed)
    }

    private fun schemaDevice(code: String) = ObjectInstance(
        TenantId("a"), UUID(0, 3), "schema_device", "v", 1,
        mapOf("code" to TypedValue.Text(code), "state" to TypedValue.Text("ACTIVE")),
    )

    private fun configureDmlRole(umgebung: PersistenzTestumgebung, url: String) {
        val database = url.substringBefore('?').substringAfterLast('/')
        umgebung.sql(url, """
            CREATE ROLE $DML_ROLE LOGIN;
            REVOKE CREATE, TEMPORARY ON DATABASE $database FROM PUBLIC;
            REVOKE CREATE ON SCHEMA public FROM PUBLIC;
            GRANT USAGE ON SCHEMA public TO $DML_ROLE;
            GRANT SELECT, INSERT ON public.obj_schema_device, public.obj_schema_device_history TO $DML_ROLE;
            GRANT SELECT, INSERT ON public.blf_stand_cause TO $DML_ROLE;
            GRANT UPDATE (causes, setup) ON public.blf_stand_cause TO $DML_ROLE;
        """.trimIndent())
    }

    private fun checkDmlRole(connection: Connection) {
        val privileges = connection.values("""
            SELECT (has_schema_privilege('$DML_ROLE', 'public', 'USAGE')
                AND NOT has_schema_privilege('$DML_ROLE', 'public', 'CREATE')
                AND NOT has_database_privilege('$DML_ROLE', current_database(), 'CREATE')
                AND NOT has_database_privilege('$DML_ROLE', current_database(), 'TEMPORARY')
                AND NOT EXISTS (
                    SELECT 1 FROM pg_class WHERE oid IN (
                        'public.obj_schema_device'::regclass, 'public.obj_schema_device_history'::regclass,
                        'public.blf_stand_cause'::regclass
                    ) AND pg_has_role('$DML_ROLE', pg_get_userbyid(relowner), 'MEMBER')
                ))::text
        """.trimIndent())
        assertEquals(listOf("true"), privileges, "der App-Rolle fehlen Schema-, Datenbank- und Eigentümerrechte")
    }

    private fun Connection.publicCatalog(): List<String> = values("""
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

    private companion object {
        const val DML_ROLE = "schema_adapter_dml"
    }
}

private data class SchemaConnectionTrace(
    val calls: List<String>,
    val prepared: List<String>,
    val executed: List<Pair<String, String>>,
)

/** Protokolliert die JDBC-Aufrufe und reicht sie an die echte Verbindung samt Originalausnahme weiter. */
private class ObservedSchemaConnections(private val connections: () -> Connection) {
    val traces = mutableListOf<SchemaConnectionTrace>()

    fun open(): Connection {
        val connection = connections()
        val calls = mutableListOf<String>()
        val prepared = mutableListOf<String>()
        val executed = mutableListOf<Pair<String, String>>()
        traces += SchemaConnectionTrace(calls, prepared, executed)
        return observing(Connection::class.java, connection) { method, args, invoke ->
            calls += method.name
            if (method.name == "prepareStatement") {
                val sql = args.first() as String
                prepared += sql
                observing(PreparedStatement::class.java, invoke() as PreparedStatement) { statementMethod, values, run ->
                    if (statementMethod.name.startsWith("execute")) {
                        executed += statementMethod.name to ((values.firstOrNull() as? String) ?: sql)
                    }
                    run()
                }
            } else invoke()
        }
    }

    private fun <T : Any> observing(
        type: Class<T>,
        target: T,
        call: (Method, Array<out Any?>, () -> Any?) -> Any?,
    ): T = type.cast(Proxy.newProxyInstance(javaClass.classLoader, arrayOf(type)) { _, method, arguments ->
        val args = arguments ?: emptyArray()
        call(method, args) {
            try {
                method.invoke(target, *args)
            } catch (failure: InvocationTargetException) {
                throw failure.targetException
            }
        }
    })
}
