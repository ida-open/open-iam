package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.Unique
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.concurrent.TimeUnit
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
        Files.write(work.resolve("schema.yaml"), first.toByteArray())
        val ddl = generate()
        val jdbcUrl = checkNotNull(System.getProperty("openiam.durchstich.jdbcUrl"))
        val database = "schema_ableitung"
        DriverManager.getConnection(jdbcUrl).use { it.execute("CREATE DATABASE $database") }
        val query = jdbcUrl.substringAfter('?', "")
        val probeUrl = "${jdbcUrl.substringBefore('?').substringBeforeLast('/')}/$database?$query"
        DriverManager.getConnection(probeUrl).use { connection ->
            connection.execute(ddl)
            checkTenantKeys(connection)
            checkIndex(connection)
        }
    }

    private fun schemaFromRegisteredTypes() = PostgresSchema.derive(
        TypeRegistry.register(listOf(ProbeModule())).snapshots, javaClass.classLoader, emptyList(),
    )

    private fun generate(): String {
        val image = checkNotNull(System.getenv("OPENIAM_DURCHSTICH_SCHEMA_GENERATOR")) {
            "Der gepinnte Schema-Generator fehlt. Einstieg: make durchstich"
        }
        val owner = "${Files.getAttribute(work, "unix:uid")}:${Files.getAttribute(work, "unix:gid")}"
        val process = ProcessBuilder(
            "docker", "run", "--rm", "--pull", "never", "--network", "none", "--user", owner,
            "--mount", "type=bind,source=$work,target=/probe", "-w", "/probe", image,
            "schema", "generate", "--source", "/probe/schema.yaml", "--target", "postgresql", "--output",
            "/probe/schema.sql", "--deterministic", "--strict",
        ).redirectErrorStream(true).redirectOutput(work.resolve("generator.log").toFile()).start()
        if (!process.waitFor(60, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            error("Schema-Generator hat seine Laufzeit überschritten")
        }
        assertEquals(0, process.exitValue(), Files.readString(work.resolve("generator.log")))
        return Files.readString(work.resolve("schema.sql"))
    }

    private fun checkTenantKeys(connection: Connection) {
        connection.execute(
            "INSERT INTO obj_schema_target (tenant_id, id, schema_version, version) VALUES ('b', '$targetId', 'v', 1)",
        )
        connection.execute(device("a", deviceId))
        connection.execute(device("b", deviceId))
        val query = "SELECT tenant_id FROM obj_schema_device WHERE id = '$deviceId' ORDER BY tenant_id"
        assertEquals(listOf("a", "b"), connection.values(query))
        val duplicate = assertThrows(SQLException::class.java) { connection.execute(device("a", targetId)) }
        assertEquals("23505", duplicate.sqlState)
        assertEquals("23503", assertThrows(SQLException::class.java) { connection.execute(relation("a")) }.sqlState)
        connection.execute(relation("b"))
    }

    private fun checkIndex(connection: Connection) {
        val index = "ux_${Sha256.hex("obj_schema_device.a_code").take(16)}"
        val query = "EXPLAIN SELECT id FROM obj_schema_device WHERE tenant_id = 'a' AND a_code = 'shared'"
        connection.execute("SET enable_seqscan = off")
        assertTrue(connection.values(query).any { index in it })
        connection.execute("DROP INDEX $index")
        assertFalse(connection.values(query).any { index in it })
    }

    private fun device(tenant: String, id: String): String =
        "INSERT INTO obj_schema_device (tenant_id, id, schema_version, version, a_code) " +
            "VALUES ('$tenant', '$id', 'v', 1, 'shared')"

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
    data class Device(@Unique val code: String)

    @ObjectType("schema_target")
    class Target
}
