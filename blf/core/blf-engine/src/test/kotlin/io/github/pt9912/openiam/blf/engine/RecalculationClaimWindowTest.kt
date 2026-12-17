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
        val held = deferredLease()
        repeat(15) { newJob("weiter-$it") }
        val early = dueAt(newJob("p"), held.nextRunAt.minusSeconds(2))
        val late = dueAt(newJob("q"), held.nextRunAt.minusSeconds(1))
        val locked = setOf(early.jobId, late.jobId)
        val store = WindowJobs(jobs) { call, list -> if (call == 1) list.filter { it.jobId !in locked } else list }
        val worker = runner(maxAttempts = 1, claimSize = 16, rights = rights, jobStore = store)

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
}
