package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresModuleInventory
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayCatalogSetup
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchemaFile
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.util.UUID
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals

/**
 * Installiert das aus dem Ableitungsergebnis erzeugte DDL in einer eigenen leeren PostgreSQL-Datenbank, mit [modules]
 * samt Nachweis der Modultabellen.
 */
internal fun installDerivedSchema(
    database: String, schema: PostgresSchemaFile, work: Path, modules: PostgresModuleInventory? = null,
): String {
    val ddl = generatePostgresDdl(work, schema.toByteArray())
    val setup = schema.replayInventory?.let { PostgresReplayCatalogSetup.newInstallation(it, modules) }.orEmpty()
    return installProbeDdl(database, ddl + "\n" + setup)
}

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
        "Der gepinnte Schema-Generator fehlt. Einstieg: make e2e-embedded"
    }
    val owner = "${Files.getAttribute(work, "unix:uid")}:${Files.getAttribute(work, "unix:gid")}"
    val limits = System.getenv("OPENIAM_EMBEDDED_PROJECT")?.let { project ->
        val directory = Path.of(checkNotNull(System.getenv("OPENIAM_EMBEDDED_GENERATORS")))
        val id = directory.resolve(UUID.randomUUID().toString())
        arrayOf("--memory", "384m", "--cpus", "1", "--label", "openiam.embedded=$project", "--cidfile", id.toString())
    }.orEmpty()
    val process = ProcessBuilder(
        "docker", "run", "--rm", *limits, "--pull", "never", "--network", "none", "--user", owner,
        "--mount", "type=bind,source=$work,target=/probe", "-w", "/probe", image,
        "schema", *arguments,
    ).redirectErrorStream(true).redirectOutput(work.resolve("generator.log").toFile()).start()
    if (!process.waitFor(60, TimeUnit.SECONDS)) {
        process.destroyForcibly()
        error("Schema-Generator hat seine Laufzeit überschritten")
    }
    return process.exitValue()
}

internal fun schemaResource(path: String): ByteArray =
    checkNotNull(DerivedSchemaProbe::class.java.getResourceAsStream(path)) { "Schema fehlt: $path" }.use { it.readBytes() }

private object DerivedSchemaProbe

/** Wählt benannte Tabellenblöcke aus der kanonischen YAML-Ausgabe des Schemaableiters. */
internal fun schemaTables(schema: ByteArray, names: Set<String>): ByteArray {
    val text = schema.decodeToString()
    val blocks = Regex("(?m)^  ([a-z0-9_]+):\n(?:    [^\n]*\n)+").findAll(text)
        .filter { it.groupValues[1] in names }.toList()
    require(blocks.map { it.groupValues[1] }.toSet() == names) { "Tabelle fehlt im neutralen Schema" }
    val version = text.lineSequence().single { it.startsWith("version:") }
    val header = text.substringBefore("tables:\n") + "tables:\n"
    return (header + blocks.joinToString("") { it.value } + "$version\n").encodeToByteArray()
}

internal fun generatePostgresMigration(work: Path, source: ByteArray, target: ByteArray): Pair<String, String> {
    Files.write(work.resolve("before.yaml"), source)
    Files.write(work.resolve("after.yaml"), target)
    val status = runSchemaGenerator(work, "migrate", "--source=/probe/after.yaml", "--target=file:/probe/before.yaml",
        "--dialect=postgresql", "--target-version=19", "--strict", "--output=/probe/up.sql",
        "--generate-rollback", "--rollback-output=/probe/down.sql")
    assertEquals(0, status, Files.readString(work.resolve("generator.log")))
    return Files.readString(work.resolve("up.sql")) to Files.readString(work.resolve("down.sql"))
}
