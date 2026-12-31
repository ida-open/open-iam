package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.archive.postgresql.ArchiveDatabaseConfiguration
import io.github.pt9912.openiam.blf.archive.postgresql.ArchiveTlsProfile
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.testing.pki.TestPki
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions
import java.util.Base64
import java.util.UUID
import java.util.concurrent.TimeUnit

/** Der separate Dienst und die Test-PKI leben im Durchstichlauf. */
internal class ArchivePostgresFixture(private val isolatedDirectory: Path? = null) : AutoCloseable {
    private val directory = isolatedDirectory ?: Path.of(embeddedSetting("OPENIAM_ARCHIVE_DIR"))
    private val project = embeddedSetting("OPENIAM_ARCHIVE_COMPOSE_PROJECT").let { name ->
        if (isolatedDirectory == null) name else "$name-iam-${UUID.randomUUID().toString().take(8)}"
    }
    private val compose = listOf("docker", "compose", "-p", project) +
        required("OPENIAM_ARCHIVE_COMPOSE_FILES").split(':').flatMap { listOf("-f", it) }
    private val writerPassword = UUID.randomUUID().toString()
    private val purgerPassword = UUID.randomUUID().toString()
    private val ownerPassword = UUID.randomUUID().toString()
    private val pki = TestPki()
    private val issuer = pki.intermediate("Archiv-Zwischenstelle")
    private val leaf = pki.leaf(issuer, commonName = ARCHIVE_CERTIFICATE_CN)
    private val writerRef = SecretRef("archive", "writer")
    private val purgerRef = SecretRef("archive", "purger")
    val roots get() = pki.anchors()
    private val trustFile = directory.resolve("trust.pem")
    private val writerFile = directory.resolve("writer.json")
    private val purgerFile = directory.resolve("purger.json")
    val secrets = DateiSecretProvider(mapOf(
        writerRef to SecretFile(writerFile, SecretKind.CLIENT_CREDENTIALS),
        purgerRef to SecretFile(purgerFile, SecretKind.CLIENT_CREDENTIALS),
    ))

    init {
        try {
            materialize()
            start()
            install()
        } catch (failure: Throwable) {
            runCatching { close() }
            throw failure
        }
    }

    private fun materialize() {
        val server = Files.createDirectories(directory.resolve("postgres"))
        protectedFile(server.resolve("admin.password"), ownerPassword)
        writeLeaf(leaf)
        Files.writeString(trustFile, pem("CERTIFICATE", pki.root.certificate.encoded))
        Files.writeString(server.resolve("pg_hba.conf"), """
            local all postgres trust
            hostssl archive archive_writer,archive_purger all scram-sha-256
        """.trimIndent() + "\n")
        credential(writerFile, WRITER, writerPassword)
        credential(purgerFile, PURGER, purgerPassword)
    }

    private fun writeLeaf(serverLeaf: TestPki.Leaf) {
        val server = directory.resolve("postgres")
        val keyFile = server.resolve("server.key")
        val key = pem("PRIVATE KEY", serverLeaf.key.encoded)
        if (Files.exists(keyFile)) Files.writeString(keyFile, key) else protectedFile(keyFile, key)
        Files.writeString(server.resolve("server.pem"),
            (listOf(serverLeaf.certificate) + serverLeaf.chain).joinToString("") { pem("CERTIFICATE", it.encoded) })
    }

    private fun install() {
        val schema = generatePostgresDdl(Files.createDirectories(directory.resolve("schema")), PostgresArchive.schema())
        sql("""
            CREATE ROLE archive_owner NOLOGIN;
            CREATE ROLE $WRITER LOGIN NOINHERIT PASSWORD '$writerPassword';
            CREATE ROLE $PURGER LOGIN NOINHERIT PASSWORD '$purgerPassword';
            REVOKE ALL ON DATABASE archive FROM PUBLIC;
            GRANT CONNECT ON DATABASE archive TO $WRITER, $PURGER;
            CREATE SCHEMA abl AUTHORIZATION archive_owner;
            SET ROLE archive_owner;
            SET search_path = abl;
            $schema
            GRANT USAGE ON SCHEMA abl TO $WRITER, $PURGER;
            GRANT SELECT, INSERT ON abl.blf_archive_deletion, abl.blf_archive_mark TO $WRITER;
            GRANT SELECT, DELETE ON abl.blf_archive_mark TO $PURGER;
        """.trimIndent())
    }

    /** Zweite Verbindung zu derselben Datenbank für die Gegenprobe zur Trennung der Datenhaltung. */
    fun dataConnection(): () -> java.sql.Connection {
        val url = "jdbc:postgresql://127.0.0.1:${port()}/archive"
        val properties = java.util.Properties().apply {
            setProperty("sslmode", "verify-full")
            setProperty("sslrootcert", trustFile.toString())
            setProperty("user", WRITER)
            setProperty("password", writerPassword)
        }
        return { java.sql.DriverManager.getConnection(url, properties) }
    }

    fun archive() = PostgresArchive(configuration(), secrets, ArchiveTlsProfile(roots))

    fun configuration() = ArchiveDatabaseConfiguration("127.0.0.1", port(), "archive", "abl", writerRef, purgerRef)

    fun port(): Int = run("port", "archive", "5432").trim().substringAfterLast(':').toInt()

    fun sql(sql: String): String = run("exec", "-T", "archive", "psql", "-U", "postgres", "-d", "archive",
        "-v", "ON_ERROR_STOP=1", "-At", "-1", "-f", "-", input = sql)

    fun stop() { run("stop", "archive") }

    fun start() {
        System.getenv("OPENIAM_EMBEDDED_ARCHIVES")?.let { root ->
            Files.writeString(Path.of(root).resolve(project), project)
        }
        run("up", "-d", "--wait", "--pull", "never", "archive")
    }

    override fun close() {
        try {
            if (isolatedDirectory == null) stop() else run("down", "-v", "--remove-orphans")
        } finally {
            pki.close()
        }
    }

    private fun run(vararg args: String, input: String? = null): String {
        val log = Files.createTempFile(directory, "compose-", ".log")
        try {
            val builder = ProcessBuilder(compose + args).redirectErrorStream(true).redirectOutput(log.toFile())
            builder.environment()["OPENIAM_ARCHIVE_DIR"] = directory.toString()
            val process = builder.start()
            process.outputStream.bufferedWriter().use { writer -> input?.let(writer::write) }
            if (!process.waitFor(COMPOSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                error("Das Archiv-Testkommando hat seine Laufzeit überschritten")
            }
            val output = Files.readString(log)
            check(process.exitValue() == 0) {
                val redacted = listOf(writerPassword, purgerPassword, ownerPassword).fold(output) { text, secret ->
                    text.replace(secret, "[geschützt]")
                }
                "Archiv-Testkommando ${args.first()}, Exit ${process.exitValue()}: $redacted"
            }
            return output
        } finally {
            Files.deleteIfExists(log)
        }
    }

    private fun protectedFile(path: Path, text: String) {
        Files.createFile(path, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")))
        Files.writeString(path, text)
    }

    private fun credential(path: Path, role: String, password: String) = protectedFile(path,
        CanonicalJson.write(mapOf("clientId" to role, "clientSecret" to password)))

    private fun pem(type: String, bytes: ByteArray): String {
        val content = Base64.getMimeEncoder(64, byteArrayOf('\n'.code.toByte())).encodeToString(bytes)
        return "-----BEGIN $type-----\n$content\n-----END $type-----\n"
    }

    companion object {
        const val WRITER = "archive_writer"
        const val PURGER = "archive_purger"
        private const val ARCHIVE_CERTIFICATE_CN = "archive.test.invalid"
        private const val COMPOSE_TIMEOUT_SECONDS = 90L

        private fun required(name: String) = checkNotNull(System.getenv(name)) { "Durchstich-Umgebung fehlt ($name)" }
    }
}
