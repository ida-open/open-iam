package io.github.pt9912.openiam.referenzanwendung.messhilfe

import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.testing.pki.TestPki
import io.github.pt9912.openiam.referenzanwendung.messung.MessLookup
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions
import java.security.SecureRandom
import java.util.Base64
import java.time.Duration
import java.time.Instant

/** Versorgt genau einen Messaufruf. Der lokale PKI-Statusdienst lebt bis zum Ende seiner Archivclients. */
object MessArchivDienst {
    private val privateFiles = PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------"))
    private val base = Path.of("/einrichtung")
    private val client = base.resolve("client")
    private val server = base.resolve("server")
    private val setup = base.resolve("setup")

    @JvmStatic
    fun main(args: Array<String>) {
        MessLookupVertrag.check(setup)
        val pki = TestPki()
        Runtime.getRuntime().addShutdownHook(Thread(pki::close))
        val issuer = pki.intermediate("Messung Archiv Zwischenstelle")
        val leaf = pki.leaf(issuer, commonName = "localhost")
        val chain = (listOf(leaf.certificate) + leaf.chain).joinToString("") { pem("CERTIFICATE", it.encoded) }
        file(server.resolve("server.key"), pem("PRIVATE KEY", leaf.key.encoded))
        file(server.resolve("server.pem"), chain)
        file(client.resolve("trust.pem"), pem("CERTIFICATE", pki.root.certificate.encoded))
        file(server.resolve("admin.password"), password())
        file(server.resolve("pg_hba.conf"), """
            local all postgres trust
            hostssl archive archive_writer,archive_purger 127.0.0.1/32 scram-sha-256
        """.trimIndent() + "\n")
        for (role in listOf("writer", "purger")) {
            val secret = password()
            file(client.resolve("$role.json"), CanonicalJson.write(mapOf("clientId" to "archive_$role", "clientSecret" to secret)))
            file(setup.resolve("$role.input"), "$secret\n$secret\n")
        }
        file(setup.resolve("falscher-purger.json"), CanonicalJson.write(mapOf("clientId" to "archive_purger", "clientSecret" to password())))
        TestPki().use { other -> file(setup.resolve("fremder-anker.pem"), pem("CERTIFICATE", other.root.certificate.encoded)) }
        MessLookup.provision(client.resolve("lookup.tsv"))
        Files.write(setup.resolve("ddl/schema.yaml"), PostgresArchive.schema())
        Files.createFile(setup.resolve("bereit"), privateFiles)
        awaitSignal("ocsp-beginn")
        val first = pki.answered.size
        Files.createFile(setup.resolve("ocsp-bereit"), privateFiles)
        awaitSignal("ocsp-ende")
        val delta = synchronized(pki.answered) { pki.answered.drop(first) }
        val expected = listOf("ocsp ${issuer.index} ${leaf.certificate.serialNumber}: good",
            "ocsp ${pki.root.index} ${issuer.certificate.serialNumber}: good")
        check(expected.all { it in delta }) { "OCSP-Antwort für Archivblatt oder Aussteller fehlt" }
        Files.createFile(setup.resolve("ocsp-ok"), privateFiles)
        java.util.concurrent.CountDownLatch(1).await()
    }

    private fun awaitSignal(name: String) {
        val until = Instant.now().plus(Duration.ofMinutes(10))
        while (!Files.exists(setup.resolve(name))) {
            check(Instant.now().isBefore(until)) { "Messaufbau wartet auf Statusprüfung" }
            Thread.sleep(100)
        }
    }

    private fun file(path: Path, text: String) {
        Files.createFile(path, privateFiles)
        Files.writeString(path, text)
    }

    private fun password() = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(32).also(SecureRandom()::nextBytes))

    private fun pem(name: String, data: ByteArray) = "-----BEGIN $name-----\n" +
        Base64.getMimeEncoder(64, byteArrayOf(10)).encodeToString(data) + "\n-----END $name-----\n"
}
