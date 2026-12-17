package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ProcessAdvance
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessStepPort
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.testing.memory.MemoryProcessEngine
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Szenarien von `ProcessStepPort` gegen [ProcessKernel] über den Speichern des Testkits: `advance` in jedem Zustand, in
 * dem nichts fällig ist, und die Antworten für unbekannte, gelöschte und gesperrte Ausführungen; `wake` und `cancel`
 * wiederholt über den Dispatch des Kerns. „Ohne Wirkung“ heißt: Instanzsatz, vorgemerkte Ereignisse, ausgeführte
 * Befehle und übergebene Auditereignisse sind nach dem Aufruf gleich.
 */
internal class ProcessStepScenarioTest {
    private val test = ProcessWorld()
    private val engines = mutableListOf<MemoryProcessEngine>()

    @AfterEach
    fun close() = engines.forEach { it.close() }

    /**
     * Ein gescheiterter Schritt setzt den Backoff; `advance` davor liefert zweimal `WAIT` bis zum Termin.
     *
     * @spec REG-E2E-018
     * @spec SEC-95
     * @spec SPEC-454 Nr. 3 b) und d)
     */
    @Test
    fun `waehrend des Backoffs wartet advance ohne Wirkung`() {
        val tenant = test.tenant("backoff", ProcessWorld.ASSIGNING)
        val kernel = test.kernel()
        val ref = test.startWaiting(kernel, tenant)
        test.evaluationFails = true
        val failed = kernel.advance(ref)
        test.evaluationFails = false
        val row = test.instances(tenant).single()
        assertEquals(ProcessNext.WAIT, failed.next)
        assertEquals(TypedValue.Integer(1), row.fields["step_attempts"])
        assertEquals("check", test.field(row, "current_step"))
        test.offset = Duration.ofMillis(1)
        waitsWithoutEffect(kernel, ref, tenant, dueAt(row))
    }

    /**
     * Der erste `advance` nach dem Start tritt in den Timer ein; jeder weitere davor wartet bis zu seinem Ablauf.
     *
     * @spec REG-E2E-018
     * @spec SEC-95
     * @spec SPEC-454 Nr. 3 b) und d)
     */
    @Test
    fun `waehrend eines laufenden Timers wartet advance ohne Wirkung`() {
        val tenant = test.tenant("timer", TIMER)
        val kernel = test.kernel()
        val ref = test.startWaiting(kernel, tenant)
        assertEquals(ProcessNext.WAIT, kernel.advance(ref).next)
        val row = test.instances(tenant).single()
        assertEquals("warten", test.field(row, "current_step"))
        test.offset = Duration.ofSeconds(1)
        waitsWithoutEffect(kernel, ref, tenant, ProcessWorld.START.plusSeconds(TIMER_SECONDS))
    }

    /**
     * Die Lease des Hintergrundlaufs hält die Instanz; ein `advance` aus einem anderen Kern wartet bis zu ihrem Ende.
     *
     * @spec REG-E2E-018
     * @spec SPEC-454 Nr. 3 b) und c)
     */
    @Test
    fun `waehrend der Lease eines anderen Aufrufs wartet advance ohne Wirkung`() {
        val tenant = test.tenant("lease", LEASED)
        val kernel = test.kernel()
        val ref = test.startWaiting(kernel, tenant)
        kernel.claim(tenant).single()
        val row = test.instances(tenant).single()
        assertEquals(TypedValue.Integer(1), row.fields["step_attempts"])
        test.offset = Duration.ofSeconds(10)
        waitsWithoutEffect(test.kernel(), ref, tenant, ProcessWorld.START.plusSeconds(LEASE_SECONDS))
    }

    /**
     * Der erste `advance` nach dem Start tritt in den Warteschritt ein; jeder weitere vor der Frist wartet bis zu ihr.
     *
     * @spec REG-E2E-018
     * @spec SEC-95
     * @spec SPEC-454 Nr. 3 b) und d)
     */
    @Test
    fun `beim Warten auf ein fehlendes Ereignis wartet advance ohne Wirkung`() {
        val tenant = test.tenant("ereignis", ProcessWorld.WAITING)
        val kernel = test.kernel()
        val ref = test.startWaiting(kernel, tenant)
        assertEquals(ProcessNext.WAIT, kernel.advance(ref).next)
        assertEquals("anfang", test.field(test.instances(tenant).single(), "current_step"))
        test.offset = Duration.ofSeconds(59)
        waitsWithoutEffect(kernel, ref, tenant, ProcessWorld.START.plusSeconds(60))
    }

    /**
     * Unbekannte Instanz, fremde Korrelationskennung, unbekannter und gelöschter Mandant enden mit `DONE`; ein
     * gesperrter Mandant wartet den Backoff des ersten Versuchs ab (SPEC-166: 2 s, ±20 %).
     *
     * @spec SEC-95
     * @spec SPEC-454 Nr. 3 a)
     */
    @Test
    fun `unbekannt und geloescht enden mit DONE und gesperrt wartet den Backoff ohne Wirkung`() {
        val tenant = test.tenant("bestand", ProcessWorld.ASSIGNING)
        val kernel = test.kernel()
        val ref = test.startWaiting(kernel, tenant)
        val before = state(tenant)
        val unknown = listOf(
            ref.copy(instanceId = UUID.randomUUID()),
            ref.copy(correlationId = UUID.randomUUID().toString()),
            ref.copy(tenantId = TenantId("unbekannt")),
        )
        for (other in unknown) assertEquals(ProcessAdvance(ProcessNext.DONE), kernel.advance(other), "$other")
        assertEquals(before, state(tenant))

        setState(tenant, TenantState.SUSPENDED)
        repeat(2) {
            val suspended = kernel.advance(ref)
            assertEquals(ProcessNext.WAIT, suspended.next)
            assertTrue(suspended.delay in Duration.ofMillis(1600)..Duration.ofMillis(2400), "${suspended.delay}")
        }
        assertEquals(before, state(tenant))

        setState(tenant, TenantState.DELETED)
        assertEquals(ProcessAdvance(ProcessNext.DONE), kernel.advance(ref))
        assertEquals(before, state(tenant))
    }

    /**
     * Je vorgemerktem `wake` und `cancel` genau ein Aufruf mit genau der Ausführung der Instanz; ein wiederholter
     * Dispatch ruft nicht erneut, Schritt und Versuche bleiben. Den Status `ABORTED` setzt der Fall im Satzspeicher.
     *
     * @spec SEC-95
     * @spec SPEC-454 Nr. 4
     * @spec SPEC-454 Nr. 8
     */
    @Test
    fun `wiederholtes wake und cancel bleibt ohne Folge und nennt allein die Ausfuehrung`() {
        val tenant = test.tenant("weckruf", ProcessWorld.WAITING)
        val calls = mutableListOf<Pair<String, ProcessExecutionRef>>()
        lateinit var kernel: ProcessKernel
        val engine = MemoryProcessEngine(ProcessStepPort { kernel.advance(it) }, null).also { engines += it }
        val adapter = object : ProcessExecution by engine {
            override fun wake(execution: ProcessExecutionRef) {
                calls += "wake" to execution
                engine.wake(execution)
            }

            override fun cancel(execution: ProcessExecutionRef) {
                calls += "cancel" to execution
                engine.cancel(execution)
            }
        }
        kernel = test.kernel(execution = adapter)
        val ref = test.startWaiting(kernel, tenant)
        val scope = WorkScope.Tenant(tenant)
        assertEquals(WorkResult(1, false), kernel.runDue(BackgroundWork.PROCESS_WAKE, scope))
        assertEquals(WorkResult(0, false), kernel.runDue(BackgroundWork.PROCESS_WAKE, scope))
        assertEquals(listOf("wake" to ref), calls)
        val woken = test.instances(tenant).single()

        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val changed = test.satz.records.update(
                tx, tenant, ProcessKernel.TABLE, listOf(RecordValue.Uuid(ref.instanceId)),
                Record(mapOf("status" to TypedValue.Text("RUNNING"))),
                Record(mapOf("status" to TypedValue.Text("ABORTED"))),
            )
            assertTrue(changed)
            kernel.enqueueCancellation(tx, ref)
        }
        assertEquals(WorkResult(1, false), kernel.runDue(BackgroundWork.PROCESS_WAKE, scope))
        assertEquals(WorkResult(0, false), kernel.runDue(BackgroundWork.PROCESS_WAKE, scope))
        assertEquals(listOf("wake" to ref, "cancel" to ref), calls)
        assertEquals(ProcessExecutionRef(tenant, ref.instanceId, ref.correlationId), calls.last().second)
        val aborted = test.instances(tenant).single()
        for (field in listOf("current_step", "step_attempts", "lease_version")) {
            assertEquals(woken.fields[field], aborted.fields[field], field)
        }
        assertEquals("ABORTED", test.field(aborted, "status"))
    }

    /**
     * Ein gelungenes `wake` lässt keinen offenen Aufruf zurück: Nach Ablauf der Lease des Aufrufs (`STEP_TIMEOUT`) ruft
     * der Dispatch nicht erneut, und nach einer neuen Initialisierung (`restoreExecutions`) ruft er genau einmal `wake`
     * mit der Ausführung der laufenden Instanz, danach nicht mehr.
     *
     * @spec SEC-95
     * @spec SPEC-454 Nr. 4 und 10
     */
    @Test
    fun `nach gelungenem wake weckt erst eine neue Initialisierung die Instanz genau einmal`() {
        val tenant = test.tenant("wiederanlauf", LONG_WAIT)
        val calls = mutableListOf<ProcessExecutionRef>()
        lateinit var kernel: ProcessKernel
        val engine = MemoryProcessEngine(ProcessStepPort { kernel.advance(it) }, null).also { engines += it }
        val adapter = object : ProcessExecution by engine {
            override fun wake(execution: ProcessExecutionRef) {
                calls += execution
                engine.wake(execution)
            }
        }
        kernel = test.kernel(execution = adapter)
        val ref = test.startWaiting(kernel, tenant)
        val scope = WorkScope.Tenant(tenant)
        assertEquals(WorkResult(1, false), kernel.runDue(BackgroundWork.PROCESS_WAKE, scope))
        assertEquals(listOf(ref), calls)

        test.offset = ProcessKernel.STEP_TIMEOUT.plusSeconds(1)
        assertEquals(WorkResult(0, false), kernel.runDue(BackgroundWork.PROCESS_WAKE, scope))
        assertEquals(listOf(ref), calls)

        kernel.restoreExecutions()
        assertEquals(WorkResult(1, false), kernel.runDue(BackgroundWork.PROCESS_WAKE, scope))
        assertEquals(WorkResult(0, false), kernel.runDue(BackgroundWork.PROCESS_WAKE, scope))
        assertEquals(listOf(ref, ref), calls)
    }

    /** Instanzsatz, vorgemerkte Ereignisse, ausgeführte Befehle und übergebene Auditereignisse des Mandanten. */
    private fun state(tenant: TenantId) =
        listOf(test.instances(tenant), test.expected(tenant), test.assigned.toList(), test.audited.toList())

    /** Zwei Aufrufe von `advance` liefern je `WAIT` bis [due] und lassen [state] unverändert. */
    private fun waitsWithoutEffect(port: ProcessStepPort, ref: ProcessExecutionRef, tenant: TenantId, due: Instant) {
        val before = state(tenant)
        val expected = ProcessAdvance(ProcessNext.WAIT, Duration.between(test.clock.now(), due))
        assertEquals(expected, port.advance(ref))
        assertEquals(expected, port.advance(ref))
        assertEquals(before, state(tenant))
    }

    private fun dueAt(row: Record) = (row.fields.getValue("next_run_at") as RecordValue.DateTime).value

    private fun setState(tenant: TenantId, state: TenantState) {
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val current = checkNotNull(test.satz.tenants.find(tx, tenant, LockMode.NONE))
            assertTrue(test.satz.tenants.update(tx, Tenant(tenant, state, current.version + 1, current.since),
                current.version))
        }
    }

    private companion object {
        const val TIMER_SECONDS = 5L
        const val LEASE_SECONDS = 30L

        /** Wartet nach der Anlage einer Identität fünf Sekunden. */
        val TIMER = """
            {"formatVersion":"1","packageId":"zeitgeber","version":"1","schemaRefs":["identity"],"rules":[],
             "processes":[{"id":"zeitgeber",
              "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
              "steps":[{"stepId":"warten","type":"WAIT_FOR_TIMER","durationSeconds":"$TIMER_SECONDS"}]}]}
        """.trimIndent()

        /** [ProcessWorld.WAITING] mit einer Frist von einer Stunde, länger als `STEP_TIMEOUT`. */
        val LONG_WAIT = ProcessWorld.WAITING.replace(""""timeoutSeconds":"60"""", """"timeoutSeconds":"3600"""")

        /** [ProcessWorld.ASSIGNING] mit einem Schritt-Timeout von 30 Sekunden. */
        val LEASED = ProcessWorld.ASSIGNING.replace(
            """"steps":[""",
            """"timeoutPolicy":{"stepTimeoutSeconds":"$LEASE_SECONDS"},"steps":[""",
        )
    }
}
