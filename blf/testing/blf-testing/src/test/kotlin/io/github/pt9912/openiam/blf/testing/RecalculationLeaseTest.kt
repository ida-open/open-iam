package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import java.time.Duration
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

/** W4, W5 und W14 mit getrennten Transaktionen für Übernahme und Ausführung. */
@Timeout(20)
internal class RecalculationLeaseTest {
    private class Case(vararg others: TenantId) {
        val tenant = TenantId("arbeit")
        val fixture = RecalculationWorkFixture(tenant, *others)
        val stand = fixture.publish(tenant)
        var whenReading: () -> Unit = {}
        var afterRollback: () -> Unit = {}
        var afterCommit: () -> Unit = {}
        var before: () -> Unit = {}
        val unit = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                before()
                val value = try {
                    fixture.world.memoryUnitOfWork.execute(scope, work)
                } catch (failure: Error) {
                    afterRollback()
                    throw failure
                }
                afterCommit()
                return value
            }
        }

        fun runner(max: Int = 3, size: Int = 4) =
            fixture.runner(size, maxAttempts = max, unit = unit, rights = { _, _ ->
                whenReading()
                RecalculationRights(null, emptyMap())
            })

        fun enqueue(id: Long, attempts: Int = 0, expired: Boolean = false): RecalculationJob {
            val job = fixture.enqueue(tenant, id, stand, inputName = "Bea")
            if (attempts == 0) return job
            return job.copy(
                attempts = attempts, leaseVersion = attempts.toLong(),
                status = if (expired) RecalculationStatus.IN_PROGRESS else RecalculationStatus.PENDING,
                leaseUntil = if (expired) fixture.now else null,
            ).also(::replace)
        }

        fun replace(job: RecalculationJob) {
            fixture.inTenant(job.tenantId) { tx ->
                val jobs = fixture.world.jobs
                val old = checkNotNull(jobs.find(tx, job.tenantId, job.jobId, forUpdate = true))
                check(jobs.update(tx, job.tenantId, job, old.leaseVersion))
            }
        }

        fun jobs() = fixture.jobs(tenant)
        fun expire() = fixture.advanceTo(fixture.now.plus(RecalculationWorkFixture.LEASE))
        fun run(runner: RecalculationRunner) = runner.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(tenant))
    }

    /** @spec SPEC-486 Nr. 5 b) und f) Auftrag und abschließende Prüfung am Worker */
    @Test
    fun `ein Fehler der abschließenden Prüfung lässt die Neuberechnung weiterlaufen`() {
        with(Case()) {
            enqueue(1)
            whenReading = { throw LinkageError() }
            val run = runner(2)
            val finished = CountDownLatch(1)
            val signals = WorkerSignals(stopped = finished)
            val port = BackgroundWorkPort { type, scope ->
                try {
                    run.runDue(type, scope).also { finished.countDown() }
                } catch (problem: LinkageError) {
                    expire()
                    throw problem
                }
            }
            RecalculationWorker(port, idleWait = Duration.ofMillis(15)).use {
                signals.bind(it.errors)
                it.start()
                finished.await()
                assertTrue(signals.values().isEmpty())
            }
            assertEquals(3, signals.lines.size)
            assertEquals(RecalculationStatus.QUARANTINED, jobs().single().status)
        }
    }

    /** @spec SPEC-486 Nr. 5 e) Einzelübernahme auch der bei Abbruch noch nicht begonnenen Aufträge */
    @Test
    fun `nach einem Fehler verliert jeder folgende Auftrag genau den Versuch der ersten Gruppe`() {
        for (error in listOf(LinkageError(), StackOverflowError())) with(Case()) {
            (1L..3L).forEach { enqueue(it) }
            var worker = runner(2)
            whenReading = { throw error }
            assertSame(error, assertThrows<Error> { run(worker) })
            assertEquals(List(3) { 1 }, jobs().map { it.attempts })
            assertEquals(List(3) { RecalculationStatus.IN_PROGRESS }, jobs().map { it.status })
            expire()
            if (error is VirtualMachineError) {
                assertEquals(WorkResult(0, false), run(worker))
                worker = runner(2)
            }
            assertSame(error, assertThrows<Error> { run(worker) })
            assertEquals(listOf(2, 1, 1), jobs().map { it.attempts })
            if (error is VirtualMachineError) worker = runner(2)
            whenReading = {}
            assertEquals(WorkResult(1, true), run(worker))
            assertEquals(WorkResult(1, false), run(worker))
            expire()
            whenReading = { throw error }
            assertSame(error, assertThrows<Error> { run(worker) })
            assertEquals(listOf(RecalculationStatus.QUARANTINED, RecalculationStatus.COMPLETED,
                RecalculationStatus.COMPLETED), jobs().map { it.status })
            assertEquals(listOf(2, 2, 2), jobs().map { it.attempts })
        }
    }

    /**
     * @spec SPEC-004 j) Gruppengrenze
     * @spec SPEC-486 Nr. 5 e) abgelaufene Lease und letzter Versuch
     */
    @Test
    fun `die Übernahme endet vor jeder einzeln zu bearbeitenden Einheit`() {
        for (expired in listOf(false, true)) with(Case()) {
            enqueue(1)
            val boundary = enqueue(2, if (expired) 1 else 2, expired)
            val last = enqueue(3)
            val worker = runner()
            assertEquals(WorkResult(1, true), run(worker))
            assertEquals(listOf(boundary, last), jobs().drop(1))
            assertEquals(WorkResult(1, true), run(worker))
            assertEquals(last, jobs().last())
            assertEquals(WorkResult(1, false), run(worker))
        }
        with(Case()) {
            enqueue(1)
            val last = enqueue(2)
            assertEquals(WorkResult(1, true), run(runner(1)))
            assertEquals(last, jobs().last())
        }
    }

    /** @spec SPEC-486 Nr. 5 e) Die Fälligkeit bestimmt die Gruppe, nicht die Kennung. */
    @Test
    fun `der früher fällige Auftrag mit größerer Kennung läuft vor der Grenze`() {
        for (expired in listOf(false, true)) with(Case()) {
            fun due(job: RecalculationJob, seconds: Long) =
                job.copy(nextRunAt = fixture.now.minusSeconds(seconds)).also(::replace)
            val last = due(enqueue(1), 1)
            val boundary = due(enqueue(2, if (expired) 1 else 2, expired), 2)
            due(enqueue(3), 3)
            val worker = runner()
            assertEquals(WorkResult(1, true), run(worker))
            assertEquals(listOf(last, boundary), jobs().sortedBy { it.jobId }.dropLast(1))
            assertEquals(WorkResult(1, true), run(worker))
            assertEquals(last, jobs().single { it.jobId == last.jobId })
            assertEquals(WorkResult(1, false), run(worker))
        }
    }

    /** @spec SPEC-486 Nr. 5 f) Die weitere Transaktion beendet allein den unveränderten Auftrag */
    @Test
    fun `der Prüffehler löst genau einen Abschluss aus und schont den nächsten Auftrag`() {
        for (error in listOf(LinkageError(), StackOverflowError())) with(Case()) {
            val exhausted = enqueue(1, 3, true)
            val last = enqueue(2)
            var calls = 0
            whenReading = { calls++; throw error }
            val worker = runner()
            val audit = fixture.world.state.audit.toList()
            assertSame(error, assertThrows<Error> { run(worker) })
            assertEquals(1, calls)
            assertEquals(audit, fixture.world.state.audit)
            val failed = exhausted.copy(status = RecalculationStatus.QUARANTINED, leaseUntil = null)
            assertEquals(listOf(failed, last), jobs())
            whenReading = {}
            assertEquals(WorkResult(1, false), run(if (error is VirtualMachineError) runner() else worker))
        }
    }

    /** @spec SPEC-486 Nr. 5 e) und f) Der Platz nach einem VM-Fehler je Eingang */
    @Test
    fun `nach einem VM-Fehler der Prüfung sperrt allein runDue den Platz und allein für runDue`() {
        for (direct in listOf(true, false)) with(Case()) {
            enqueue(1, 3, true)
            val next = enqueue(2, 1, true)
            val fatal = StackOverflowError()
            whenReading = { throw fatal }
            val worker = runner()
            assertSame(fatal, assertThrows<Error> { if (direct) worker.claim(tenant) else run(worker) })
            assertEquals(RecalculationStatus.QUARANTINED, jobs().first().status)
            whenReading = {}
            assertEquals(WorkResult(if (direct) 1 else 0, false), run(worker))
            if (!direct) {
                assertEquals(next, jobs().last())
                assertEquals(next.jobId, checkNotNull(worker.claim(tenant)).single().jobId)
            }
        }
    }

    /** @spec SPEC-486 Nr. 5 e) Ohne Übernahme abgeschlossene Aufträge zählen nicht für die Einzelübernahme. */
    @Test
    fun `verbrauchte Aufträge bilden keine Gruppe und halten keine Einzelübernahme auf`() {
        with(Case()) {
            enqueue(1)
            enqueue(2, 3, true)
            enqueue(3, 3)
            enqueue(4)
            assertEquals(WorkResult(2, false), run(runner()))
            assertEquals(listOf(RecalculationStatus.COMPLETED, RecalculationStatus.QUARANTINED,
                RecalculationStatus.QUARANTINED, RecalculationStatus.COMPLETED), jobs().map { it.status })
        }
        for (expired in listOf(true, false)) with(Case()) {
            enqueue(1, 3, expired)
            enqueue(2, 1, true)
            val last = enqueue(3)
            val worker = runner()
            assertEquals(WorkResult(1, true), run(worker))
            assertEquals(listOf(RecalculationStatus.QUARANTINED, RecalculationStatus.COMPLETED),
                jobs().dropLast(1).map { it.status })
            assertEquals(last, jobs().last())
            assertEquals(WorkResult(1, false), run(worker))
        }
    }

    /** @spec SPEC-486 Nr. 5 e) Die Suche vor der Prüfung verbraucht nichts von ihrer Platzfrist. */
    @Test
    fun `die Frist der Neuberechnung beginnt nach der Suche`() {
        val other = TenantId("weiter")
        with(Case(other)) {
            val exhausted = enqueue(1, 3, true)
            val next = fixture.enqueue(other, 2, fixture.publish(other), inputName = "Bea")
            val waiting = next.copy(
                status = RecalculationStatus.IN_PROGRESS, attempts = 1, leaseVersion = 1, leaseUntil = fixture.now,
            )
            replace(waiting)
            val start = fixture.now.plusSeconds(290)
            val jobs = object : RecalculationStore by fixture.world.jobs {
                override fun due(
                    tx: Transaction, tenantId: TenantId, now: Instant, limit: Int,
                ): List<RecalculationJob> {
                    val due = fixture.world.jobs.due(tx, tenantId, now, limit)
                    if (tenantId == tenant) fixture.advanceTo(start)
                    return due
                }
            }
            val problem = LinkageError()
            val worker = fixture.runner(4, maxAttempts = 3, unit = unit, jobs = jobs, rights = { _, _ ->
                if (fixture.now == start) throw problem
                RecalculationRights(null, emptyMap())
            })
            fun second() = worker.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(other))
            val entered = CountDownLatch(1)
            val release = CountDownLatch(1)
            afterRollback = { entered.countDown(); release.await() }
            Executors.newSingleThreadExecutor().use { pool ->
                val first = pool.submit<Error> { assertThrows<Error> { run(worker) } }
                try {
                    entered.await()
                    assertEquals(exhausted, fixture.jobs(tenant).single())
                    fixture.advanceTo(start.plusSeconds(300).minusNanos(1))
                    assertEquals(WorkResult(0, false), second())
                    assertEquals(waiting, fixture.jobs(other).single())
                    fixture.advanceTo(start.plusSeconds(300))
                    assertEquals(WorkResult(1, false), second())
                } finally {
                    release.countDown()
                }
                assertSame(problem, first.get())
                assertEquals(RecalculationStatus.QUARANTINED, fixture.jobs(tenant).single().status)
            }
        }
    }

    /** @spec SPEC-486 Nr. 5 f) Die weitere Transaktion prüft den Mandanten nach dem Rollback erneut. */
    @Test
    fun `nach Sperrung des Mandanten bleibt der Auftrag unverändert`() {
        with(Case()) {
            val expired = enqueue(1, 3, true)
            val problem = LinkageError()
            whenReading = { throw problem }
            afterRollback = { fixture.restTenant(tenant, TenantState.SUSPENDED) }
            val worker = runner()
            assertSame(problem, assertThrows<Error> { run(worker) })
            assertEquals(expired, jobs().single())
        }
    }

    /** @spec SPEC-486 Nr. 5 f) Vergleich von Status und Lease sowie erneute Prüfung nach gescheitertem Abschluss */
    @Test
    fun `Zurückstellung, andere Frist oder gescheiterte Folge lassen den Auftrag bearbeitbar`() {
        for (kind in listOf("Zurückstellung", "Frist", "Folge")) with(Case()) {
            val expired = enqueue(1, 3, true)
            val changed = when (kind) {
                "Zurückstellung" ->
                    expired.copy(status = RecalculationStatus.PENDING, attempts = 2, leaseUntil = null)
                "Frist" -> expired.copy(leaseUntil = fixture.now.minusSeconds(1))
                else -> expired
            }
            val problem = LinkageError()
            whenReading = { throw problem }
            afterRollback = {
                if (kind != "Folge") replace(changed)
                else before = { throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) }
            }
            val worker = runner()
            assertSame(problem, assertThrows<Error> { run(worker) })
            assertEquals(changed, jobs().single(), kind)
            before = {}
            afterRollback = {}
            whenReading = {}
            run(worker)
            val ended = if (kind == "Zurückstellung") RecalculationStatus.COMPLETED else RecalculationStatus.QUARANTINED
            assertEquals(ended, jobs().single().status, kind)
        }
    }

    /** @spec SPEC-486 Nr. 5 e) Belegter Platz sperrt nur die übrigen abgelaufenen Leases und endet mit der Frist */
    @Test
    fun `neben dem belegten Platz läuft gewöhnliche Arbeit und die zweite Lease wartet ohne Rest`() {
        for (used in listOf(0, 2)) with(Case()) {
            enqueue(1, 1, true)
            val waiting = enqueue(2, 1, true)
            enqueue(3, used)
            val behind = enqueue(4, 1, true)
            val worker = runner(size = 1)
            val entered = CountDownLatch(1)
            val release = CountDownLatch(1)
            afterCommit = { afterCommit = {}; entered.countDown(); release.await() }
            Executors.newSingleThreadExecutor().use { pool ->
                val first = pool.submit<WorkResult> { run(worker) }
                try {
                    entered.await()
                    assertEquals(WorkResult(1, false), run(worker))
                    assertEquals(waiting, jobs()[1])
                    assertEquals(RecalculationStatus.COMPLETED, jobs()[2].status)
                    assertEquals(behind, jobs().last())
                    expire()
                    assertEquals(WorkResult(1, true), run(worker))
                } finally {
                    release.countDown()
                }
                first.get()
            }
        }
    }
}
