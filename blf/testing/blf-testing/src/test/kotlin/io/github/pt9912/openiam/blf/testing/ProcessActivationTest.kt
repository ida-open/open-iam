package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.process.StepOutcome
import org.junit.jupiter.api.assertThrows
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
            world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.process(tx, tenant, entry) }
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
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

    /** @spec SPEC-005 Nr. 4 Der Abbruch mit bekannter Sequenz benötigt keinen lesbaren Inhalt. */
    @Test
    fun `bekannte Sequenz ermoeglicht Abbruch ohne Inhaltsladen`() {
        val tenant = world.tenant("abbruch-ohne-inhalt", file("1", listOf("a"), evaluate = true))
        val kernel = world.kernel()
        start(kernel, tenant, world.clock.now())
        start(kernel, tenant, world.clock.now())
        val claimed = kernel.claim(tenant)
        assertEquals(2, claimed.size)
        world.activate(tenant, file("2", emptyList(), listOf("a")), firstActor)
        world.unavailableContent += "1"
        world.contentReads.clear()
        val next = world.kernel()
        assertEquals(StepOutcome.ABORTED, next.step(claimed.first()))
        assertEquals(WorkResult(1, false), next.runDue(BackgroundWork.PROCESS_ABORT, WorkScope.Tenant(tenant)))
        assertTrue(world.contentReads.isEmpty())
        assertTrue(world.instances(tenant).all { world.field(it, "status") == "ABORTED" })
        assertEquals(2, world.audited.size)
        assertTrue(world.audited.all { it.action == "PROCESS_INSTANCE_ABORT" && it.actor == firstActor })
    }

    /**
     * Eine ungültige gespeicherte Menge hindert weder den Abbruch noch zählt die Instanz als fehlgeschlagen, wenn der
     * Abbruch vor ihrer Fälligkeit feststeht.
     *
     * @spec SPEC-457 Nr. 6 e)
     */
    @Test
    fun `Abbruch gilt für eine Instanz mit ungültiger Urhebermenge`() {
        val tenant = world.tenant("abbruch-urheber", file("1", listOf("a"), evaluate = true))
        val kernel = world.kernel()
        start(kernel, tenant, world.clock.now())
        val broken = RecordValue.Json("""[{"causes":{},"decisionId":"${UUID(0, 4)}","matched":true,"stepId":"x"}]""")
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertTrue(world.satz.records.update(
                tx, tenant, ProcessKernel.TABLE, listOf(RecordValue.Uuid(id(world.instances(tenant).single()))),
                Record(emptyMap()), Record(mapOf("results" to broken)),
            ))
        }
        world.activate(tenant, file("2", emptyList(), listOf("a")), firstActor)

        assertEquals(WorkResult(1, false), kernel.runDue(BackgroundWork.PROCESS_ABORT, WorkScope.Tenant(tenant)))

        assertEquals("ABORTED", world.field(world.instances(tenant).single(), "status"))
        assertEquals(broken, world.instances(tenant).single().fields["results"])
    }

    /**
     * Der Abbruch lässt `original_state`, `own_writes`, `start_revision` und `block_waits` der Instanz stehen, und sein
     * Audit-Ereignis nennt keines davon.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Abbruch lässt die Belegfelder der Instanz stehen und nennt sie nicht im Audit`() {
        val tenant = world.tenant("abbruch-beleg", file("1", listOf("a")))
        val kernel = world.kernel()
        start(kernel, tenant, world.clock.now())
        val beleg = mapOf(
            "original_state" to RecordValue.Json("[]"), "own_writes" to RecordValue.Json("[]"),
            "start_revision" to TypedValue.Integer(990077), "block_waits" to TypedValue.Integer(880066),
        )
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertTrue(world.satz.records.update(
                tx, tenant, ProcessKernel.TABLE, listOf(RecordValue.Uuid(id(world.instances(tenant).single()))),
                Record(emptyMap()), Record(beleg),
            ))
        }
        world.activate(tenant, file("2", emptyList(), listOf("a")), firstActor)

        assertEquals(WorkResult(1, false), kernel.runDue(BackgroundWork.PROCESS_ABORT, WorkScope.Tenant(tenant)))

        val row = world.instances(tenant).single()
        assertEquals("ABORTED", world.field(row, "status"))
        assertEquals(beleg, row.fields.filterKeys { it in beleg })
        val audit = world.audited.single { it.action == "PROCESS_INSTANCE_ABORT" }.toString()
        assertEquals(emptyList<String>(), listOf(
            "originalState", "ownWrites", "startRevision", "blockWaits", "990077", "880066",
        ).plus(beleg.keys).filter { it in audit })
    }

    /**
     * Vor einer neuen Übernahme wird die Instanz ohne Versuch wiederholt, der laufende Versuch zählt.
     *
     * @spec SPEC-005 Nr. 4 a) Fehlende Zuordnung vor neuer Übernahme und nach bereits übernommener Lease
     * @spec SPEC-124 Übernahme nicht möglich
     */
    @Test
    fun `ungeklaerte Zuordnung wiederholt die neue Uebernahme ohne Versuch und verbucht den laufenden`() {
        val tenant = world.tenant("sequenz-offen", file("1", listOf("a"), evaluate = true))
        val kernel = world.kernel()
        start(kernel, tenant, world.clock.now())
        val leased = kernel.claim(tenant).single()
        start(kernel, tenant, world.clock.now())
        world.activate(tenant, file("2", emptyList(), listOf("a")), firstActor)
        world.unavailableSequences += "1"
        val worker = world.kernel()
        val before = world.instances(tenant)
        assertTrue(worker.claim(tenant).isEmpty())
        val waiting = before.map { if (id(it) == leased.instanceId) it else world.deferred(tenant, it) }
        assertEquals(waiting, world.instances(tenant))
        assertEquals(StepOutcome.RETRY, worker.step(leased))
        val row = world.instances(tenant).single { id(it) == leased.instanceId }
        assertEquals("RUNNING", world.field(row, "status"))
        assertEquals(TypedValue.Integer(1), row.fields["step_attempts"])
        assertEquals(null, row.fields["lease_until"])
        assertEquals(RecordValue.Json("[]"), row.fields["results"])
        assertTrue(world.audited.isEmpty())
        assertEquals(WorkResult(0, false), worker.runDue(BackgroundWork.PROCESS_ABORT, WorkScope.Tenant(tenant)))
        world.unavailableSequences.clear()
        assertEquals(WorkResult(2, false), worker.runDue(BackgroundWork.PROCESS_ABORT, WorkScope.Tenant(tenant)))
        assertTrue(world.instances(tenant).all { world.field(it, "status") == "ABORTED" })
        assertEquals(2, world.audited.count { it.action == "PROCESS_INSTANCE_ABORT" })
    }

    /** @spec SPEC-005 Nr. 4 und SPEC-041 i) Echte Ladeabweisung vor und nach Übernahme bei ungeklärter Sequenz. */
    @Test
    fun `Ladeabweisung bleibt vor Uebernahme und im Versuch erfasst`() {
        val tenant = world.tenant("sequenz-ladefehler", file("1", listOf("a"), evaluate = true))
        val kernel = world.kernel()
        start(kernel, tenant, world.clock.now())
        val leased = kernel.claim(tenant).single()
        start(kernel, tenant, world.clock.now())
        world.activate(tenant, file("2", emptyList(), listOf("a")), firstActor)
        world.unavailableSequences += "1"
        world.unavailableContent += "1"
        val worker = world.kernel()
        val before = world.instances(tenant)
        assertTrue(worker.claim(tenant).isEmpty())
        val waiting = before.map { if (id(it) == leased.instanceId) it else world.deferred(tenant, it) }
        assertEquals(waiting, world.instances(tenant))
        assertEquals(StepOutcome.RETRY, worker.step(leased))
        val row = world.instances(tenant).single { id(it) == leased.instanceId }
        assertEquals("RUNNING", world.field(row, "status"))
        assertEquals(TypedValue.Integer(1), row.fields["step_attempts"])
        assertEquals(null, row.fields["lease_until"])
        assertEquals(RecordValue.Json("[]"), row.fields["results"])
        assertEquals(2, world.audited.size)
        val loaded = RuleApprovalChange(RuleApprovalTransition.LOADED, leased.definitionVersion, leased.packageDigest)
        assertTrue(world.audited.all { it.action == "RULE_PACKAGE_CHANGE" && it.outcome == "REJECTED" &&
            it.reasonCode == ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name && it.ruleApproval == loaded &&
            it.objectRef.id == leased.packageId })

    }

    /** @spec SPEC-005 Nr. 4, SPEC-486 Nr. 1 Gruppenworker belässt ungeklärte Fälle und bearbeitet eindeutige. */
    @Test
    fun `Gruppe verarbeitet bekannte Nachbarinstanz und behaelt ungeklärte offen`() {
        val tenant = world.tenant("sequenz-gruppe", file("1", listOf("a")))
        val kernel = world.kernel()
        start(kernel, tenant, world.clock.now())
        world.activate(tenant, file("2", listOf("a"), listOf("a")), firstActor)
        start(kernel, tenant, world.clock.now())
        world.activate(tenant, file("3", emptyList(), listOf("a")), laterActor)
        world.unavailableSequences += "1"
        val scope = WorkScope.Tenant(tenant)
        val worker = world.kernel(claimSize = 1)
        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.PROCESS_ABORT, scope))
        assertEquals(WorkResult(0, false), worker.runDue(BackgroundWork.PROCESS_ABORT, scope))
        val byVersion = world.instances(tenant).associateBy { world.field(it, "definition_version") }
        assertEquals("RUNNING", world.field(byVersion.getValue("1"), "status"))
        assertEquals("ABORTED", world.field(byVersion.getValue("2"), "status"))
        assertEquals(laterActor, world.audited.single().actor)
        world.unavailableSequences.clear()
        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.PROCESS_ABORT, scope))
        assertEquals(firstActor, world.audited.last().actor)
    }

    /** @spec SPEC-005 Nr. 4 Ungeklärte Sequenz lässt beim fälligen Timer und passenden Ereignis keine Fortsetzung zu. */
    @Test
    fun `ungeklaerte Timer und Ereignisse setzen die Instanz nicht fort`() {
        for (event in listOf(false, true)) {
            val tenant = world.tenant("sequenz-warten-$event", file("1", listOf("a"), waitEvent = event))
            val kernel = world.kernel()
            val correlation = UUID.randomUUID().toString()
            world.start(kernel, tenant, UUID.randomUUID(), correlation, "CREATED")
            world.activate(tenant, file("2", emptyList(), listOf("a")), firstActor)
            world.unavailableSequences += "1"
            val before = world.instances(tenant)
            if (event) {
                val failure = assertThrows<BlfException> {
                    world.process(world.kernel(), tenant, world.event(UUID.randomUUID(), correlation, "CREATED"))
                }
                assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
                assertEquals(before, world.instances(tenant))
            } else {
                world.offset = world.offset.plusSeconds(61)
                assertTrue(world.kernel().claim(tenant).isEmpty())
                assertEquals(before.map { world.deferred(tenant, it) }, world.instances(tenant))
            }
            world.unavailableSequences.clear()
            assertEquals(WorkResult(1, false), world.kernel().runDue(BackgroundWork.PROCESS_ABORT, WorkScope.Tenant(tenant)))
            assertEquals("ABORTED", world.field(world.instances(tenant).single(), "status"))
        }
        assertEquals(2, world.audited.count { it.action == "PROCESS_INSTANCE_ABORT" })
    }

    /** @spec SPEC-005 Nr. 4, SPEC-454 Nr. 11 Erschöpfte Lease wird trotz ungeklärter Sequenz abgeschlossen. */
    @Test
    fun `erschoepfte Versuche erhalten regulaeren Abschluss und geschuldetes Ladeaudit`() {
        for (rejected in listOf(false, true)) {
            val tenant = world.tenant("sequenz-erschoepft-$rejected", file("1", listOf("a"), evaluate = true, maxAttempts = 1))
            val kernel = world.kernel()
            start(kernel, tenant, world.clock.now())
            val leased = kernel.claim(tenant).single()
            world.activate(tenant, file("2", emptyList(), listOf("a")), firstActor)
            world.unavailableSequences += "1"
            world.offset = world.offset.plus(ProcessKernel.STEP_TIMEOUT).plusSeconds(1)
            world.evaluationRejection = RejectedStand(leased.packageId, leased.definitionVersion, leased.packageDigest).takeIf { rejected }
            world.audited.clear()
            assertTrue(world.kernel().claim(tenant).isEmpty())
            val row = world.instances(tenant).single()
            assertEquals("FAILED", world.field(row, "status"))
            assertEquals(null, row.fields["lease_until"])
            assertEquals(RecordValue.Json("[]"), row.fields["results"])
            if (rejected) {
                assertEquals("RULE_PACKAGE_CHANGE", world.audited.single().action)
                assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, world.audited.single().reasonCode)
                assertEquals(RuleApprovalChange(RuleApprovalTransition.LOADED, leased.definitionVersion, leased.packageDigest),
                    world.audited.single().ruleApproval)

            } else assertTrue(world.audited.isEmpty())
            world.unavailableSequences.clear()
            world.evaluationRejection = null
        }
    }

    /** @spec SPEC-005 Nr. 3 und 4 Ein neuerer, nicht betroffener Stand bewahrt den normalen Ladefehlerpfad. */
    @Test
    fun `nicht erfasster Stand behaelt regulaere Ladefehlerbuchung`() {
        val tenant = world.tenant("sequenz-nicht-erfasst", file("1", listOf("a"), evaluate = true))
        val kernel = world.kernel()
        world.activate(tenant, file("2", listOf("a"), listOf("a"), evaluate = true), firstActor)
        start(kernel, tenant, world.clock.now())
        val leased = kernel.claim(tenant).single()
        world.unavailableContent += "2"
        assertEquals(StepOutcome.RETRY, world.kernel().step(leased))
        assertEquals("RUNNING", world.field(world.instances(tenant).single(), "status"))
        assertEquals("RULE_PACKAGE_CHANGE", world.audited.single().action)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, world.audited.single().reasonCode)
        assertEquals(RuleApprovalChange(RuleApprovalTransition.LOADED, leased.definitionVersion, leased.packageDigest),
            world.audited.single().ruleApproval)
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
        evaluate: Boolean = false, maxAttempts: Int? = null,
    ): String {
        val step = when {
            evaluate -> """{"stepId":"check","type":"EVALUATE_RULE","ruleId":"observe"}"""
            waitEvent -> """{"stepId":"wait","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
            "change":"CREATED","timeoutSeconds":"60"}"""
            else -> """{"stepId":"wait","type":"WAIT_FOR_TIMER","durationSeconds":"60"}"""
        }
        val retry = maxAttempts?.let { """, "retryPolicy":{"maxAttempts":"$it"}""" }.orEmpty()
        val processes = definitions.joinToString { id ->
            """{"id":"$id","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},"steps":[$step]$retry}"""
        }
        val abbrueche = aborts.joinToString { """{"definitionId":"$it"}""" }
        return """{"formatVersion":"1","packageId":"frist","version":"$version","schemaRefs":["identity"],
            "rules":[{"ruleId":"observe","typeId":"identity","effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
            "processes":[$processes],"processAborts":[$abbrueche]}"""
    }
}
