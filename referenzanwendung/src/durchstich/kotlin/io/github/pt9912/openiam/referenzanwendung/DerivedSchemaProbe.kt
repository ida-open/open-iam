package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchemaFile
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals

/** Installiert das aus dem Ableitungsergebnis erzeugte DDL in einer eigenen leeren PostgreSQL-Datenbank. */
internal fun installDerivedSchema(database: String, schema: PostgresSchemaFile, work: Path): String =
    installProbeDdl(database, generatePostgresDdl(work, schema.toByteArray()))

internal fun installProbeDdl(database: String, ddl: String): String =
    createProbeDatabase(database).also { probeUrl ->
        DriverManager.getConnection(probeUrl).use { connection ->
            connection.createStatement().use { it.execute(ddl) }
        }
    }

/** Legt neben der Datenbank des Durchstichs eine neue Datenbank an, gegebenenfalls aus einer Probekopie. */
internal fun createProbeDatabase(database: String, template: String? = null): String {
    val name = Regex("[a-z_][a-z0-9_]{0,62}")
    require(name.matches(database) && (template == null || name.matches(template))) { "ungültiger Datenbankname" }
    val copy = if (template == null) "" else " TEMPLATE $template"
    val jdbcUrl = checkNotNull(System.getProperty("openiam.durchstich.jdbcUrl"))
    DriverManager.getConnection(jdbcUrl).use { connection ->
        connection.createStatement().use { it.execute("CREATE DATABASE $database$copy") }
    }
    val query = jdbcUrl.substringAfter('?', "")
    return "${jdbcUrl.substringBefore('?').substringBeforeLast('/')}/$database?$query"
}

internal fun generatePostgresDdl(work: Path, schema: ByteArray): String {
    Files.write(work.resolve("schema.yaml"), schema)
    val status = runSchemaGenerator(work, "generate", "--source", "/probe/schema.yaml", "--target", "postgresql",
        "--output", "/probe/schema.sql", "--deterministic", "--strict")
    assertEquals(0, status, Files.readString(work.resolve("generator.log")))
    return Files.readString(work.resolve("schema.sql"))
}

internal fun runSchemaGenerator(work: Path, vararg arguments: String): Int {
    val image = checkNotNull(System.getenv("OPENIAM_DURCHSTICH_SCHEMA_GENERATOR")) {
        "Der gepinnte Schema-Generator fehlt. Einstieg: make durchstich"
    }
    val owner = "${Files.getAttribute(work, "unix:uid")}:${Files.getAttribute(work, "unix:gid")}"
    val process = ProcessBuilder(
        "docker", "run", "--rm", "--pull", "never", "--network", "none", "--user", owner,
        "--mount", "type=bind,source=$work,target=/probe", "-w", "/probe", image,
        "schema", *arguments,
    ).redirectErrorStream(true).redirectOutput(work.resolve("generator.log").toFile()).start()
    if (!process.waitFor(60, TimeUnit.SECONDS)) {
        process.destroyForcibly()
        error("Schema-Generator hat seine Laufzeit überschritten")
    }
    return process.exitValue()
}
