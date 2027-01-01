package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.testing.pki.TestPki
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.sql.Connection
import java.sql.DriverManager
import java.util.Base64
import java.util.Properties
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Testumgebung der Integrationseinheit (SPEC-542 Anm. 10 Nr. 2): die Dienste aus `src/integration/compose.yaml` unter
 * dem Compose-Projekt des Laufs, die Test-PKI und die Zugangsdaten im Speicher. Schlüssel, Zertifikate und das
 * Kennwort entstehen je Lauf und kommen nach `up --no-start` mit `docker compose cp` in den Dienst `archive`
 * (Nr. 3 c)).
 * Das Schema ist das eingecheckte DDL `ddl/schema.sql` (Nr. 8). Die Dienste entfernt `tools/repo/integration-test.sh`.
 */
internal class ArchiveTestumgebung : AutoCloseable {
    private val directory = Files.createTempDirectory("archiv-integration")
    private val compose = listOf("docker", "compose", "-p", eigenschaft("openiam.integration.composeProjekt"),
        "-f", eigenschaft("openiam.integration.composeDatei"))
    private val writerPassword = UUID.randomUUID().toString()
    private val purgerPassword = UUID.randomUUID().toString()
    private val ownerPassword = UUID.randomUUID().toString()
    private val pki = TestPki()
    private val issuer = pki.intermediate("Archiv-Zwischenstelle")
    private val leaf = pki.leaf(issuer, commonName = ARCHIVE_CERTIFICATE_CN)
    private val writerRef = SecretRef("archive", "writer")
    private val purgerRef = SecretRef("archive", "purger")
    private val zugaenge = ConcurrentHashMap<SecretRef, SecretValue>()
    val roots get() = pki.anchors()
    val certificateStatus get() = synchronized(pki.answered) { pki.answered.toList() }
    val trustFile: Path = directory.resolve("trust.pem")
    val secrets = SecretProvider { reference -> checkNotNull(zugaenge[reference]) { "kein Zugang $reference" } }

    init {
        try {
            materialize()
            run("up", "--no-start", "--pull", "never")
            copyInput()
            run("up", "-d", "--wait", "--pull", "never", "datenhaltung")
            start()
            install()
        } catch (failure: Throwable) {
            runCatching { close() }
            throw failure
        }
    }

    private fun materialize() {
        val input = Files.createDirectories(directory.resolve("input"))
        Files.writeString(input.resolve("admin.password"), ownerPassword)
        writeLeaf(leaf)
        Files.writeString(trustFile, pem("CERTIFICATE", pki.root.certificate.encoded))
        zugaenge[writerRef] = SecretValue.ClientCredentials(WRITER, writerPassword)
        zugaenge[purgerRef] = SecretValue.ClientCredentials(PURGER, purgerPassword)
    }

    private fun writeLeaf(serverLeaf: TestPki.Leaf) {
        val input = directory.resolve("input")
        Files.writeString(input.resolve("server.key"), pem("PRIVATE KEY", serverLeaf.key.encoded))
        Files.writeString(input.resolve("server.pem"),
            (listOf(serverLeaf.certificate) + serverLeaf.chain).joinToString("") { pem("CERTIFICATE", it.encoded) })
    }

    private fun copyInput() { run("cp", "${directory.resolve("input")}/.", "archive:/archive-input") }

    /** Ersetzt das Zugangsgeheimnis des Schreibers, etwa durch ein falsches. */
    fun writerSecret(secret: String) { zugaenge[writerRef] = SecretValue.ClientCredentials(WRITER, secret) }

    fun writerPassword() = writerPassword

    fun <T> withServerLeaf(serverLeaf: TestPki.Leaf, verify: () -> T): T {
        stop()
        return try {
            writeLeaf(serverLeaf)
            copyInput()
            start()
            verify()
        } finally {
            stop()
            writeLeaf(leaf)
            copyInput()
            start()
        }
    }

    fun anchorsWithLeaf(serverLeaf: TestPki.Leaf = leaf): KeyStore = roots.apply {
        setCertificateEntry("direct", serverLeaf.certificate)
    }

    fun leafWithoutStatus() = pki.leaf(
        issuer, TestPki.Points(ocsp = false, crl = false), commonName = ARCHIVE_CERTIFICATE_CN,
    )

    fun leafWithWeakRsa() = pki.leaf(issuer, commonName = ARCHIVE_CERTIFICATE_CN,
        key = KeyPairGenerator.getInstance("RSA").apply { initialize(WEAK_RSA_BITS) }.generateKeyPair())

    private fun install() {
        val schema = checkNotNull(javaClass.getResourceAsStream("/ddl/schema.sql")) { "DDL-Fixture fehlt" }
            .use { String(it.readAllBytes(), Charsets.UTF_8) }
        sql("""
            CREATE ROLE archive_owner NOLOGIN;
            CREATE ROLE $WRITER LOGIN NOINHERIT PASSWORD '$writerPassword';
            CREATE ROLE $PURGER LOGIN NOINHERIT PASSWORD '$purgerPassword';
            REVOKE ALL ON DATABASE archive FROM PUBLIC;
            GRANT CONNECT ON DATABASE archive TO $WRITER, $PURGER;
            CREATE SCHEMA abl AUTHORIZATION archive_owner;
            SET ROLE archive_owner;
            SET search_path = abl;
        """.trimIndent() + "\n" + schema + "\n" + """
            GRANT USAGE ON SCHEMA abl TO $WRITER, $PURGER;
            GRANT SELECT, INSERT ON abl.blf_archive_deletion, abl.blf_archive_mark TO $WRITER;
            GRANT SELECT, DELETE ON abl.blf_archive_mark TO $PURGER;
        """.trimIndent())
    }

    fun archive() = PostgresArchive(configuration(), secrets, ArchiveTlsProfile(roots))

    fun configuration() = ArchiveDatabaseConfiguration("127.0.0.1", port(), "archive", "abl", writerRef, purgerRef)

    fun port(): Int = port("archive")

    private fun port(service: String): Int = run("port", service, "5432").trim().substringAfterLast(':').toInt()

    /** JDBC-Adresse der fremden Datenhaltung ohne TLS. */
    fun datenhaltungJdbcUrl() = "jdbc:postgresql://127.0.0.1:${port("datenhaltung")}/datenhaltung?user=postgres"

    /** Rohe JDBC-Rolle, um die Datenbank-ACL außerhalb des Adapters zu prüfen. */
    fun roleConnection(role: String, host: String = "127.0.0.1", sslMode: String = "verify-full"): Connection {
        val ref = if (role == WRITER) writerRef else purgerRef
        val credential = secrets.resolve(ref) as SecretValue.ClientCredentials
        return DriverManager.getConnection("jdbc:postgresql://$host:${port()}/archive", Properties().apply {
            setProperty("user", credential.clientId)
            setProperty("password", credential.clientSecret)
            setProperty("sslmode", sslMode)
            setProperty("sslrootcert", trustFile.toString())
        })
    }

    fun resetTables() {
        sql("""
            GRANT SELECT, INSERT ON abl.blf_archive_deletion, abl.blf_archive_mark TO $WRITER;
            TRUNCATE abl.blf_archive_deletion, abl.blf_archive_mark;
        """.trimIndent())
    }

    fun alterWriter(action: String, privilege: String, table: String) {
        val relation = "abl.$table"
        sql(if (action == "GRANT") "GRANT $privilege ON $relation TO $WRITER;"
            else "REVOKE $privilege ON $relation FROM $WRITER;")
    }

    fun sql(sql: String): String = run("exec", "-T", "archive", "psql", "-U", "postgres", "-d", "archive",
        "-v", "ON_ERROR_STOP=1", "-At", "-1", "-f", "-", input = sql)

    fun stop() { run("stop", "archive") }

    fun start() { run("up", "-d", "--wait", "--pull", "never", "archive") }

    fun useCrlOnly() {
        pki.root.ocsp = TestPki.Ocsp.ERROR
        issuer.ocsp = TestPki.Ocsp.ERROR
    }

    fun useOcsp() {
        pki.root.ocsp = TestPki.Ocsp.ANSWER
        issuer.ocsp = TestPki.Ocsp.ANSWER
    }

    fun revokeLeaf() = issuer.revoke(leaf.certificate)

    /** Die Dienste entfernt allein `tools/repo/integration-test.sh`, nachdem es ihren Zustand gelesen hat. */
    override fun close() {
        pki.close()
        directory.toFile().deleteRecursively()
    }

    private fun run(vararg args: String, input: String? = null): String {
        val log = Files.createTempFile(directory, "compose-", ".log")
        try {
            val process = ProcessBuilder(compose + args).redirectErrorStream(true).redirectOutput(log.toFile()).start()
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

    private fun pem(type: String, bytes: ByteArray): String {
        val content = Base64.getMimeEncoder(PEM_LINE, byteArrayOf('\n'.code.toByte())).encodeToString(bytes)
        return "-----BEGIN $type-----\n$content\n-----END $type-----\n"
    }

    companion object {
        const val WRITER = "archive_writer"
        const val PURGER = "archive_purger"
        private const val ARCHIVE_CERTIFICATE_CN = "archive.test.invalid"
        private const val COMPOSE_TIMEOUT_SECONDS = 90L
        private const val WEAK_RSA_BITS = 2048
        private const val PEM_LINE = 64

        private fun eigenschaft(name: String) =
            checkNotNull(System.getProperty(name)) { "Integrationslauf ohne $name — make integration-test" }
    }
}
