package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessStepPort
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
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
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.testing.memory.MemoryProcessEngine
import java.time.Duration
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Arbeit des Prozesskerns je Mandant: Bereinigung, Weckauftrag an den Adapter und Schritte. */
internal class ProcessWorkTest {
    private val test = ProcessWorld()
    private val engines = mutableListOf<MemoryProcessEngine>()

    @AfterEach
    fun close() = engines.forEach { it.close() }

    /**
     * @spec SPEC-486 Nr. 1 b)
     * @spec SPEC-462 Nr. 6 e)
     */
    @Test
    fun `Cleanup bearbeitet den naechsten Mandanten trotz Speicherfehler`() {
        val (unavailable, healthy) = listOf(test.tenant("aufraeumen-a", ProcessWorld.WAITING),
            test.tenant("aufraeumen-b", ProcessWorld.WAITING)).sortedBy { it.value }
        test.process(test.kernel(), healthy, test.event(UUID.randomUUID(), UUID.randomUUID().toString(), "UPDATED"))
        assertEquals(1, test.expected(healthy).size)
        val seen = mutableListOf<TenantId>()
        val interrupted = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (scope is TransactionScope.Tenant && scope.tenantId in listOf(unavailable, healthy)) {
                    seen += scope.tenantId
                    if (scope.tenantId == unavailable) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                }
                return test.satz.unit.execute(scope, work)
            }
        }
        val cleaner = test.kernel(unitOfWork = interrupted)
        test.offset = Duration.ofDays(31)
        val error = assertThrows<BlfException> { cleaner.runDue(BackgroundWork.PROCESS_CLEANUP, WorkScope.AllTenants) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
        assertEquals(listOf(unavailable, healthy), seen)
        assertEquals(0, test.expected(healthy).size)
    }

    /** @spec SPEC-454 Nr. 4 */
    @Test
    fun `alte Auswahl ueberspringt eine neue Dispatch-Wartezeit nicht`() {
        val tenant = test.tenant("dispatch", ProcessWorld.WAITING)
        var calls = 0
        lateinit var kernel: ProcessKernel
        val engine = MemoryProcessEngine(ProcessStepPort { kernel.advance(it) }, null).also { engines += it }
        val adapter = object : ProcessExecution by engine {
            override fun wake(execution: ProcessExecutionRef) {
                calls++
                engine.wake(execution)
            }
        }
        kernel = test.kernel(execution = adapter)
        val ref = test.startWaiting(kernel, tenant)
        var postpone = true
        val snapshot = object : RecordStore by test.satz.records {
            override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
                val page = test.satz.records.find(tx, tenantId, table, query)
                if (postpone && page.records.isNotEmpty()) {
                    postpone = false
                    postponeWake(ref)
                }
                return page
            }
        }
        val worker = test.kernel(records = snapshot, execution = adapter)
        val work = WorkScope.Tenant(tenant)
        assertEquals(0, worker.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
        assertEquals(0, calls)
        test.offset = Duration.ofSeconds(61)
        assertEquals(1, worker.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
        assertEquals(1, calls)
    }

    /** @spec SPEC-454 Nr. 7 */
    @Test
    fun `der Aufruf fuer einen Mandanten fuehrt keine Instanz eines anderen aus`() {
        val first = test.tenant("erster", ProcessWorld.ASSIGNING)
        val second = test.tenant("zweiter", ProcessWorld.ASSIGNING)
        val kernel = test.kernel()
        val subject = UUID.randomUUID()
        test.start(kernel, first, subject, UUID.randomUUID().toString(), "CREATED")

        assertEquals(0, kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(second)).processed)
        assertEquals(listOf("RUNNING" to "check"),
            test.instances(first).map { test.field(it, "status") to test.field(it, "current_step") })
        assertEquals(emptyList<Record>(), test.instances(second))
        var rounds = 0
        while (kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(first)).processed > 0) check(++rounds < 20)
        assertEquals(listOf(first to subject), test.assigned)
    }

    /**
     * @spec SPEC-454 Nr. 3 b)
     * @spec SPEC-454 Nr. 3 c)
     * @spec SPEC-454 Nr. 3 d)
     */
    @Test
    fun `gueltige Lease wartet und ihr Ablauf gibt den begonnenen Schritt frei`() {
        val tenant = test.tenant("lease", withPolicy(2))
        val kernel = test.kernel()
        val ref = test.startWaiting(kernel, tenant)
        kernel.claim(tenant).single()
        val claimed = test.instances(tenant).single()
        assertEquals(RecordValue.DateTime(ProcessWorld.START.plusSeconds(30)), claimed.fields["lease_until"])
        assertEquals(TypedValue.Integer(1), claimed.fields["step_attempts"])

        test.offset = Duration.ofSeconds(30).minusMillis(1)
        val resumed: ProcessStepPort = test.kernel()
        val waiting = resumed.advance(ref)
        assertEquals(ProcessNext.WAIT, waiting.next)
        assertEquals(Duration.ofMillis(1), waiting.delay)
        assertEquals(claimed, test.instances(tenant).single())

        test.offset = Duration.ofSeconds(30)
        assertEquals(ProcessNext.CONTINUE, resumed.advance(ref).next)
        val advanced = test.instances(tenant).single()
        assertEquals(TypedValue.Integer(2), advanced.fields["lease_version"])
        assertNull(advanced.fields["lease_until"])
        assertEquals("assign", test.field(advanced, "current_step"))
        assertTrue(test.assigned.isEmpty())
    }

    /**
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 3 a)
     * @spec SPEC-454 Nr. 3 c)
     */
    @Test
    fun `abgelaufener letzter Versuch scheitert am gespeicherten Schritt`() {
        val tenant = test.tenant("letzter-versuch", withPolicy(1))
        val kernel = test.kernel()
        val ref = test.startWaiting(kernel, tenant)
        kernel.claim(tenant).single()
        test.offset = Duration.ofSeconds(30)

        assertEquals(ProcessNext.DONE, kernel.advance(ref).next)
        val failed = test.instances(tenant).single()
        assertEquals("FAILED", test.field(failed, "status"))
        assertEquals("check", test.field(failed, "current_step"))
        assertEquals(TypedValue.Integer(1), failed.fields["lease_version"])
        assertNull(failed.fields["lease_until"])
    }

    /**
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 3
     */
    @Test
    fun `neuer Kern setzt gespeicherten Schritt fort und Wiederholung wirkt einmal`() {
        val tenant = test.tenant("wiederanlauf", ProcessWorld.ASSIGNING)
        val kernel = test.kernel()
        val ref = test.startWaiting(kernel, tenant)
        assertEquals(ProcessNext.CONTINUE, kernel.advance(ref).next)
        val stored = test.instances(tenant).single()
        assertEquals("assign", test.field(stored, "current_step"))
        val subject = (stored.fields.getValue("subject_id") as RecordValue.Uuid).value

        val resumed: ProcessStepPort = test.kernel()
        assertEquals(ProcessNext.DONE, resumed.advance(ref).next)
        val completed = test.instances(tenant).single()
        assertEquals("COMPLETED", test.field(completed, "status"))
        assertEquals(ProcessNext.DONE, resumed.advance(ref).next)
        assertEquals(completed, test.instances(tenant).single())
        assertEquals(listOf(tenant to subject), test.assigned)
    }

    /**
     * @spec SPEC-454 Nr. 7
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `Hintergrundlauf meldet fällige Instanzen hinter der Gruppe`() {
        val tenant = test.tenant("gruppe", ProcessWorld.WAITING)
        val kernel = test.kernel(claimSize = 2)
        repeat(3) { test.startWaiting(kernel, tenant) }
        val scope = WorkScope.Tenant(tenant)
        test.offset = Duration.ofMillis(-1)
        assertEquals(WorkResult(0, false), kernel.runDue(BackgroundWork.PROCESS_STEP, scope))
        test.offset = Duration.ZERO
        assertEquals(WorkResult(2, true), kernel.runDue(BackgroundWork.PROCESS_STEP, scope))
        assertEquals(WorkResult(1, false), kernel.runDue(BackgroundWork.PROCESS_STEP, scope))
        assertEquals(WorkResult(0, false), kernel.runDue(BackgroundWork.PROCESS_STEP, scope))
        assertEquals(listOf("RUNNING"), test.instances(tenant).map { test.field(it, "status") }.distinct())
    }

    /** @spec SPEC-486 Nr. 3 */
    @Test
    fun `lokaler Prozesslauf weist Installationsgeltung ab`() {
        val rejected = assertThrows<BlfException> {
            test.kernel().runDue(BackgroundWork.PROCESS_STEP, WorkScope.Installation)
        }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, rejected.code)
    }

    private fun withPolicy(attempts: Int) = ProcessWorld.ASSIGNING.replace(
        """"steps":[""",
        """"retryPolicy":{"maxAttempts":"$attempts"},"timeoutPolicy":{"stepTimeoutSeconds":"30"},"steps":[""",
    )

    /** Trägt für die Instanz [ref] in eigener Transaktion eine Wartezeit des Weckauftrags von 60 Sekunden ein. */
    private fun postponeWake(ref: ProcessExecutionRef) {
        test.satz.unit.execute(TransactionScope.Tenant(ref.tenantId)) { tx ->
            val changed = test.satz.records.update(
                tx, ref.tenantId, ProcessKernel.TABLE, listOf(RecordValue.Uuid(ref.instanceId)), Record(emptyMap()),
                Record(mapOf("execution_retry_at" to RecordValue.DateTime(test.clock.now().plusSeconds(60)))),
            )
            check(changed)
        }
    }
}
