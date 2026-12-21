package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.process.ProcessKernel
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Der Aktivierungsteilnehmer, persistente Satzspeicher und reale Prozessworker in einer Speicherkomposition. */
internal class ProcessActivationTest {
    private val world = ProcessWorld()
    private val firstActor = Actor("test", "erste-aktivierung")
    private val laterActor = Actor("test", "zweite-aktivierung")

    /** @spec SPEC-005 Nr. 6 Kontinuierlicher Beginn und Ereigniszeit; Entfernung und erneute Einführung */
    @Test
    fun `Wirkbeginn bleibt kontinuierlich und beginnt nach Unterbrechung neu`() {
        val tenant = world.tenant("wirkung", file("1", emptyList()))
        val kernel = world.kernel()
        world.offset = Duration.ofSeconds(10)
        val first = world.clock.now()
        world.activate(tenant, file("2", listOf("a")), firstActor)
        start(kernel, tenant, first.minusNanos(1))
        assertEquals(0, world.instances(tenant).size)
        start(kernel, tenant, first)
        assertEquals(1, world.instances(tenant).size)

        world.offset = Duration.ofSeconds(20)
        world.activate(tenant, file("3", listOf("a")), laterActor)
        start(kernel, tenant, first.plusNanos(1))
        assertEquals(2, world.instances(tenant).size)
        world.activate(tenant, file("4", emptyList()), laterActor)

        world.offset = Duration.ofSeconds(30)
        world.activate(tenant, file("5", listOf("a")), laterActor)
        val newBeginning = world.clock.now()
        start(kernel, tenant, newBeginning.minusNanos(1))
        assertEquals(2, world.instances(tenant).size)
        start(kernel, tenant, newBeginning)
        assertEquals(listOf("2", "3", "5"), world.instances(tenant).map { world.field(it, "definition_version") }.sorted())
    }

    /** @spec SPEC-005 Nr. 4 a) und c) Erste Abbruchfestlegung, gruppenweiser Abbruch, Audit und Prozess-Adapter */
    @Test
    fun `Abbruchgruppen halten ersten Activator und Cancel beim Wiederanlauf fest`() {
        val tenant = world.tenant("abbruch", file("1", listOf("a", "b")))
        val cancelled = mutableListOf<UUID>()
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) = Unit
            override fun cancel(execution: ProcessExecutionRef) { cancelled += execution.instanceId }
        }
        val kernel = world.kernel(execution = adapter)
        start(kernel, tenant, world.clock.now())
        world.offset = Duration.ofSeconds(1)
        world.activate(tenant, file("2", listOf("a", "b"), listOf("a")), firstActor)
        start(kernel, tenant, world.clock.now())
        world.offset = Duration.ofSeconds(2)
        world.activate(tenant, file("3", listOf("b"), listOf("a")), laterActor)
        val scope = WorkScope.Tenant(tenant)
        setState(tenant, TenantState.SUSPENDED)
        assertEquals(0, kernel.runDue(BackgroundWork.PROCESS_ABORT, scope).processed)
        assertTrue(world.instances(tenant).all { world.field(it, "status") == "RUNNING" })
        setState(tenant, TenantState.ACTIVE)

        val worker = world.kernel(execution = adapter, claimSize = 1)
        assertEquals(WorkResult(1, true), worker.runDue(BackgroundWork.PROCESS_ABORT, scope))
        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.PROCESS_ABORT, scope))
        val byVersion = world.instances(tenant).filter { world.field(it, "definition_id") == "a" }
            .associateBy { world.field(it, "definition_version") }
        assertEquals(setOf("1", "2"), byVersion.keys)
        for (row in byVersion.values) {
            assertEquals("ABORTED", world.field(row, "status"))
            assertEquals("CANCEL", world.field(row, "execution_pending"))
        }
        val audits = world.audited.filter { it.action == "PROCESS_INSTANCE_ABORT" }
        assertEquals(2, audits.size)
        assertEquals(firstActor, audits.single { it.objectRef.id == id(byVersion.getValue("1")).toString() }.actor)
        assertEquals(laterActor, audits.single { it.objectRef.id == id(byVersion.getValue("2")).toString() }.actor)
        val restarted = world.kernel(execution = adapter)
        restarted.restoreExecutions()
        drain(restarted, scope, BackgroundWork.PROCESS_WAKE)
        assertEquals(byVersion.values.map(::id).toSet(), cancelled.toSet())
        assertEquals(2, cancelled.size)
        assertEquals(0, restarted.runDue(BackgroundWork.PROCESS_ABORT, scope).processed)
        assertEquals(2, world.audited.count { it.action == "PROCESS_INSTANCE_ABORT" })

        world.offset = Duration.ofSeconds(120)
        val local = world.kernel()
        drain(local, scope, BackgroundWork.PROCESS_STEP)
        assertTrue(world.instances(tenant).filter { world.field(it, "definition_id") == "b" }
            .all { world.field(it, "status") == "COMPLETED" })
    }

    /** @spec SPEC-386 Nr. 6 Befehlsschlüssel vor Korrelation und Prozessinstanz; SPEC-005 Nr. 4 c) Ereignisabbruch */
    @Test
    fun `Ereignisabbruch bereitet Ledger vor Korrelation und Instanz vor`() {
        val tenant = world.tenant("ereignisabbruch", file("1", listOf("a"), waitEvent = true))
        val order = mutableListOf<String>()
        val baseLedger = world.commandLedger()
        val ledger = object : CommandLedger by baseLedger {
            override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) {
                order += "ledger"
                baseLedger.removeByCaller(tx, tenantId, caller)
            }
        }
        val records = object : RecordStore by world.satz.records {
            override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode): Record? {
                if (lock == LockMode.EXCLUSIVE && table in setOf("blf_process_correlation", ProcessKernel.TABLE)) order += table
                return world.satz.records.get(tx, tenantId, table, key, lock)
            }
        }
        val kernel = world.kernel(records = records, ledger = ledger)
        val correlation = UUID.randomUUID().toString()
        val event = world.event(UUID.randomUUID(), correlation, "CREATED")
        fun deliver(entry: io.github.pt9912.openiam.blf.api.OutboxEntry) =
            world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }
        deliver(event)
        world.activate(tenant, file("2", emptyList(), listOf("a")), firstActor)
        order.clear()
        deliver(event)
        assertEquals("RUNNING", world.field(world.instances(tenant).single(), "status"))
        assertTrue("ledger" !in order)
        order.clear()
        deliver(world.event(UUID.randomUUID(), correlation, "CREATED"))
        assertEquals("ABORTED", world.field(world.instances(tenant).single(), "status"))
        assertEquals("ledger", order.first())
        assertTrue(order.indexOf("blf_process_correlation") > order.indexOf("ledger"))
        assertTrue(order.indexOf(ProcessKernel.TABLE) > order.indexOf("blf_process_correlation"))
        assertEquals(1, world.audited.count { it.action == "PROCESS_INSTANCE_ABORT" })
    }

    private fun start(kernel: ProcessKernel, tenant: TenantId, occurredAt: Instant) = world.start(
        kernel, tenant, UUID.randomUUID(), UUID.randomUUID().toString(), "CREATED", occurredAt,
    )

    private fun setState(tenantId: TenantId, state: TenantState) = world.satz.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
        val previous = checkNotNull(world.satz.tenants.find(tx, tenantId, LockMode.EXCLUSIVE))
        assertTrue(world.satz.tenants.update(tx, previous.copy(state = state, version = previous.version + 1), previous.version))
    }

    private fun id(row: Record) = (row.fields.getValue("instance_id") as RecordValue.Uuid).value

    private fun drain(kernel: ProcessKernel, scope: WorkScope, work: BackgroundWork) {
        repeat(30) { if (!kernel.runDue(work, scope).more) return }
        error("Prozessarbeit endet nicht: $work")
    }

    private fun file(
        version: String, definitions: List<String>, aborts: List<String> = emptyList(), waitEvent: Boolean = false,
    ): String {
        val step = if (waitEvent) """{"stepId":"wait","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
            "change":"CREATED","timeoutSeconds":"60"}""" else """{"stepId":"wait","type":"WAIT_FOR_TIMER","durationSeconds":"60"}"""
        val processes = definitions.joinToString { id ->
            """{"id":"$id","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},"steps":[$step]}"""
        }
        val abbrueche = aborts.joinToString { """{"definitionId":"$it"}""" }
        return """{"formatVersion":"1","packageId":"frist","version":"$version","schemaRefs":["identity"],
            "processes":[$processes],"processAborts":[$abbrueche]}"""
    }
}
