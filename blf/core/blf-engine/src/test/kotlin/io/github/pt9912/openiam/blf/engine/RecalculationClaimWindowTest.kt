package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.StoreAnswers
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

/**
 * Die Gruppe einer Übernahme bleibt bei höchstens `claimSize` übernommenen oder geschriebenen Aufträgen, gleich wie
 * sich das Fenster einer Runde zusammensetzt: frei gewordene fremde Sperren, neu festgeschriebene Aufträge,
 * geschriebene erschöpfte Aufträge und ein Adapter, der unverändert gelassene nicht wieder liefert. Ein Auftrag
 * jenseits der Grenze bleibt unberührt fällig, und der Aufruf meldet Rest.
 */
internal class RecalculationClaimWindowTest : RecalculationFixture() {
    private var modelUnavailable = false
    private val rights = RecalculationRightsSource { tx, tenant ->
        if (modelUnavailable) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        noRights.current(tx, tenant)
    }
    private val scope = WorkScope.Tenant(a)

    /**
     * `due` des gebundenen Doubles mit einem Fenster je Aufruf: [window] erhält die Nummer des Aufrufs und die
     * Lieferung in der Ordnung nach `nextRunAt` und gibt zurück, was dieser Aufruf zeigt.
     * [refuse] lässt ein `update` scheitern.
     */
    private class WindowJobs(
        private val inner: RecalculationStore,
        private val refuse: (RecalculationJob) -> Boolean = { false },
        private val window: (Int, List<RecalculationJob>) -> List<RecalculationJob>,
    ) : RecalculationStore by inner {
        private var calls = 0

        override fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int): List<RecalculationJob> =
            window(++calls, inner.due(tx, tenantId, now, Int.MAX_VALUE)).take(limit)

        override fun update(tx: Transaction, tenantId: TenantId, job: RecalculationJob, expectedLeaseVersion: Long) =
            !refuse(job) && inner.update(tx, tenantId, job, expectedLeaseVersion)
    }

    private fun job(id: UUID) = jobsOf(a).single { it.jobId == id }

    private fun newJob(commandId: String): RecalculationJob {
        val created = create(commandId = commandId)
        return jobsOf(a).single { it.objectId == created.objectId }
    }

    /** Legt den Auftrag mit [nextRunAt] ab und gibt ihn zurück. */
    private fun dueAt(job: RecalculationJob, nextRunAt: Instant) =
        job.copy(nextRunAt = nextRunAt).also { state.jobs[a to it.jobId] = it }

    /** Ein Auftrag mit abgelaufener letzter Lease bei `maxAttempts` 1; die Policy ist danach nicht verfügbar. */
    private fun deferredLease(): RecalculationJob {
        catalog.activate(a, anzeige)
        newJob("zurueckgestellt")
        val taken = requireNotNull(runner(maxAttempts = 1, claimSize = 1, rights = rights).claim(a)).single()
        now = requireNotNull(taken.leaseUntil)
        modelUnavailable = true
        return taken
    }

    private fun assertRetried(id: UUID) {
        val retried = job(id)
        assertEquals(RecalculationStatus.PENDING, retried.status)
        assertEquals(0, retried.attempts)
        assertTrue(retried.nextRunAt > now) { "${retried.nextRunAt}" }
    }

    /**
     * Grenze 1: A und B sind früher fällig als die zurückgestellte Lease D und im ersten Lesen fremd gesperrt; D bleibt
     * unverändert. Vor der zweiten Runde werden A und B frei. Die Übernahme nimmt allein A, B bleibt unberührt fällig.
     *
     * @spec SPEC-004 j) Gruppe bei frei gewordenen fremden Sperren
     * @spec SPEC-510 Höchstzahl je Transaktion
     * @spec SPEC-486 Nr. 1 Rest jenseits der Grenze
     */
    @Test
    fun `frei gewordene fremde Sperren vor der zurueckgestellten Lease fuellen die Gruppe nur bis zur Grenze`() {
        val held = deferredLease()
        val first = dueAt(newJob("a"), held.nextRunAt.minusSeconds(2))
        val second = dueAt(newJob("b"), held.nextRunAt.minusSeconds(1))
        val locked = setOf(first.jobId, second.jobId)
        val store = WindowJobs(jobs) { call, list -> if (call == 1) list.filter { it.jobId !in locked } else list }
        val worker = runner(maxAttempts = 1, claimSize = 1, rights = rights, jobStore = store)

        assertEquals(WorkResult(1, true), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertRetried(first.jobId)
        assertEquals(second, job(second.jobId))
        assertEquals(held, job(held.jobId))
    }

    /**
     * Grenze 16: P und Q sind früher fällig als die zurückgestellte Lease X und im ersten Lesen fremd gesperrt;
     * dahinter 15 fällige. Die erste Runde übernimmt die 15, X bleibt unverändert. Vor der zweiten Runde werden P und Q
     * frei; die Übernahme nimmt allein P, Q bleibt unberührt fällig.
     *
     * @spec SPEC-004 j) Gruppe bei frei gewordenen fremden Sperren
     * @spec SPEC-510 Höchstzahl je Transaktion
     */
    @Test
    fun `sechzehn und eins bleiben bei der Grenze von sechzehn`() {
        val held = deferredLease().let { dueAt(it.copy(attempts = 2, leaseVersion = 2), it.nextRunAt) }
        repeat(15) { newJob("weiter-$it") }
        val early = dueAt(newJob("p"), held.nextRunAt.minusSeconds(2))
        val late = dueAt(newJob("q"), held.nextRunAt.minusSeconds(1))
        val locked = setOf(early.jobId, late.jobId)
        val store = WindowJobs(jobs) { call, list -> if (call == 1) list.filter { it.jobId !in locked } else list }
        val worker = runner(maxAttempts = 2, claimSize = 16, rights = rights, jobStore = store)

        assertEquals(WorkResult(16, true), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertRetried(early.jobId)
        assertEquals(late, job(late.jobId))
        assertEquals(held, job(held.jobId))
    }

    /**
     * Grenze 1: Zwischen der ersten und der zweiten Runde werden E und F festgeschrieben, beide früher fällig als die
     * zurückgestellte Lease D. Die Übernahme nimmt allein E, F bleibt unberührt fällig.
     *
     * @spec SPEC-004 j) Gruppe bei neu festgeschriebenen Aufträgen
     * @spec SPEC-510 Höchstzahl je Transaktion
     */
    @Test
    fun `zwischen zwei Runden festgeschriebene Auftraege fuellen die Gruppe nur bis zur Grenze`() {
        val held = deferredLease()
        val first = dueAt(newJob("e"), held.nextRunAt.minusSeconds(2))
        val second = dueAt(newJob("f"), held.nextRunAt.minusSeconds(1))
        state.jobs.remove(a to first.jobId)
        state.jobs.remove(a to second.jobId)
        val store = WindowJobs(jobs) { call, list ->
            if (call == 1) {
                state.jobs[a to first.jobId] = first
                state.jobs[a to second.jobId] = second
            }
            list
        }
        val worker = runner(maxAttempts = 1, claimSize = 1, rights = rights, jobStore = store)

        assertEquals(WorkResult(1, true), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertRetried(first.jobId)
        assertEquals(second, job(second.jobId))
        assertEquals(held, job(held.jobId))
    }

    /**
     * Grenze 1: E (erschöpft in `PENDING`) und A sind früher fällig als die zurückgestellte Lease D und im ersten Lesen
     * fremd gesperrt. In der zweiten Runde schreibt die Übernahme E nach `QUARANTINED`; damit ist die Gruppe voll, A
     * bleibt unberührt fällig.
     *
     * @spec SPEC-004 j) geschriebene Aufträge zählen zur Gruppe
     * @spec SPEC-510 Höchstzahl je Transaktion
     */
    @Test
    fun `ein geschriebener Auftrag im Fenster fuellt die Gruppe`() {
        val held = deferredLease()
        val exhausted = dueAt(newJob("e").copy(attempts = 1), held.nextRunAt.minusSeconds(2))
        val next = dueAt(newJob("a"), held.nextRunAt.minusSeconds(1))
        val locked = setOf(exhausted.jobId, next.jobId)
        val store = WindowJobs(jobs) { call, list -> if (call == 1) list.filter { it.jobId !in locked } else list }
        val worker = runner(maxAttempts = 1, claimSize = 1, rights = rights, jobStore = store)

        assertEquals(WorkResult(0, true), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(RecalculationStatus.QUARANTINED, job(exhausted.jobId).status)
        assertEquals(next, job(next.jobId))
        assertEquals(held, job(held.jobId))
    }

    /**
     * Grenze 1, ein Adapter liefert die unverändert gelassene Lease D im zweiten `due` nicht wieder, abweichend von
     * SPEC-441 Nr. 6. Die zweite Runde liest A und B hinter D; die Übernahme nimmt allein A, B bleibt unberührt fällig.
     *
     * @spec SPEC-004 j) Gruppe auch ohne Wiederliefern
     * @spec SPEC-510 Höchstzahl je Transaktion
     */
    @Test
    fun `ohne Wiederliefern der unveraendert gelassenen bleibt die Gruppe bei der Grenze`() {
        val held = deferredLease()
        val first = newJob("a")
        val second = newJob("b")
        val store = WindowJobs(jobs) { call, list -> if (call == 2) list.filter { it.jobId != held.jobId } else list }
        val worker = runner(maxAttempts = 1, claimSize = 1, rights = rights, jobStore = store)

        assertEquals(WorkResult(1, true), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertRetried(first.jobId)
        assertEquals(second, job(second.jobId))
        assertEquals(held, job(held.jobId))
    }

    /**
     * Grenze 1: Das Schreiben des erschöpften E nach `QUARANTINED` scheitert am `update`. E bleibt unverändert und
     * zählt nicht zur Gruppe; die nächste Runde übernimmt F, und der Aufruf meldet keinen Rest.
     *
     * @spec SPEC-004 j) unverändert gelassen nach gescheitertem Schreiben
     */
    @Test
    fun `gescheitertes Schreiben einer erschoepften Lease zaehlt nicht zur Gruppe`() {
        catalog.activate(a, anzeige)
        val exhausted = dueAt(newJob("e").copy(attempts = 1), now.minusSeconds(2))
        val next = newJob("f")
        val store = WindowJobs(jobs, refuse = { it.jobId == exhausted.jobId }) { _, list -> list }
        val worker = runner(maxAttempts = 1, claimSize = 1, jobStore = store)

        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(exhausted, job(exhausted.jobId))
        assertEquals(RecalculationStatus.COMPLETED, job(next.jobId).status)
    }

    /** Fünf fremde Aufträge mit dem Inhalt von [job]; der Speicher liefert sie bei jedem Aufruf vor den eigenen. */
    private fun strangers(job: RecalculationJob) =
        (1L..5L).map { job.copy(tenantId = b, jobId = UUID(9, it), nextRunAt = job.nextRunAt.minusSeconds(10)) }

    /**
     * Q1, Q4 im Lauf: Bei jedem Aufruf stehen fünf fremde Aufträge vor den drei eigenen, die Gruppe fasst zwei. Der
     * erste Aufruf führt zwei eigene aus und meldet Rest, der zweite den letzten ohne Rest; mit fremden allein bleibt
     * nichts zu tun. Kein fremder wird geschrieben.
     *
     * @spec SPEC-300 Nr. 5 fremde Aufträge in der Arbeit im Hintergrund
     * @spec SPEC-486 Nr. 1 Rest allein aus eigenen Aufträgen
     */
    @Test
    fun `fremde Auftraege vor den eigenen halten die Gruppe nicht auf`() {
        catalog.activate(a, anzeige)
        val own = listOf("eins", "zwei", "drei").map(::newJob)
        val foreign = strangers(own.first())
        val written = mutableListOf<TenantId>()
        val store = WindowJobs(jobs, { written += it.tenantId; false }) { _, list -> foreign + list }
        val worker = runner(claimSize = 2, jobStore = store)

        val log = storeLog {
            assertEquals(WorkResult(2, true), worker.runDue(BackgroundWork.RECALCULATION, scope))
            assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.RECALCULATION, scope))
            assertEquals(WorkResult(0, false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        }

        assertEquals(setOf(RecalculationStatus.COMPLETED), own.map { job(it.jobId).status }.toSet())
        assertEquals(setOf(a), written.toSet())
        assertEquals(setOf(StoreAnswers.FOREIGN_ROW), log.toSet())
    }

    /**
     * Q1 beim Lesen nach Kennung: Liefert der Speicher zum übernommenen Auftrag eine fremde Zeile, gilt er als nicht
     * vorhanden. Das Ergebnis ist verworfen, Objekt und Auftrag bleiben, ebenso nach einem Fehler der Verarbeitung.
     *
     * @spec SPEC-300 Nr. 5 nach Kennung gelesener fremder Auftrag
     */
    @Test
    fun `ein nach Kennung gelesener fremder Auftrag ist nicht vorhanden`() {
        catalog.activate(a, anzeige)
        val created = create()
        var foreign: (Boolean) -> Boolean = { false }
        val store = object : RecalculationStore by jobs {
            override fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean) =
                jobs.find(tx, tenantId, jobId, forUpdate)?.let { if (foreign(forUpdate)) it.copy(tenantId = b) else it }
        }
        val worker = runner(jobStore = store)
        val taken = requireNotNull(worker.claim(a)).single()
        val before = stored(created)

        val failure = IllegalStateException("Objektspeicher")
        for ((reading, thrown) in listOf<Pair<(Boolean) -> Boolean, RuntimeException?>>(
            { _: Boolean -> true } to null, { forUpdate: Boolean -> forUpdate } to failure,
        )) {
            foreign = reading
            objectFindFailure = thrown
            val log = storeLog { assertEquals(JobOutcome.DISCARDED, worker.process(taken)) }
            assertEquals(setOf(StoreAnswers.FOREIGN_ROW), log.toSet())
            assertEquals(before, stored(created))
            assertEquals(taken, job(taken.jobId))
        }
        foreign = { false }
        objectFindFailure = null
        assertEquals(JobOutcome.COMPLETED, worker.process(taken))
    }
}
