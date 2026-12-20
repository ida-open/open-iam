package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.archive.postgresql.ArchiveDatabaseConfiguration
import io.github.pt9912.openiam.blf.archive.postgresql.ArchiveTlsProfile
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.DateiSecretProvider
import io.github.pt9912.openiam.referenzanwendung.SecretFile
import io.github.pt9912.openiam.referenzanwendung.SecretKind
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyStore
import java.security.cert.CertificateFactory
import java.sql.Connection

/** Die fachliche Verbindung und ihre Messinstrumentierung gehören dem jeweiligen A-Prozess. */
internal object MessIdentity {
    val directory: Path = Path.of("/messung/identity")

    fun app(connections: () -> Connection, persistence: PersistenceSettings = PersistenceSettings(),
        lease: (() -> Connection) -> () -> Connection = { it }, workerCatalog: (CatalogView) -> CatalogView = { it },
    ): Basiskomposition {
        val keys = MessLookup.open(directory.resolve("lookup.tsv"))
        val archive = archive()
        return Basiskomposition(connections, persistence = persistence, lease = lease, workerCatalog = workerCatalog,
            identityLookupKeys = keys, identityDeletionArchive = archive, identityMarkArchive = archive)
    }

    fun archive(trust: Path = directory.resolve("trust.pem"), purgerFile: Path = directory.resolve("purger.json")): PostgresArchive {
        val writer = SecretRef("archive", "writer")
        val purger = SecretRef("archive", "purger")
        val credentials = DateiSecretProvider(mapOf(
            writer to SecretFile(directory.resolve("writer.json"), SecretKind.CLIENT_CREDENTIALS),
            purger to SecretFile(purgerFile, SecretKind.CLIENT_CREDENTIALS),
        ))
        val anchors = KeyStore.getInstance("PKCS12").apply {
            load(null, null)
            Files.newInputStream(trust).use {
                setCertificateEntry("archive", CertificateFactory.getInstance("X.509").generateCertificate(it))
            }
        }
        return PostgresArchive(ArchiveDatabaseConfiguration("127.0.0.1", 5432, "archive", "abl", writer, purger),
            credentials, ArchiveTlsProfile(anchors))
    }
}
