package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.process.adapter.driving.ProcessWorker
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

/**
 * Prozesskern und Worker über den Zuständen des Frameworks (F1, F4, F5). Die Auswertung des Mandanten `a` hält an
 * [held] an, bis der Fall [release] gibt; ein hängender Fall endet nach 20 Sekunden.
 */
@Timeout(20)
internal class ProcessLifecycleTest {
    private val world = ProcessWorld()
    private val state = AtomicReference(LifecycleState.READY)
    private val held = CountDownLatch(1)
    private val release = CountDownLatch(1)

    /** Ausgelöst nach dem Commit, mit dem die Instanz des Mandanten `b` abgeschlossen ist. */
    private val acted = CountDownLatch(1)
    private val interrupted = AtomicReference<Boolean>()

    private fun tenant(name: String) = world.tenant(name, SINGLE)

    /** Hält die erste Auswertung zu [subject] an und vermerkt, ob ihr Faden dabei unterbrochen wurde. */
    private fun hold(subject: UUID) {
        world.beforeEvaluation = { evaluated ->
            if (evaluated == subject && held.count > 0) {
                held.countDown()
                interrupted.set(
                    try {
                        release.await()
                        Thread.currentThread().isInterrupted
                    } catch (ignored: InterruptedException) {
                        true
                    },
                )
            }
        }
    }

    private fun start(tenant: TenantId): UUID =
        UUID.randomUUID().also { world.start(world.kernel(), tenant, it, UUID.randomUUID().toString(), "CREATED") }

    private fun kernel() = world.kernel(state = state::get)

    private fun attempts(tenant: TenantId) =
        world.instances(tenant).map { (it.fields.getValue("step_attempts") as TypedValue.Integer).value }

    private fun statuses(tenant: TenantId) = world.instances(tenant).map { world.field(it, "status") }

    /**
     * Beginnt das Abschalten und wartet, bis allein der angehaltene Aufruf läuft; der andere Faden darf einen leeren
     * noch beenden. Die Zeitgrenze des Falls beendet das Warten.
     */
    private fun awaitHeldOnly(worker: ProcessWorker) {
        while (worker.close(Duration.ZERO) > 1) {
            check(!Thread.currentThread().isInterrupted) { "mehr als der angehaltene Aufruf läuft" }
            Thread.onSpinWait()
        }
    }

    /** Transaktionen der Doubles, die [acted] nach dem Abschluss einer Instanz von [tenant] auslösen. */
    private fun observing(tenant: TenantId) = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            val result = world.satz.unit.execute(scope, work)
            if (scope == TransactionScope.Tenant(tenant) && statuses(tenant) == listOf("COMPLETED")) acted.countDown()
            return result
        }
    }

    /**
     * F1: Der Schritt von `a` ist angehalten, `b` liegt dahinter. Die Instanz von `b` ist abgeschlossen, bevor `a`
     * weiterläuft; danach wirkt auch der Schritt von `a`.
     *
     * @spec SPEC-454 Nr. 7 mehrere Fäden je Replikat
     * @spec SPEC-1010
     */
    @Test
    fun `ein angehaltener Schritt hält die Instanz eines anderen Mandanten nicht auf`() {
        val (a, b) = listOf(tenant("a"), tenant("b"))
        hold(start(a))
        start(b)
        val worker = ProcessWorker(world.kernel(unitOfWork = observing(b)), Duration.ofMillis(10)).start()
        held.await()
        acted.await()
        assertEquals(listOf("RUNNING"), statuses(a))
        release.countDown()
        assertEquals(0, worker.close(LIMIT))
        assertEquals(listOf("COMPLETED"), statuses(a))
        assertEquals(listOf(a, b).map { it to 1 }, listOf(a, b).map { it to world.instances(it).size })
    }

    /**
     * F4: Das Abschalten beginnt, während der Schritt von `a` angehalten ist; danach wird eine Instanz von `b` fällig.
     * Der Schritt kehrt vor der Frist zurück und wirkt, `b` bleibt ohne Übernahme.
     *
     * @spec SPEC-428 Nr. 7 laufende Aufrufe enden bis zur Frist, keine neue Übernahme
     */
    @Test
    fun `bis zur Frist wirkt der übernommene Schritt und kein weiterer beginnt`() {
        val (a, b) = listOf(tenant("a"), tenant("b"))
        hold(start(a))
        val worker = ProcessWorker(kernel(), Duration.ofMillis(10)).start()
        held.await()
        state.set(LifecycleState.SHUTTING_DOWN)
        start(b)
        awaitHeldOnly(worker)
        assertEquals(1, worker.close(Duration.ZERO))
        release.countDown()
        assertEquals(0, worker.close(LIMIT))
        assertEquals(listOf("COMPLETED"), statuses(a))
        assertEquals(listOf("RUNNING"), statuses(b))
        assertEquals(listOf(0L), attempts(b))
        assertEquals(false, interrupted.get())
    }

    /**
     * F4: Der angehaltene Schritt von `a` kehrt erst nach dem Ende des Frameworks zurück, einmal mit einem Ergebnis und
     * einmal mit einem Fehler. Er schreibt nichts fest; die zweite Instanz desselben Aufrufs beginnt keinen Schritt.
     * Nach Ablauf der Lease führt ein anderes Replikat beide je einmal aus.
     *
     * @spec SPEC-428 Nr. 7 nach der Frist nichts bestätigt, Wiederaufnahme nach Ablauf der Lease
     */
    @Test
    fun `nach der Frist schreibt der späte Schritt nichts fest und seine Lease läuft ab`() {
        val a = tenant("a")
        val subjects = List(2) { start(a) }
        val first = world.instances(a).minBy { it.fields.getValue("instance_id").toString() }
        hold((first.fields.getValue("subject_id") as RecordValue.Uuid).value)
        val worker = ProcessWorker(kernel(), Duration.ofMillis(10)).start()
        held.await()
        val claimed = world.instances(a)
        assertEquals(listOf(1L, 1L), attempts(a))
        state.set(LifecycleState.SHUTTING_DOWN)
        awaitHeldOnly(worker)
        assertEquals(1, worker.close(Duration.ZERO))
        state.set(LifecycleState.CLOSED)
        val evaluatedBefore = world.evaluated.size
        release.countDown()
        assertEquals(0, worker.close(LIMIT))
        assertEquals(claimed, world.instances(a))
        assertEquals(evaluatedBefore, world.evaluated.size, "die zweite Instanz begann ihren Schritt")
        assertTrue(world.audited.isEmpty())

        world.offset = Duration.ofSeconds(300)
        val replica = world.kernel()
        assertEquals(WorkResult(1, true), replica.runDue(BackgroundWork.PROCESS_STEP, WorkScope.AllTenants))
        assertEquals(WorkResult(1, false), replica.runDue(BackgroundWork.PROCESS_STEP, WorkScope.AllTenants))
        assertEquals(listOf("COMPLETED", "COMPLETED"), statuses(a))
        assertEquals(evaluatedBefore + subjects.size, world.evaluated.size)
    }

    /**
     * Der Schritt scheitert nach dem Ende des Frameworks. Seine Buchung bleibt aus, und keine weitere Transaktion beginnt.
     *
     * @spec SPEC-428 Nr. 7 auch die Buchung eines späten Fehlers bleibt aus
     */
    @Test
    fun `nach der Frist bucht ein spät gescheiterter Schritt nichts`() {
        val a = tenant("a")
        val subject = start(a)
        var late = 0
        val counting = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (state.get() == LifecycleState.CLOSED) late++
                return world.satz.unit.execute(scope, work)
            }
        }
        val kernel = world.kernel(unitOfWork = counting, state = state::get)
        val claimed = kernel.claim(a).single()
        val before = world.instances(a)
        world.beforeEvaluation = {
            assertEquals(subject, it)
            state.set(LifecycleState.CLOSED)
            error("spät gescheitert")
        }
        assertEquals("DISCARDED", kernel.step(claimed).name)
        assertEquals(0, late)
        assertEquals(before, world.instances(a))
    }

    /**
     * F4: Beginnt das Abschalten im Aufruf für alle Mandanten, wirkt der übernommene Schritt; der Aufruf endet mit
     * `NOT_INITIALIZED`, und der Mandant dahinter bleibt ohne Übernahme.
     *
     * @spec SPEC-428 Nr. 7
     * @spec SPEC-486 Nr. 1 b) NOT_INITIALIZED endet sofort und unverändert
     */
    @Test
    fun `ein laufender Aufruf übernimmt nach Beginn des Abschaltens in keinem weiteren Mandanten`() {
        val (a, b) = listOf(tenant("a"), tenant("b"))
        listOf(a, b).forEach { start(it) }
        world.beforeEvaluation = { state.set(LifecycleState.SHUTTING_DOWN) }
        val failure = assertThrows<BlfException> { kernel().runDue(BackgroundWork.PROCESS_STEP, WorkScope.AllTenants) }
        assertEquals(ErrorCode.NOT_INITIALIZED, failure.code)
        assertEquals(listOf("COMPLETED") to listOf("RUNNING"), statuses(a) to statuses(b))
        assertEquals(listOf(0L), attempts(b))
    }

    /**
     * Kehrt der Aufruf des Adapters erst nach dem Ende zurück, bleibt er offen vorgemerkt.
     *
     * @spec SPEC-428 Nr. 7
     */
    @Test
    fun `nach der Frist bestätigt der Kern keinen Adapteraufruf`() {
        val a = tenant("a")
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) = state.set(LifecycleState.CLOSED)

            override fun cancel(execution: ProcessExecutionRef) = error("nicht erwartet")
        }
        val kernel = world.kernel(execution = adapter, state = state::get)
        world.start(kernel, a, UUID.randomUUID(), UUID.randomUUID().toString(), "CREATED")
        fun pending() = world.instances(a).single().fields["execution_pending"]
        val before = pending()
        assertEquals(TypedValue.Text("WAKE"), before)
        val failure = assertThrows<BlfException> { kernel.runDue(BackgroundWork.PROCESS_WAKE, WorkScope.Tenant(a)) }
        assertEquals(ErrorCode.NOT_INITIALIZED, failure.code)
        assertEquals(before, pending())
    }

    /**
     * F5: Außer in `READY` weisen `runDue`, vor der Prüfung von Arbeit, Geltungsraum und Mandant, und `advance` ab; die
     * fällige Instanz bleibt unverändert, und keine Transaktion beginnt. In `READY` wirkt dieselbe Instanz.
     *
     * @spec SPEC-428 Nr. 2 a) NOT_INITIALIZED als erste Prüfung
     * @spec SPEC-454 Nr. 3 e)
     * @spec SPEC-486 Nr. 3
     */
    @Test
    fun `außer in READY weisen runDue und advance ohne Übernahme ab`() {
        val a = tenant("a")
        val ref = world.startWaiting(world.kernel(), a)
        val before = world.instances(a)
        var transactions = 0
        val counting = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                transactions++
                return world.satz.unit.execute(scope, work)
            }
        }
        val kernel = world.kernel(unitOfWork = counting, state = state::get)
        val works = listOf(BackgroundWork.PROCESS_STEP, BackgroundWork.PROCESS_ABORT, BackgroundWork.PROCESS_WAKE,
            BackgroundWork.PROCESS_CLEANUP, BackgroundWork.RECALCULATION)
        val scopes = listOf(WorkScope.AllTenants, WorkScope.Tenant(a), WorkScope.Tenant(TenantId("fremd")),
            WorkScope.Installation)
        for (closed in LifecycleState.entries - LifecycleState.READY) {
            state.set(closed)
            for (work in works) for (scope in scopes) {
                assertEquals(ErrorCode.NOT_INITIALIZED,
                    assertThrows<BlfException> { kernel.runDue(work, scope) }.code, "$closed $work $scope")
            }
            assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> { kernel.advance(ref) }.code, "$closed")
        }
        assertEquals(0, transactions)
        assertEquals(before, world.instances(a))
        assertNull(interrupted.get())

        state.set(LifecycleState.READY)
        kernel.advance(ref)
        assertEquals(listOf("COMPLETED"), statuses(a))
    }

    private companion object {
        /** Zeitgrenze für das Ende eines freigegebenen Schritts; der Fall wartet nur bis zu seinem Ende. */
        val LIMIT: Duration = Duration.ofSeconds(10)
        const val SINGLE = """{"formatVersion":"1","packageId":"einzeln","version":"1","schemaRefs":["identity"],
            "rules":[{"ruleId":"gesehen","typeId":"identity",
              "effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
            "processes":[{"id":"einzeln",
              "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
              "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"gesehen"}]}]}"""
    }
}
