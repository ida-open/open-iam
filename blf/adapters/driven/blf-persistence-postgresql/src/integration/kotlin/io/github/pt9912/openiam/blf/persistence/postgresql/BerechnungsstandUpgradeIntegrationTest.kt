package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.BERECHNUNGSSTAND_VORHER
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.ddl
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Der Übergang zur Tabelle `blf_recalculation_stand` ([PostgresRecalculationStandUpgrade]) prüft historische Aufträge
 * und Cursor der Aktivierungsgruppen vor dem DDL des Paars `berechnungsstand`. Ausgang ist das Paar
 * `berechnungsstand-vorher`, das Referenzschema ohne diese Tabelle. Lebenszyklus und Quittung eines Regelstands legt
 * der Fall als Sätze an, Aufträge und Aktivierungsgruppen über den Auftragsspeicher.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class BerechnungsstandUpgradeIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    @Test
    fun `hoehere erledigte Berechnung stoppt das Upgrade fuer offene Jobs und historische Cursor`() {
        val fixture = Bestand(umgebung.datenbank(BERECHNUNGSSTAND_VORHER))
        val id = UUID.randomUUID()
        val first = fixture.activate("1", 1)
        val second = fixture.activate("2", 2)
        val older = fixture.enqueue(id, first)
        val newer = fixture.enqueue(id, second)
        fixture.legacyState(newer, RecalculationStatus.COMPLETED)
        val cursorBefore = fixture.activations()
        val openStatuses = listOf(
            RecalculationStatus.PENDING, RecalculationStatus.IN_PROGRESS, RecalculationStatus.QUARANTINED,
        )
        for (status in openStatuses) {
            fixture.legacyState(older, status)
            val jobsBefore = listOf(fixture.row(older), fixture.row(newer))
            val error = assertThrows(IllegalStateException::class.java) { fixture.install() }
            assertTrue(error.message.orEmpty().contains(older.jobId.toString()))
            assertTrue(error.message.orEmpty().contains(newer.jobId.toString()))
            assertEquals(jobsBefore, listOf(fixture.row(older), fixture.row(newer)))
            assertEquals(setOf(older.jobId), fixture.open(id))
            assertEquals(cursorBefore, fixture.activations())
            assertFalse(fixture.tableExists())
        }

        fixture.legacyState(older, RecalculationStatus.COMPLETED)
        val jobsBefore = listOf(fixture.row(older), fixture.row(newer))
        val error = assertThrows(IllegalStateException::class.java) { fixture.install() }
        assertTrue(error.message.orEmpty().contains("Aktivierungsgruppe"))
        assertTrue(error.message.orEmpty().contains(newer.jobId.toString()))
        assertEquals(cursorBefore, fixture.activations())
        assertEquals(jobsBefore, listOf(fixture.row(older), fixture.row(newer)))
        assertFalse(fixture.tableExists())

        fixture.moveLegacyCursor(cursorBefore.single { it.sequence == 1L }, id)
        fixture.install()
        assertTrue(fixture.tableExists())
        assertTrue(fixture.markers(id).isEmpty())
        assertEquals(jobsBefore, listOf(fixture.row(older), fixture.row(newer)))
    }

    @Test
    fun `vorinstallierte leere Zieltabelle verdeckt keinen Vorrangkonflikt im Altbestand`() {
        val url = umgebung.datenbank(BERECHNUNGSSTAND_VORHER)
        umgebung.sql(url, ddl(BERECHNUNGSSTAND))
        val fixture = Bestand(url)
        val id = UUID.randomUUID()
        val old = fixture.activate("1", 1)
        val current = fixture.activate("2", 2)
        val older = fixture.enqueue(id, old)
        val newer = fixture.enqueue(id, current)
        fixture.legacyState(newer, RecalculationStatus.COMPLETED)
        val jobsBefore = listOf(fixture.row(older), fixture.row(newer))
        val cursorBefore = fixture.activations()
        assertTrue(fixture.markers(id).isEmpty())

        val failure = assertThrows(IllegalStateException::class.java) { fixture.install() }
        assertTrue(failure.message.orEmpty().contains("Offener Auftrag " + older.jobId))
        assertTrue(failure.message.orEmpty().contains("Abschluss " + newer.jobId))
        assertEquals(jobsBefore, listOf(fixture.row(older), fixture.row(newer)))
        assertEquals(setOf(older.jobId), fixture.open(id))
        assertEquals(cursorBefore, fixture.activations())
        assertTrue(fixture.markers(id).isEmpty())

        fixture.legacyState(older, RecalculationStatus.COMPLETED)
        val finishedJobs = listOf(fixture.row(older), fixture.row(newer))
        val activationFailure = assertThrows(IllegalStateException::class.java) { fixture.install() }
        assertTrue(activationFailure.message.orEmpty().contains("Aktivierungsgruppe"))
        assertTrue(activationFailure.message.orEmpty().contains("Abschluss " + newer.jobId))
        assertEquals(finishedJobs, listOf(fixture.row(older), fixture.row(newer)))
        assertEquals(cursorBefore, fixture.activations())
        assertTrue(fixture.markers(id).isEmpty())
    }

    @Test
    fun `fehlende historische Quittung sperrt den nicht entscheidbaren Vorrang`() {
        val fixture = Bestand(umgebung.datenbank(BERECHNUNGSSTAND_VORHER))
        val id = UUID.randomUUID()
        val old = fixture.activate("1", 1)
        val current = fixture.activate("2", 2)
        val finished = fixture.enqueue(id, old)
        val pending = fixture.enqueue(id, current)
        fixture.legacyState(finished, RecalculationStatus.COMPLETED)
        fixture.removeReceipt(old)
        val before = listOf(fixture.row(finished), fixture.row(pending))
        val failure = assertThrows(IllegalStateException::class.java) { fixture.install() }
        assertTrue(failure.message.orEmpty().contains(finished.jobId.toString()))
        assertTrue(failure.message.orEmpty().contains(pending.jobId.toString()))
        assertEquals(before, listOf(fixture.row(finished), fixture.row(pending)))
        assertEquals(setOf(pending.jobId), fixture.open(id))
        assertFalse(fixture.tableExists())
    }

    @Test
    fun `vorhandener unvollstaendiger Zielstand bricht ab und bleibt unveraendert`() {
        val fixture = Bestand(umgebung.datenbank(BERECHNUNGSSTAND_VORHER))
        fixture.connection().use { connection ->
            connection.createStatement().use {
                it.execute("CREATE VIEW blf_recalculation_stand AS SELECT 1 AS fixture")
            }
        }
        val failure = assertThrows(IllegalStateException::class.java) { fixture.install() }
        assertTrue(failure.message.orEmpty().contains("bereits vorhanden"))
        assertTrue(failure.message.orEmpty().contains("Workerstart bleibt gesperrt"))
        fixture.connection().use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT fixture FROM blf_recalculation_stand").use { rows ->
                    assertTrue(rows.next())
                    assertEquals(1, rows.getInt(1))
                }
            }
        }
    }

    /** Altbestand eines Mandanten: Regelstände, Aufträge und Aktivierungsgruppen eines Pakets für einen Typ. */
    private class Bestand(private val url: String) {
        private val tenant = ContractTenants.A
        private val scope = TransactionScope.Tenant(tenant)
        private val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        private val jobs = PostgresRecalculationStore()
        private val origins = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())

        /** Aktivierter Regelstand [version] mit Quittung der Folgenummer [sequence] und offener Aktivierungsgruppe. */
        fun activate(version: String, sequence: Long): RuleVersion {
            sql(
                "INSERT INTO blf_rule_package_lifecycle (tenant_id, package_id, version, digest, status) " +
                    "VALUES ('${tenant.value}', '$PACKAGE', '$version', 'digest-$version', 'ACTIVE')",
            )
            sql(
                "INSERT INTO blf_rule_package_receipt (tenant_id, package_id, version, digest, sequence, content, " +
                    "received_at, signatures) VALUES ('${tenant.value}', '$PACKAGE', '$version', 'digest-$version', " +
                    "$sequence, '', '', '')",
            )
            val group = ActivationJob(tenant, PACKAGE, sequence, TYPE, origins, null, false, 1)
            read { jobs.insertActivation(it, tenant, group) }
            return RuleVersion(PACKAGE, version)
        }

        fun enqueue(id: UUID, version: RuleVersion): RecalculationJob {
            val cause = UUID.randomUUID()
            val job = RecalculationJob(tenant, UUID.randomUUID(), id, TYPE, version, cause, CHANGE_VERSION, origins,
                RecalculationStatus.PENDING, 0, Instant.EPOCH, 0, null)
            read {
                jobs.insert(it, tenant, job)
                jobs.addOpenCause(it, tenant, OpenInputCause(tenant, cause, id, null, null, null, cause,
                    CHANGE_VERSION, null, origins, listOf(job.jobId)))
            }
            return job
        }

        fun legacyState(job: RecalculationJob, status: RecalculationStatus) = read {
            val stored = checkNotNull(jobs.find(it, tenant, job.jobId, true))
            val lease = Instant.now().plusSeconds(120).takeIf { status == RecalculationStatus.IN_PROGRESS }
            assertTrue(jobs.update(it, tenant, stored.copy(status = status, leaseUntil = lease), stored.leaseVersion))
            if (status == RecalculationStatus.COMPLETED) jobs.completeJob(it, tenant, job.jobId)
        }

        fun removeReceipt(version: RuleVersion) {
            connection().use { database ->
                database.prepareStatement(
                    "DELETE FROM blf_rule_package_receipt WHERE tenant_id = ? AND package_id = ? AND version = ?",
                ).use {
                    it.setString(1, tenant.value)
                    it.setString(2, version.packageId)
                    it.setString(3, version.version)
                    assertEquals(1, it.executeUpdate())
                }
            }
        }

        fun activations(): List<ActivationJob> = read { jobs.openActivations(it, tenant) }

        fun moveLegacyCursor(group: ActivationJob, id: UUID) = read {
            val moved = group.copy(cursor = id, version = group.version + 1)
            assertTrue(jobs.updateActivation(it, tenant, moved, group.version))
        }

        fun row(job: RecalculationJob) = read { jobs.find(it, tenant, job.jobId, false) }

        fun open(id: UUID) = read {
            jobs.openCauses(it, tenant, listOf(id)).flatMap { row -> row.jobs.orEmpty() }.toSet()
        }

        fun markers(id: UUID) = read { jobs.completedSequences(it, tenant, id, PACKAGE) }

        fun install() = connection().use { PostgresRecalculationStandUpgrade.install(it, ddl(BERECHNUNGSSTAND)) }

        fun tableExists(): Boolean = connection().use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT to_regclass('public.blf_recalculation_stand') IS NOT NULL").use { rows ->
                    check(rows.next())
                    rows.getBoolean(1)
                }
            }
        }

        fun connection(): Connection = DriverManager.getConnection(url)

        private fun sql(statement: String) = connection().use { it.createStatement().use { s -> s.execute(statement) } }

        private fun <T> read(work: (Transaction) -> T): T = unit.execute(scope, work)
    }

    private companion object {
        const val BERECHNUNGSSTAND = "berechnungsstand"
        const val PACKAGE = "priority"
        const val TYPE = "priority_object"
        const val CHANGE_VERSION = 1L
    }
}
