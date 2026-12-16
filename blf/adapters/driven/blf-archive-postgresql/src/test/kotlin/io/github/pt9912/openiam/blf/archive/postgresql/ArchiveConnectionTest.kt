package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import java.security.cert.CertificateException
import java.sql.SQLException
import java.time.Duration
import java.time.Instant
import javax.net.ssl.SSLException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ArchiveConnectionTest {
    private val tenant = TenantId("rot")
    private val timestamp = Instant.parse("2026-03-11T09:10:11Z")
    private val deletion = DeletionEntry(tenant, null, timestamp)
    private val mark = MarkEntry(tenant, MarkCategory.SOURCE_BLOCK, "quelle", MarkOp.SET, null, timestamp)

    /** @spec SPEC-411 Nr. 1 Löschprotokoll und Vermerk sind erst nach Commit erfolgreich. */
    @Test
    fun bestaetigtBeideEintraegeErstBeimCommit() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        archive.append(deletion)
        archive.append(mark)
        assertEquals(listOf(deletion), probe.committedDeletions.map { it.entry })
        assertEquals(listOf(mark), probe.committedMarks.map { it.entry })

        for (phase in listOf(ArchiveProbe.Phase.WRITE, ArchiveProbe.Phase.COMMIT)) {
            probe.failure = phase to SQLException("synthetischer Fehler", "08006")
            assertThrows(BlfException::class.java) { archive.append(deletion) }
            assertThrows(BlfException::class.java) { archive.append(mark) }
            assertEquals(1, probe.committedDeletions.size)
            assertEquals(1, probe.committedMarks.size)
        }
    }

    @Test
    fun uebergibtDerSitzungDenRollbackNachSchreibUndCommitfehler() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        probe.failure = ArchiveProbe.Phase.WRITE to SQLException("synthetischer Schreibfehler", "08006")
        assertThrows(BlfException::class.java) { archive.append(deletion) }
        probe.failure = ArchiveProbe.Phase.COMMIT to SQLException("synthetischer Commitfehler", "08006")
        assertThrows(BlfException::class.java) { archive.append(deletion) }
        assertEquals(2, probe.rolledBackTransactions)
    }

    /** @spec SPEC-411 Nr. 3 und 7 Startprüfung der Datenbank und beider Tabellen mit der Schreibrolle. */
    @Test
    fun prueftDatenbankUndBeideTabellenBeimStart() {
        val valid = ArchiveProbe()
        valid.archive()
        assertEquals(1, valid.deletionTableReads)
        assertEquals(1, valid.markTableReads)
        assertEquals("writer", valid.logins.single().credential.clientId)

        val foreign = ArchiveProbe().apply { archiveDatabase = false }
        assertFailsWithCode(ErrorCode.ARCHIVE_CONFIGURATION_INVALID) { foreign.archive() }
        assertEquals(0, foreign.deletionTableReads)
        assertEquals(0, foreign.markTableReads)

        val missingDeletion = ArchiveProbe().apply {
            failure = ArchiveProbe.Phase.DELETION_TABLE to SQLException("Tabelle fehlt", "42P01")
        }
        assertFailsWithCode(ErrorCode.ARCHIVE_CONFIGURATION_INVALID) { missingDeletion.archive() }
        val unavailableMark = ArchiveProbe().apply {
            failure = ArchiveProbe.Phase.MARK_TABLE to SQLException("Tabelle nicht lesbar", "42501")
        }
        assertFailsWithCode(ErrorCode.ARCHIVE_CONFIGURATION_INVALID) { unavailableMark.archive() }
    }

    /** @spec SPEC-411 Nr. 7 TLS-Ablehnung und Verbindungsfehler der Initialisierung. */
    @Test
    fun trenntTransportfehlerUnerreichbarkeitUndKonfiguration() {
        val unreachable = ArchiveProbe().apply {
            failure = ArchiveProbe.Phase.OPEN to SQLException("Ablage nicht erreichbar", "08006")
        }
        assertFailsWithCode(ErrorCode.ARCHIVE_UNAVAILABLE) { unreachable.archive() }

        val tlsFailures = listOf(
            SQLException("TLS beim Login abgelehnt", "08004"),
            SQLException("TLS beim Login abgelehnt", "28P01", SSLException("TLS")),
            SQLException("TLS beim Login abgelehnt", "28P01", CertificateException("Zertifikat")),
        )
        tlsFailures.forEach { failure ->
            val rejected = ArchiveProbe().apply { this.failure = ArchiveProbe.Phase.OPEN to failure }
            assertFailsWithCode(ErrorCode.TRANSPORT_NOT_SECURED) { rejected.archive() }
        }
        listOf("28P01", "3D000", "3F000", "42501").forEach { state ->
            val rejected = ArchiveProbe().apply {
                failure = ArchiveProbe.Phase.OPEN to SQLException("Ablage nicht lesbar", state)
            }
            assertFailsWithCode(ErrorCode.ARCHIVE_CONFIGURATION_INVALID) { rejected.archive() }
        }
    }

    /** @spec SPEC-411 Nr. 7 Eine fehlende Archivdatenbank im Betrieb wird als Ausfall des Ports gemeldet. */
    @Test
    fun meldetFehlendeArchivdatenbankImBetriebAlsAusfall() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        probe.failure = ArchiveProbe.Phase.OPEN to SQLException("Archivdatenbank fehlt", "3D000")

        assertFailsWithCode(ErrorCode.ARCHIVE_UNAVAILABLE) {
            archive.list(tenant, timestamp, null, 1)
        }
    }

    /** @spec SPEC-411 Nr. 6 und 7 Rollenwahl, neu aufgelöste Zugangsdaten und wertfreie Fehler. */
    @Test
    fun loestJedeVerbindungNurFuerIhreRolleAuf() {
        val probe = ArchiveProbe()
        val resolved = mutableListOf<SecretRef>()
        var writerPassword = "eins"
        val secrets = SecretProvider { reference ->
            resolved += reference
            SecretValue.ClientCredentials(reference.name, if (reference == archiveWriter) writerPassword else "loeschen")
        }
        val archive = probe.archive(secrets = secrets)
        archive.append(deletion)
        writerPassword = "zwei"
        archive.list(tenant, timestamp, null, 1)
        archive.purge(tenant)
        assertEquals(listOf(archiveWriter, archiveWriter, archiveWriter, archivePurger), resolved)
        assertEquals(listOf("eins", "eins", "zwei", "loeschen"), probe.logins.map { it.credential.clientSecret })

        val canary = "kuenstlicher-zugangsbeleg"
        writerPassword = canary
        probe.failure = ArchiveProbe.Phase.OPEN to SQLException("Unzulässige Angabe $canary", "28P01")
        val failure = assertFailsWithCode(ErrorCode.ARCHIVE_UNAVAILABLE) {
            archive.list(tenant, timestamp, null, 1)
        }
        assertFalse(canary in failure.message.orEmpty())
        assertNull(failure.cause)
    }

    /** @spec SPEC-411 Nr. 7 Ohne auflösbare gültige Zugangsdaten baut der Adapter keine Verbindung auf. */
    @Test
    fun weistFehlendeUnpassendeUndLeereZugangsdatenAb() {
        val cases = listOf(
            SecretProvider { error("kein Secret") },
            SecretProvider { SecretValue.Password("kein Client-Secret") },
            SecretProvider { SecretValue.ClientCredentials(" ", "gegeben") },
            SecretProvider { SecretValue.ClientCredentials("writer", "") },
        )
        cases.forEach { provider ->
            val probe = ArchiveProbe()
            assertFailsWithCode(ErrorCode.ARCHIVE_CONFIGURATION_INVALID) { probe.archive(secrets = provider) }
            assertTrue(probe.logins.isEmpty())
        }
    }

    /** @spec SPEC-411 Nr. 7 Fehlende Konfiguration und unzulässige Rollen scheitern vor einer Verbindung. */
    @Test
    fun weistFehlendeKonfigurationUndGleicheRollenAb() {
        val variants = listOf(
            archiveConfig.copy(server = ""),
            archiveConfig.copy(port = 0),
            archiveConfig.copy(port = 65536),
            archiveConfig.copy(database = ""),
            archiveConfig.copy(schema = ""),
            archiveConfig.copy(purger = archiveWriter),
            archiveConfig.copy(writer = SecretRef("", "writer")),
            archiveConfig.copy(writer = SecretRef("archive", " ")),
            archiveConfig.copy(purger = SecretRef("", "purger")),
            archiveConfig.copy(purger = SecretRef("archive", " ")),
        )
        variants.forEach { assertRejectsConfiguration(it) }
    }

    /**
     * @spec SPEC-416 Zeitbudget für den Verbindungsaufbau.
     * @spec SPEC-417 Zeitbudget je Anweisung.
     */
    @Test
    fun bindetBeideZeitbudgetsMitInklusiverUntergrenze() {
        val defaults = ArchiveProbe()
        defaults.archive()
        assertEquals(Duration.ofSeconds(5), defaults.logins.single().connectTimeout)
        assertEquals(Duration.ofSeconds(30), defaults.logins.single().statementTimeout)

        val minimum = Duration.ofSeconds(1)
        val larger = Duration.ofSeconds(2)
        val minimumConnect = ArchiveProbe()
        minimumConnect.archive(archiveConfig.copy(connectTimeout = minimum, statementTimeout = larger))
        assertEquals(minimum, minimumConnect.logins.single().connectTimeout)
        assertEquals(larger, minimumConnect.logins.single().statementTimeout)
        val minimumStatement = ArchiveProbe()
        minimumStatement.archive(archiveConfig.copy(connectTimeout = larger, statementTimeout = minimum))
        assertEquals(larger, minimumStatement.logins.single().connectTimeout)
        assertEquals(minimum, minimumStatement.logins.single().statementTimeout)

        assertRejectsConfiguration(archiveConfig.copy(connectTimeout = minimum.minusNanos(1)))
        assertRejectsConfiguration(archiveConfig.copy(statementTimeout = minimum.minusNanos(1)))
    }

    /** @spec SPEC-267 Nr. 1 a) Verbindungsauftrag verlangt Zertifikatsprüfung und Servernamensprüfung. */
    @Test
    fun bindetZertifikatsUndNamenspruefungImVerbindungsauftrag() {
        val probe = ArchiveProbe()
        probe.archive()
        assertEquals("verify-full", probe.logins.single().sslMode)
    }

    @Test
    fun behaeltGueltigeJDBCAdressierungUndWeistNichtDarstellbareWerteAb() {
        val probe = ArchiveProbe()
        probe.archive(archiveConfig.copy(server = "::1", port = 65535, database = "Archiv Ost"))
        assertEquals("jdbc:postgresql://[::1]:65535/Archiv%20Ost", probe.logins.single().url)
        val direct = ArchiveProbe()
        direct.archive()
        assertEquals("jdbc:postgresql://archive.local:5432/archive", direct.logins.single().url)
        assertRejectsConfiguration(archiveConfig.copy(server = "http://archive.local"))
        assertRejectsConfiguration(archiveConfig.copy(database = "Archiv\u0000Ost"))
        assertRejectsConfiguration(archiveConfig.copy(schema = "ä".repeat(32)))
        assertRejectsConfiguration(archiveConfig.copy(connectTimeout = Duration.ofMillis(Int.MAX_VALUE.toLong() + 1)))
        assertRejectsConfiguration(archiveConfig.copy(statementTimeout = Duration.ofMillis(Int.MAX_VALUE.toLong() + 1)))
    }

    /**
     * @spec SPEC-411 Nr. 7 Der Treiber erhält neue Zugangsdaten und verwendet Zertifikats- und Namensprüfung.
     * @spec SPEC-416 Zeitbudget des Verbindungsaufbaus.
     * @spec SPEC-417 Zeitbudget einer Anweisung.
     */
    @Test
    fun uebergibtZeitbudgetsUndTLSBindungAnDenTreiber() {
        val probe = ArchiveProbe()
        val configuration = archiveConfig.copy(
            connectTimeout = Duration.ofMillis(1150),
            statementTimeout = Duration.ofMillis(2250),
        )
        probe.archive(configuration)
        val properties = probe.logins.single().jdbcProperties("synthetischer-token")
        assertEquals("writer", properties.getProperty("user"))
        assertEquals("gegeben", properties.getProperty("password"))
        assertEquals("verify-full", properties.getProperty("sslmode"))
        assertEquals(ArchiveJdbcSocketFactory::class.java.name, properties.getProperty("sslfactory"))
        assertEquals("synthetischer-token", properties.getProperty("sslfactoryarg"))
        assertEquals("1.15", properties.getProperty("loginTimeout"))
        assertEquals("2", properties.getProperty("connectTimeout"))
        assertEquals("1150", properties.getProperty("sslResponseTimeout"))
        assertEquals("4", properties.getProperty("socketTimeout"))
        assertEquals("-c statement_timeout=2250", properties.getProperty("options"))
    }

    /** @spec SPEC-411 Nr. 7 Der öffentliche Archivkonstruktor prüft die Konfiguration vor der TLS-Bindung. */
    @Test
    fun prueftKonfigurationSchonAmOeffentlichenKonstruktor() {
        val emptyTrust = java.security.KeyStore.getInstance("JKS").apply { load(null, null) }
        val secrets = SecretProvider { throw AssertionError("Noch kein Verbindungsaufbau") }
        assertFailsWithCode(ErrorCode.ARCHIVE_CONFIGURATION_INVALID) {
            PostgresArchive(archiveConfig.copy(server = ""), secrets, ArchiveTlsProfile(emptyTrust), archiveClock)
        }
        assertFailsWithCode(ErrorCode.TRANSPORT_NOT_SECURED) {
            PostgresArchive(archiveConfig, secrets, ArchiveTlsProfile(emptyTrust), archiveClock)
        }
    }

    /** @spec SPEC-411 Nr. 7 Der öffentliche Archivstart meldet ein nicht auflösbares Schreibrollen-Secret wertfrei. */
    @Test
    fun meldetFehlendesSchreibrollenSecretAmOeffentlichenKonstruktor() {
        val resolved = mutableListOf<SecretRef>()
        val canary = "kuenstlicher-schreibrollenbeleg"
        val secrets = SecretProvider { reference ->
            resolved += reference
            error(canary)
        }

        val failure = assertFailsWithCode(ErrorCode.ARCHIVE_CONFIGURATION_INVALID) {
            PostgresArchive(archiveConfig, secrets, clock = archiveClock)
        }
        assertEquals(listOf(archiveWriter), resolved)
        assertFalse(canary in failure.message.orEmpty())
        assertNull(failure.cause)
    }

    private fun assertRejectsConfiguration(configuration: ArchiveDatabaseConfiguration) {
        val probe = ArchiveProbe()
        val secrets = SecretProvider { throw AssertionError("Konfigurationsprüfung muss vor Secret-Auflösung liegen") }
        assertFailsWithCode(ErrorCode.ARCHIVE_CONFIGURATION_INVALID) { probe.archive(configuration, secrets) }
        assertTrue(probe.logins.isEmpty())
    }

    private fun assertFailsWithCode(code: ErrorCode, attempt: () -> Any?): BlfException {
        val failure = assertThrows(BlfException::class.java) { attempt() }
        assertEquals(code, failure.code)
        return failure
    }
}
