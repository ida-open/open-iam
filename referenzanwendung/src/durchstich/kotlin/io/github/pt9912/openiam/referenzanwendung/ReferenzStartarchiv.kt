package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.archive.postgresql.ArchiveDatabaseConfiguration
import io.github.pt9912.openiam.blf.archive.postgresql.ArchiveTlsProfile
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import org.junit.jupiter.api.extension.BeforeAllCallback
import org.junit.jupiter.api.extension.ExtensionContext
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.KeyStore
import java.security.cert.CertificateFactory

/** Eigenes Archiv des Durchstichlaufs für Basisaufbauten mit neutralen Typsnapshots. */
internal class ReferenzStartarchiv : BeforeAllCallback {
    override fun beforeAll(context: ExtensionContext) {
        val store = context.root.getStore(ExtensionContext.Namespace.create(ReferenzStartarchiv::class.java))
        owner = store.computeIfAbsent("archive", { Resource() }, Resource::class.java)
    }

    private class Resource : AutoCloseable {
        val directory = Files.createTempDirectory(Path.of(checkNotNull(System.getenv("OPENIAM_ARCHIVE_DIR"))), "start-")
        val server = ArchivePostgresFixture(directory)
        val clientDirectory = directory.resolve("client")
        val client = try {
            Files.createDirectory(clientDirectory)
            for (file in listOf("trust.pem", "writer.json", "purger.json")) {
                Files.copy(directory.resolve(file), clientDirectory.resolve(file), StandardCopyOption.COPY_ATTRIBUTES)
            }
            Files.writeString(clientDirectory.resolve("port"), server.port().toString())
            server.archive()
        } catch (failure: Throwable) {
            close()
            throw failure
        }

        override fun close() {
            try {
                server.close()
            } finally {
                check(directory.toFile().deleteRecursively()) { "Startarchiv-Verzeichnis konnte nicht entfernt werden" }
            }
        }
    }

    companion object {
        private const val CHILD_DIRECTORY = "OPENIAM_START_ARCHIVE_CLIENT"
        private var owner: Resource? = null
        private val child by lazy { readClient(Path.of(checkNotNull(System.getenv(CHILD_DIRECTORY)))) }
        val archive: PostgresArchive get() = owner?.client ?: child
        val keys = PgLookupKeys()

        /** Beide Archivtabellen des Mandanten im gemeinsamen Startarchiv. */
        fun rows(tenant: String): String {
            require(tenant.matches(Regex("[a-z0-9-]+")))
            return checkNotNull(owner).server.sql(
                "SELECT row_to_json(t) FROM abl.blf_archive_deletion AS t WHERE tenant_id = '$tenant' " +
                    "UNION ALL SELECT row_to_json(t) FROM abl.blf_archive_mark AS t WHERE tenant_id = '$tenant'",
            )
        }

        fun bindChild(process: ProcessBuilder) {
            process.environment()[CHILD_DIRECTORY] = checkNotNull(owner).clientDirectory.toString()
        }

        private fun readClient(directory: Path): PostgresArchive {
            val writer = SecretRef("archive", "writer")
            val purger = SecretRef("archive", "purger")
            val credentials = DateiSecretProvider(mapOf(
                writer to SecretFile(directory.resolve("writer.json"), SecretKind.CLIENT_CREDENTIALS),
                purger to SecretFile(directory.resolve("purger.json"), SecretKind.CLIENT_CREDENTIALS),
            ))
            val anchors = KeyStore.getInstance("PKCS12").apply {
                load(null, null)
                Files.newInputStream(directory.resolve("trust.pem")).use {
                    setCertificateEntry("anchor", CertificateFactory.getInstance("X.509").generateCertificate(it))
                }
            }
            val configuration = ArchiveDatabaseConfiguration(
                "127.0.0.1", Files.readString(directory.resolve("port")).toInt(), "archive", "abl", writer, purger,
            )
            return PostgresArchive(configuration, credentials, ArchiveTlsProfile(anchors))
        }
    }
}
