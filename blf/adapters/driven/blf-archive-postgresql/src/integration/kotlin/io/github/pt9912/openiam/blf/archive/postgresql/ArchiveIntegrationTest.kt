package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ArchiveFaults
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.DeletionLogContract
import io.github.pt9912.openiam.blf.testing.DeletionLogSubject
import io.github.pt9912.openiam.blf.testing.MarkArchiveContract
import io.github.pt9912.openiam.blf.testing.MarkArchiveSubject
import io.github.pt9912.openiam.blf.testing.pki.TestPki
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyStore
import java.sql.DriverManager
import java.sql.ResultSet
import java.sql.SQLException
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestMethodOrder
import org.junit.jupiter.api.assertThrows

/**
 * Integrationsfälle der Ablage gegen PostgreSQL ohne Komposition (SPEC-542 Anm. 10 Nr. 1 b), SPEC-411): die
 * Vertragsfälle des Testkits für beide Ports, deren Bericht der Lauf gegen den Fake-Lauf vergleicht, dazu Rechte der
 * Datenbankrollen, Zeitwerte in den Tabellen, Seitenwechsel, Neustart, Abweisungen beim Start und TLS gegen Schlüsselprofil,
 * fremde Kette, falschen Namen, Sperrstatus und eine fremde Datenhaltung.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(OrderAnnotation::class)
class ArchiveIntegrationTest {
    private lateinit var fixture: ArchiveTestumgebung
    private val a = TenantId("archive-test-a")
    private val b = TenantId("archive-test-b")
    private val epoch = Instant.parse("2030-01-01T00:00:00Z")
    private val category = MarkCategory.SOURCE_BLOCK

    @BeforeAll
    fun prepare() { fixture = ArchiveTestumgebung() }

    @AfterAll
    fun shutdown() { if (::fixture.isInitialized) fixture.close() }

    /** @spec SPEC-411 Nr. 9 · Testkit-Fälle beider Ablageports mit Berichtsanzahl und PASS */
    @Test
    @Order(1)
    fun `verbindliche Ablagefälle laufen über beide PostgreSQL-Ports`() {
        try {
            val deletions = DeletionLogContract.run("postgresql") {
                fixture.resetTables()
                DeletionLogSubject(fixture.archive(), faults("blf_archive_deletion"))
            }
            val marks = MarkArchiveContract.run("postgresql") {
                fixture.resetTables()
                MarkArchiveSubject(fixture.archive(), faults("blf_archive_mark"))
            }
            System.getProperty("openiam.integration.bericht")?.let { verzeichnis ->
                val bericht = deletions + marks
                Files.writeString(Path.of(verzeichnis, "contract-test.json"), bericht.toJson())
                Files.writeString(Path.of(verzeichnis, "contract-test.xml"), bericht.toJUnitXml())
            }
            assertReport(deletions, 5)
            assertReport(marks, 6)
        } finally {
            fixture.resetTables()
        }
    }

    private fun assertReport(report: ContractReport, expected: Int) {
        assertEquals(expected, report.cases.size)
        report.assertPassed()
    }

    private fun faults(table: String) = object : ArchiveFaults {
        override fun failWrites(failing: Boolean) =
            fixture.alterWriter(if (failing) "REVOKE" else "GRANT", "INSERT", table)
        override fun setReadable(readable: Boolean) =
            fixture.alterWriter(if (readable) "GRANT" else "REVOKE", "SELECT", table)
    }

    /** @spec SPEC-411 Nr. 6 und 7 · Rollenrechte und Auflösung der Zugangsdaten je Verbindung */
    @Test
    @Order(2)
    fun `nur die gebundene Rolle wird aufgelöst und direkte PostgreSQL-Zugriffe halten ihre Rechte`() {
        fixture.resetTables()
        val config = fixture.configuration()
        val resolved = mutableListOf<SecretRef>()
        val secrets = SecretProvider { reference ->
            resolved += reference
            fixture.secrets.resolve(reference)
        }
        val archive = PostgresArchive(config, secrets, ArchiveTlsProfile(fixture.roots))
        val deletion = DeletionEntry(a, null, epoch)
        val first = mark(a, "role-test", MarkOp.SET)
        val second = first.copy(tenantId = b)
        archive.append(deletion)
        archive.append(first)
        archive.append(second)
        assertEquals(listOf(config.writer, config.writer, config.writer, config.writer), resolved)

        assertDatabaseRoleRights()
        val invalidPassword = "synthetic-rotation-canary"
        try {
            fixture.writerSecret(invalidPassword)
            val failure = assertThrows<BlfException> { archive.list(a, category, null, 2) }
            assertEquals(ErrorCode.ARCHIVE_UNAVAILABLE, failure.code)
            assertTrue(invalidPassword !in failure.message.orEmpty())
            assertNull(failure.cause)
        } finally {
            fixture.writerSecret(fixture.writerPassword())
        }
        assertEquals(listOf(first), archive.list(a, category, null, 2).entries)
        archive.purge(a)
        archive.purge(a)
        assertEquals(listOf(config.writer, config.purger, config.purger), resolved.takeLast(3))
        assertEquals(emptyList<MarkEntry>(), archive.list(a, category, null, 2).entries)
        assertEquals(listOf(second), archive.list(b, category, null, 2).entries)
        assertEquals(listOf(deletion), archive.list(a, epoch, null, 1).entries)
    }

    private fun assertDatabaseRoleRights() {
        fixture.roleConnection(ArchiveTestumgebung.WRITER).use { writer ->
            writer.createStatement().use { statement ->
                assertTrue(statement.executeQuery("SELECT ssl FROM pg_stat_ssl WHERE pid = pg_backend_pid()").use {
                    it.next() && it.getBoolean(1)
                })
                for (sql in listOf(
                    "UPDATE abl.blf_archive_mark SET recorded_at = recorded_at",
                    "DELETE FROM abl.blf_archive_deletion",
                    "DELETE FROM abl.blf_archive_mark",
                    "TRUNCATE abl.blf_archive_mark",
                    "DROP TABLE abl.blf_archive_deletion",
                )) assertEquals("42501", assertThrows<SQLException> { statement.execute(sql) }.sqlState)
            }
        }
        fixture.roleConnection(ArchiveTestumgebung.PURGER).use { purger ->
            purger.createStatement().use { statement ->
                assertTrue(statement.executeQuery("SELECT mark_id FROM abl.blf_archive_mark").use { it.next() })
                for (sql in listOf(
                    "INSERT INTO abl.blf_archive_mark SELECT * FROM abl.blf_archive_mark WHERE false",
                    "UPDATE abl.blf_archive_mark SET recorded_at = recorded_at",
                    "DELETE FROM abl.blf_archive_deletion",
                    "SELECT entry_key FROM abl.blf_archive_deletion",
                )) assertEquals("42501", assertThrows<SQLException> { statement.execute(sql) }.sqlState)
            }
        }
    }

    /** @spec SPEC-411 Nr. 5 · Zeitordnung, UTF-8-Byteordnung und Seitenwechsel */
    @Test
    @Order(3)
    fun `Mikrosekundenrest und UTF8 Ordnung bleiben über den Seitenwechsel und Neustart erhalten`() {
        fixture.resetTables()
        val old = fixture.archive()
        val more = DeletionEntry(a, null, epoch.plusNanos(19))
        val prior = DeletionEntry(a, UUID(0, 1), epoch.plusNanos(6))
        val same = DeletionEntry(a, UUID(0, 2), epoch.plusNanos(19))
        listOf(more, same, prior, prior.copy(deletedAt = epoch.plusSeconds(5))).forEach(old::append)
        val page = old.list(a, epoch.plusNanos(6), null, 1)
        assertEquals(listOf(prior), page.entries)
        val following = old.list(a, epoch.plusNanos(6), checkNotNull(page.nextCursor), 1)
        assertEquals(listOf(more), following.entries)
        assertEquals(listOf(same), old.list(a, epoch.plusNanos(6), following.nextCursor, 1).entries)
        assertEquals(listOf(more, same), old.list(a, epoch.plusNanos(19), null, 3).entries)
        assertEquals(emptyList<DeletionEntry>(), old.list(a, epoch.plusNanos(20), null, 3).entries)
        assertThrows<IllegalArgumentException> { old.list(b, epoch.plusNanos(6), page.nextCursor, 1) }

        val expected = listOf(
            mark(a, "e\u0301", MarkOp.SET), mark(a, "é", MarkOp.SET), mark(a, "\uE000", MarkOp.CLEAR),
            mark(a, "\uE000", MarkOp.SET), mark(a, "\uD800\uDC00", MarkOp.SET),
        )
        expected.reversed().forEach(old::append)
        old.append(expected[0].copy(recordedAt = epoch.plusSeconds(1)))
        old.append(expected[0].copy(tenantId = b))
        assertMarkPages(old, expected)
        fixture.stop()
        assertEquals(ErrorCode.ARCHIVE_UNAVAILABLE, assertThrows<BlfException> {
            old.list(a, category, null, 1)
        }.code)
        fixture.start()
        val rebuilt = fixture.archive()
        assertEquals(listOf(prior, more, same), rebuilt.list(a, epoch, null, 10).entries)
        assertMarkPages(rebuilt, expected)
        assertEquals(listOf(expected[0].copy(tenantId = b)), rebuilt.list(b, category, null, 2).entries)
    }

    private fun assertMarkPages(archive: PostgresArchive, expected: List<MarkEntry>) {
        var cursor: String? = null
        expected.forEachIndexed { index, entry ->
            val page = archive.list(a, category, cursor, 1)
            assertEquals(listOf(entry), page.entries)
            cursor = page.nextCursor
            if (index < expected.lastIndex) checkNotNull(cursor) else assertNull(cursor)
        }
    }

    /** @spec SPEC-411 Nr. 3 und 7 · Abweisung von Datenhaltung, fehlender und unlesbarer Tabelle */
    @Test
    @Order(4)
    fun `Initialisierung verweigert Datenhaltung fehlende Tabellen und unlesbare Ablage`() {
        fixture.resetTables()
        val config = fixture.configuration()
        fun start() = PostgresArchive(config, fixture.secrets, ArchiveTlsProfile(fixture.roots))
        assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, assertThrows<BlfException> {
            PostgresArchive(config.copy(connectTimeout = Duration.ofMillis(999)), fixture.secrets,
                ArchiveTlsProfile(fixture.roots))
        }.code)
        val entry = DeletionEntry(a, null, epoch)
        start().append(entry)
        fixture.sql("CREATE SCHEMA other; CREATE TABLE other.blf_tenant (tenant_id text);")
        try {
            assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, assertThrows<BlfException> { start() }.code)
        } finally {
            fixture.sql("DROP TABLE other.blf_tenant; DROP SCHEMA other;")
        }
        assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, assertThrows<BlfException> {
            PostgresArchive(config.copy(schema = "absent"), fixture.secrets, ArchiveTlsProfile(fixture.roots))
        }.code)
        fixture.alterWriter("REVOKE", "SELECT", "blf_archive_mark")
        try {
            assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, assertThrows<BlfException> { start() }.code)
        } finally {
            fixture.alterWriter("GRANT", "SELECT", "blf_archive_mark")
        }
        assertEquals(listOf(entry), start().list(a, epoch, null, 10).entries)
    }

    /**
     * @spec SPEC-411 Nr. 7 · TLS der Ablage
     * @spec SPEC-267 Nr. 6 und 7 · Schlüsselprofil und Zertifikatspfad
     */
    @Test
    @Order(5)
    fun `direkt eingetragene Serverblätter unterliegen Schlüsselprofil und REQUIRE`() {
        fun start(anchors: KeyStore) =
            PostgresArchive(fixture.configuration(), fixture.secrets, ArchiveTlsProfile(anchors))

        start(fixture.anchorsWithLeaf())
        val weak = fixture.leafWithWeakRsa()
        fixture.withServerLeaf(weak) {
            fixture.roleConnection(ArchiveTestumgebung.WRITER).use { assertTrue(it.isValid(2)) }
            assertEquals(ErrorCode.TRANSPORT_NOT_SECURED,
                assertThrows<BlfException> { start(fixture.anchorsWithLeaf(weak)) }.code)
        }
        val noStatus = fixture.leafWithoutStatus()
        fixture.withServerLeaf(noStatus) {
            fixture.roleConnection(ArchiveTestumgebung.WRITER).use { assertTrue(it.isValid(2)) }
            assertEquals(ErrorCode.TRANSPORT_NOT_SECURED,
                assertThrows<BlfException> { start(fixture.anchorsWithLeaf(noStatus)) }.code)
        }
        start(fixture.anchorsWithLeaf())
    }

    /**
     * @spec SPEC-411 Nr. 7 · TLS der Ablage
     * @spec SPEC-267 Nr. 7 · Zertifikatskette, Servername und Sperrstatus
     */
    @Test
    @Order(6)
    fun `TLS lehnt fremde Kette falschen Namen und Sperrstatus mit unveränderten Daten ab`() {
        fixture.resetTables()
        val config = fixture.configuration()
        fixture.archive().append(DeletionEntry(a, null, epoch))
        fun codes() = fixture.sql("SELECT count(*) FROM abl.blf_archive_deletion;")
        val count = codes()
        assertTrue(fixture.certificateStatus.any { it.startsWith("ocsp ") && it.endsWith("good") })
        fixture.useCrlOnly()
        fixture.archive()
        assertTrue(fixture.certificateStatus.any { it.startsWith("ocsp ") && it.endsWith("Fehler") })
        fixture.useOcsp()
        fixture.roleConnection(ArchiveTestumgebung.WRITER, host = "localhost", sslMode = "require").use {
            assertTrue(it.isValid(2))
        }
        assertEquals(ErrorCode.TRANSPORT_NOT_SECURED, assertThrows<BlfException> {
            PostgresArchive(config.copy(server = "localhost"), fixture.secrets, ArchiveTlsProfile(fixture.roots))
        }.code)
        TestPki().use { foreign ->
            assertEquals(ErrorCode.TRANSPORT_NOT_SECURED, assertThrows<BlfException> {
                PostgresArchive(config, fixture.secrets, ArchiveTlsProfile(foreign.anchors()))
            }.code)
        }
        val primary = fixture.datenhaltungJdbcUrl()
        val primaryPort = primary.substringBeforeLast('/').substringAfterLast(':').toInt()
        assertNotEquals(fixture.port(), primaryPort)
        val primaryCluster = DriverManager.getConnection(primary).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT system_identifier FROM pg_control_system()").use {
                    check(it.next())
                    it.getString(1)
                }
            }
        }
        assertNotEquals(primaryCluster, fixture.sql("SELECT system_identifier FROM pg_control_system();").trim())
        assertEquals(ErrorCode.TRANSPORT_NOT_SECURED, assertThrows<BlfException> {
            PostgresArchive(config.copy(port = primaryPort, database = "datenhaltung"), fixture.secrets,
                ArchiveTlsProfile(fixture.roots))
        }.code)
        fixture.revokeLeaf()
        assertEquals(ErrorCode.TRANSPORT_NOT_SECURED, assertThrows<BlfException> { fixture.archive() }.code)
        assertTrue(fixture.certificateStatus.any { it.endsWith("revoked") })
        assertEquals(count, codes())
    }

    /**
     * Das PostgreSQL-Zeilenorakel prüft Mikrosekundenwert und getrennten Nanosekundenrest.
     * @spec SPEC-411 Nr. 4 Die Archivzeilen speichern Lösch- und Aufnahmezeiten.
     */
    @Test
    @Order(-1)
    fun speichertLoeschUndAufnahmezeitenMitEigenenResten() {
        fixture.resetTables()
        val recordedAt = Instant.parse("2030-01-02T03:04:05.234567222Z")
        val archive = PostgresArchive(fixture.configuration(), fixture.secrets, ArchiveTlsProfile(fixture.roots)) {
            recordedAt
        }
        archive.append(DeletionEntry(a, UUID(0, 7), Instant.parse("2030-01-02T03:04:04.123456111Z")))
        archive.append(mark(a, "aufnahmezeit", MarkOp.SET).copy(
            recordedAt = Instant.parse("2030-01-02T03:04:06.345678333Z"),
        ))

        fixture.roleConnection(ArchiveTestumgebung.WRITER).use { writer ->
            writer.createStatement().use { statement ->
                statement.executeQuery(
                    "SELECT deleted_at, deleted_at_submicro, recorded_at, recorded_at_submicro FROM abl.blf_archive_deletion",
                ).use { rows ->
                    assertTrue(rows.next())
                    assertStoredTime(rows, "deleted_at", "2030-01-02T03:04:04.123456Z", 111)
                    assertStoredTime(rows, "recorded_at", "2030-01-02T03:04:05.234567Z", 222)
                    assertFalse(rows.next())
                }
                statement.executeQuery("SELECT recorded_at, recorded_at_submicro FROM abl.blf_archive_mark").use { rows ->
                    assertTrue(rows.next())
                    assertStoredTime(rows, "recorded_at", "2030-01-02T03:04:06.345678Z", 333)
                    assertFalse(rows.next())
                }
            }
        }
    }

    private fun assertStoredTime(rows: ResultSet, column: String, micros: String, remainder: Int) {
        assertEquals(OffsetDateTime.parse(micros), rows.getObject(column, OffsetDateTime::class.java))
        assertEquals(remainder, rows.getInt("${column}_submicro"))
    }

    /** @spec SPEC-411 Nr. 9 Die echte Bestandsabfrage unterscheidet den angefragten vom anderen Mandanten. */
    @Test
    @Order(0)
    fun prueftBestandDesLoeschprotokollsJeMandantInPostgreSQL() {
        fixture.resetTables()
        val archive = fixture.archive()
        assertFalse(archive.hasArchivedDeletions(a))
        assertFalse(archive.hasArchivedDeletions(b))

        archive.append(DeletionEntry(a, null, epoch))
        assertTrue(archive.hasArchivedDeletions(a))
        assertFalse(archive.hasArchivedDeletions(b))

        archive.append(DeletionEntry(b, null, epoch.plusNanos(1)))
        assertTrue(archive.hasArchivedDeletions(b))
        assertTrue(archive.hasArchivedDeletions(a))
    }

    private fun mark(tenant: TenantId, id: String, op: MarkOp) = MarkEntry(
        tenant, category, id, op, if (op == MarkOp.CLEAR) null else "{\"a\":1}", epoch.plusNanos(726),
    )
}
