package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.IssuerRejectionSummary
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.security.rejection.RejectionLimits
import io.github.pt9912.openiam.blf.testing.memory.EngineDefect
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class IssuerRejectionTest {
    private val w = IssuerRejectionWorld()
    private val start = w.now
    private val end = start.plusSeconds(3600)
    private val work = BackgroundWork.ISSUER_REJECTION_SUMMARY
    private val empty = WorkResult(0, false)
    private val one = WorkResult(1, false)

    /** @spec SPEC-300 Nr. 2 e) IRP-SC-01 bis IRP-SC-03 */
    @Test
    fun `Erfassung am Satzspeicher erfüllt die Vertragsfälle`() {
        val report = IssuerRejectionContract.run("blf-security") { IssuerRejectionWorld().subject() }
        report.assertPassed()
        assertEquals(listOf("IRP-SC-01", "IRP-SC-02", "IRP-SC-03"), report.cases.map { it.fixtureId })
    }

    /** @spec SPEC-486 Nr. 4 BGW-SC-01 bis BGW-SC-09 mit Teilvermerk zur Mandantenarbeit */
    @Test
    fun `Sammelarbeit erfüllt die Vertragsfälle der Installation`() {
        assertInstallationCoverage(BackgroundWorkScenarios.run("blf-security-summaries") {
            val fixture = IssuerRejectionWorld()
            BackgroundWorkSubject(fixture.port, fixture)
        })
    }

    /**
     * @spec SPEC-300 Nr. 2 e)
     * @spec SPEC-486 Nr. 3
     */
    @Test
    fun `Initialisierung und Installationskennung gehen der Erfassung voraus`() {
        w.setReady(false)
        failure(ErrorCode.NOT_INITIALIZED) { w.record() }
        failure(ErrorCode.NOT_INITIALIZED) { w.run() }
        w.setReady(true)
        failure(ErrorCode.INSTALLATION_CONFIGURATION_INVALID) { w.record(target = w.core(id = null)) }
        for (scope in listOf(WorkScope.Tenant(ContractTenants.A), WorkScope.AllTenants)) {
            failure(ErrorCode.SCHEMA_VALIDATION_FAILED) { w.port.runDue(work, scope) }
        }
        failure(ErrorCode.SCHEMA_VALIDATION_FAILED) { w.port.runDue(BackgroundWork.CLEANUP, WorkScope.Installation) }
        assertNull(w.row())
        assertTrue(w.events().isEmpty())
        assertTrue(w.counts().isEmpty())
    }

    /**
     * @spec SPEC-352 Nr. 7 c) bis f)
     * @spec SEC-112 (a), (e) Erfassung im Kern
     */
    @Test
    fun `die Grenze beginnt ein neues Fenster und fasst allein die letzte Sekunde zusammen`() {
        repeat(3) { w.record() }
        w.setNow(end.minusSeconds(1))
        w.record()
        assertEquals(3, w.events().size)
        w.setNow(end)
        val correlation = UUID.randomUUID().toString()
        w.port.record("I", "Q", null, correlation)
        val results = w.events()
        assertEquals(5, results.size)
        summary(results[3], 1, end.minusSeconds(1), end.minusSeconds(1))
        assertNotEquals(results[3].correlationId, correlation)
        assertEquals(correlation, results.last().correlationId)
        assertEquals("ISSUER_TENANT_REJECTED", results.last().action)
        checkRow(end, 1)
        repeat(2) { w.record() }
        w.setNow(end.plusSeconds(3600))
        assertEquals(empty, w.run())
        w.record()
        assertEquals(8, w.events().size)
        assertEquals(listOf("I"), w.processedIssuerSummaries())
    }

    /**
     * @spec SPEC-352 Nr. 7 a) bis j)
     * @spec SPEC-535
     * @spec SEC-112 (b) bis (d) Erfassung im Kern
     */
    @Test
    fun `Arbeit und nächste Abweisung erzeugen jeweils genau eine eigene Zusammenfassung`() {
        val ids = mutableSetOf<String>()
        for (collect in listOf(true, false)) {
            val first = w.now
            val previous = w.events().size
            for (index in 0L..4L) {
                w.setNow(first.plusSeconds(index))
                val actor = if (index % 2 == 0L) "P" else "Q"
                w.port.record("I", actor, ContractTenants.B, UUID.randomUUID().toString())
                assertEquals(previous + minOf(3, index.toInt() + 1), w.events().size)
            }
            checkRow(first, 5, first.plusSeconds(3), first.plusSeconds(4))
            w.setNow(first.plusSeconds(3599))
            assertEquals(empty, w.run())
            assertEquals(previous + 3, w.events().size)
            w.setNow(first.plusSeconds(3600))
            if (collect) {
                assertEquals(one, w.run())
                checkRow(first, 5)
            } else {
                w.record()
                checkRow(w.now, 1)
            }
            assertEquals(empty, w.run())
            val summary = w.events()[previous + 3]
            summary(summary, 2, first.plusSeconds(3), first.plusSeconds(4))
            assertTrue(ids.add(summary.correlationId))
            if (collect) {
                assertEquals(previous + 4, w.events().size)
                assertEquals(List(5) { signal("I") }, w.counts())
            } else {
                assertEquals(previous + 5, w.events().size)
                assertNotEquals(summary.correlationId, w.events().last().correlationId)
                assertEquals(List(11) { signal("I") }, w.counts())
            }
        }
        assertTrue(w.chain(TransactionScope.Tenant(ContractTenants.B)).isEmpty())
    }

    /**
     * @spec SPEC-352 Nr. 7 c), d), g)
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `die Arbeit holt fällige Aussteller in Gruppen nach Fälligkeit nach`() {
        for ((i, issuer) in listOf("Z", "B", "A").withIndex()) {
            w.setNow(start.plusNanos(i.toLong()))
            repeat(4) { w.record(issuer) }
        }
        w.setNow(end.plusSeconds(86400))
        assertEquals(WorkResult(2, true), w.run())
        assertEquals(listOf("Z", "B"), w.processedIssuerSummaries())
        assertEquals(one, w.run())
        assertEquals(empty, w.run())
        assertEquals(listOf("Z", "B", "A"), w.processedIssuerSummaries())
        assertEquals(listOf("Z", "B", "A").flatMap { issuer -> List(4) { signal(issuer) } }, w.counts())
    }

    /**
     * @spec SPEC-352 Nr. 7 h), i)
     * @spec SEC-114 (a), (b) Erfassung im Kern
     */
    @Test
    fun `Ausfall bei Einzelereignis Zähler Commit oder Fensterwechsel lässt keinen Teilstand`() {
        w.setInstallationAuditWritable(false)
        failure { w.record() }
        w.setInstallationAuditWritable(true)
        w.db.database.faults.failNextCommit(TransactionFailed.Kind.UNAVAILABLE)
        failure { w.record() }
        assertNull(w.row())
        assertTrue(w.events().isEmpty())
        assertTrue(w.counts().isEmpty())
        repeat(3) { w.record() }
        w.db.database.writeFaults.failNextWrite()
        failure { w.record() }
        checkRow(start, 3)
        assertEquals(List(3) { signal("I") }, w.counts())
        w.record()
        val before = w.events()
        w.setNow(end)
        w.rejectEvent = { it.action == "ISSUER_TENANT_REJECTED" }
        failure { w.record() }
        checkRow(start, 4, start, start)
        assertEquals(before, w.events())
        assertEquals(List(4) { signal("I") }, w.counts())
    }

    /**
     * @spec SPEC-352 Nr. 7 g)
     * @spec SEC-114 (c)
     */
    @Test
    fun `bei Fehler bleibt die erste Zeile erledigt und die zweite wird genau einmal nachgeholt`() {
        w.makeIssuerSummariesDue(2)
        val before = w.row("issuer-1")
        w.rejectEvent = { it.objectRef.id == "issuer-1" }
        failure { w.run() }
        assertEquals(listOf("issuer-0"), w.processedIssuerSummaries())
        assertEquals(before, w.row("issuer-1"))
        w.setInstallationAuditWritable(true)
        assertEquals(one, w.run())
        assertEquals(empty, w.run())
        assertEquals(listOf("issuer-0", "issuer-1"), w.processedIssuerSummaries())
    }

    /**
     * @spec SPEC-445
     * @spec SPEC-352 Nr. 7 h), i)
     */
    @Test
    fun `nur Konflikte werden wiederholt und nur ein bestätigter Commit zählt`() {
        w.db.database.faults.failNextCommit(TransactionFailed.Kind.CONFLICT)
        w.record()
        checkRow(start, 1)
        var attempts = 0
        val conflicts = object : UnitOfWork by w.db.unit {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                attempts++
                w.db.database.faults.failNextCommit(TransactionFailed.Kind.CONFLICT)
                return w.db.unit.execute(scope, work)
            }
        }
        failure { w.record(target = w.core(unit = conflicts)) }
        assertEquals(5, attempts)
        checkRow(start, 1)
        assertEquals(1, w.events().size)
        w.db.database.faults.failNextCommit(TransactionFailed.Kind.OUTCOME_UNKNOWN)
        failure { w.record() }
        checkRow(start, 2)
        assertEquals(2, w.events().size)
        assertEquals(listOf(signal("I")), w.counts())
    }

    /** @spec SPEC-352 Nr. 7 i) */
    @Test
    fun `ein fehlender oder gestörter Empfänger ändert den Erfolg nicht`() {
        w.record(target = w.core(signals = null))
        val bad = MemoryObservability(EngineDefect.THROWS_WHEN_UNREACHABLE)
        bad.setReachable(false)
        w.record(target = w.core(signals = bad))
        checkRow(start, 2)
        assertEquals(2, w.events().size)
    }

    /**
     * Die Uhr geht beim Erwerb der Sperre vor. Der Zähler beginnt danach, auch bei der ersten Abweisung.
     * @spec SPEC-352 Nr. 7 e)
     * @spec SPEC-534
     */
    @Test
    fun `erst die Sperre auch beim leeren Schlüssel dann die Uhr`() {
        val locks = mutableListOf<LockMode>()
        val store = object : RecordStore by w.db.records {
            override fun get(
                tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
            ) = w.db.records.get(tx, tenantId, table, key, lock).also {
                locks += lock
                w.setNow(w.now.plusNanos(1))
            }
        }
        val port = w.core(RejectionLimits(1, Duration.ofNanos(2)), store = store)
        repeat(3) { w.record(target = port) }
        assertEquals(List(3) { LockMode.EXCLUSIVE }, locks)
        checkRow(start.plusNanos(3), 1)
        summary(w.events()[1], 1, start.plusNanos(2), start.plusNanos(2))
    }

    /**
     * @spec SPEC-352 Nr. 7 g)
     * @spec SPEC-446 Nr. 3 d)
     */
    @Test
    fun `nach der Auswahl prüft die Arbeit Überhang und Fälligkeit unter der Sperre erneut`() {
        for (nextWindow in listOf(1, 4)) {
            val world = IssuerRejectionWorld()
            repeat(4) { world.record() }
            world.setNow(end)
            var selected = false
            val afterSelection = object : UnitOfWork by world.db.unit {
                override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                    val result = world.db.unit.execute(scope, work)
                    if (!selected) {
                        selected = true
                        repeat(nextWindow) { world.record() }
                    }
                    return result
                }
            }
            val locks = mutableListOf<LockMode>()
            val store = object : RecordStore by world.db.records {
                override fun get(
                    tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
                ) = world.db.records.get(tx, tenantId, table, key, lock).also { locks += lock }
            }
            val collector = world.core(unit = afterSelection, store = store)
            assertEquals(empty, collector.runDue(work, WorkScope.Installation))
            assertEquals(listOf(LockMode.EXCLUSIVE), locks)
            assertEquals(listOf("I"), world.processedIssuerSummaries())
            world.setNow(end.plusSeconds(3600))
            assertEquals(if (nextWindow == 4) one else empty, world.run())
        }
    }

    /**
     * @spec SPEC-442 Nr. 3
     * @spec SPEC-128
     */
    @Test
    fun `das Fehlerprotokoll nennt den Code ohne Angaben zum Aufruf`() {
        w.setInstallationAuditWritable(false)
        failure { w.record() }
        w.metrics.export()
        val log = w.metrics.received().filterIsInstance<ReceivedSignal.Log>().single()
        assertEquals(mapOf("scope" to "installation", "code" to "PERSISTENCE_UNAVAILABLE"), log.fields)
    }

    /**
     * @spec SPEC-420
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `eine Gruppe muss mindestens eine fällige Zeile aufnehmen können`() {
        for (invalid in listOf(0, -1)) {
            val failure = assertThrows<InitializationFailed> { w.core(groupSize = invalid) }
            assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, failure.code)
            assertEquals("EVENT_CAUSES_CLEANUP_BATCH_SIZE", failure.parameter)
        }
        w.makeIssuerSummariesDue(2)
        val collector = w.core(groupSize = 1)
        assertEquals(WorkResult(1, true), collector.runDue(work, WorkScope.Installation))
        assertEquals(one, collector.runDue(work, WorkScope.Installation))
    }

    private fun summary(draft: AuditEventDraft, count: Long, from: Instant, to: Instant) {
        assertEquals(UUID.fromString(draft.correlationId).toString(), draft.correlationId)
        assertEquals(AuditEventDraft(
            null, draft.auditId, Actor("system", "issuer-rejection-summary"), "ISSUER_REJECTION_SUMMARY",
            ObjectRef("ISSUER", null, "I", null), w.now, draft.correlationId, "REJECTED",
            installationId = w.db.installation, rejectionSummary = IssuerRejectionSummary(count, from, to),
        ), draft)
    }

    private fun checkRow(at: Instant, total: Long, from: Instant? = null, to: Instant? = null) {
        val fields = checkNotNull(w.row())
        fun time(name: String) = (fields[name] as? TypedValue.Text)?.let { Instant.parse(it.value) }
        assertEquals(at, time("window_start"))
        assertEquals(TypedValue.Integer(total), fields["total"])
        assertEquals(TypedValue.Integer(if (from == null) 0 else total - 3), fields["over_count"])
        assertEquals(from, time("over_from"))
        assertEquals(to, time("over_to"))
        assertEquals(from?.let { at.plusSeconds(3600) }, time("summary_due_at"))
    }

    private fun signal(issuer: String) = ReceivedSignal.Counter(
        "blf.issuer.rejections", 1, mapOf("issuer" to issuer, "path" to "ISSUER"),
    )

    private fun failure(code: ErrorCode = ErrorCode.PERSISTENCE_UNAVAILABLE, block: () -> Unit) =
        assertEquals(code, assertThrows<BlfException> { block() }.code)
}
