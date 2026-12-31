package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import io.github.pt9912.openiam.blf.testing.memory.inPeer
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

/**
 * Prozessinstanzen, deren gebundener Stand nicht lädt, und Mandanten, deren Arbeit scheitert. Das Paket [REPORTING] in
 * Version 1 verlangt den deklarierten Typ [MELDUNG]; der Kern [Case.without] kennt ihn nicht. Das Paket [REVOKING] in
 * Version 7 beendet eine Zuweisung und lädt immer. Der Jitter ist 0.
 */
internal class ProcessUnavailableStandTest {
    private class Case {
        /** Mandant jeder Wirkung des Entzugs. */
        val revoked = mutableListOf<TenantId>()
        private val revoke = object : ProcessCandidateCommandHandler {
            override val commandType = "END_ASSIGNMENT"
            override val fields = listOf(FieldDeclaration("assignmentId", AttributeType.UUID, required = true))

            override fun prepare(
                tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
                fieldProvenance: List<ProcessFieldProvenance>,
            ): PreparedProcessCommand = Prepared(context.tenantId)

            override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
                revoked += (prepared as Prepared).tenantId
                return CommandResult(CommandResult.Outcome.APPLIED)
            }

            override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>) =
                error("der Entzug folgt der Standwahl")
        }

        private class Prepared(val tenantId: TenantId) : PreparedProcessCommand {
            override val outcome = CommandResult.Outcome.APPLIED
        }

        val world = ProcessWorld(listOf(revoke), mapOf("entzug" to "assignmentId"), TYPES)
        private val observability = MemoryObservability(null)
        val full = kernel(TYPES)
        val without = kernel(TYPES.filterNot { it.declared })

        fun kernel(
            types: List<EventTypeDeclaration> = TYPES.filterNot { it.declared }, claimSize: Int = 500,
            unit: UnitOfWork = world.satz.unit, execution: ProcessExecution? = null,
            counters: CounterStore = world.satz.counters, ledger: CommandLedger = world.commandLedger(),
            observer: ObservabilityPort = observability,
        ): ProcessKernel = world.kernel(
            unit, eventTypes = types, counters = counters, ledger = ledger, claimSize = claimSize,
            execution = execution, observability = observer,
            random = object : Random() {
                override fun nextBits(bitCount: Int) = 0

                override fun nextDouble(from: Double, until: Double) = 0.0
            },
        )

        /** Transaktion und Instanz zu jedem Entfernen von Befehlsschlüsseln durch den Kern aus [racing]. */
        val cleared = mutableListOf<Pair<Transaction, CommandCaller>>()

        /** Ein vollständiger Kern, der vor seiner ersten geteilten Paketsperre einmal [change] ausführt. */
        fun racing(types: List<EventTypeDeclaration> = TYPES, change: () -> Unit): ProcessKernel {
            var pending: (() -> Unit)? = change
            val stored = world.satz.counters
            val locking = object : CounterStore by stored {
                override fun lock(
                    tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
                ): Long {
                    if (counter is CounterKey.Package && mode == CounterMode.SHARED) pending?.let {
                        pending = null
                        inPeer(it)
                    }
                    return stored.lock(tx, tenantId, counter, mode, expected)
                }
            }
            val commands = world.commandLedger()
            val clearing = object : CommandLedger by commands {
                override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) {
                    cleared += tx to caller
                    commands.removeByCaller(tx, tenantId, caller)
                }
            }
            return kernel(types, counters = locking, ledger = clearing)
        }

        /** Aktiviert [file] und legt mit dem vollständigen Kern eine Instanz an; genannt wird ihre Zeile. */
        fun instance(tenant: TenantId, file: String, correlation: String = "auftrag"): Record {
            world.activate(tenant, file, Actor("test", "aktivierung"))
            val before = world.instances(tenant)
            world.start(full, tenant, UUID.randomUUID(), correlation, "CREATED")
            return (world.instances(tenant) - before.toSet()).single()
        }

        fun tenant(name: String): TenantId = TenantId(name).also { world.satz.tenant(it) }

        /** Die Zeile der Instanz [before] in ihrem heutigen Stand. */
        fun now(tenant: TenantId, before: Record): Record =
            world.instances(tenant).single { it.fields["instance_id"] == before.fields["instance_id"] }

        fun set(tenant: TenantId, row: Record, vararg fields: Pair<String, RecordValue?>): Record {
            world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
                check(world.satz.records.update(tx, tenant, ProcessKernel.TABLE,
                    listOf(row.fields.getValue("instance_id") as RecordValue), Record(emptyMap()),
                    Record(mapOf(*fields))))
            }
            return now(tenant, row)
        }

        /** Übernimmt die Instanz [row] und lässt die Lease ihres letzten Versuchs ablaufen. */
        fun exhaust(tenant: TenantId, row: Record): Record {
            full.claim(tenant).single()
            world.offset = ProcessKernel.STEP_TIMEOUT
            return set(tenant, row, "step_attempts" to TypedValue.Integer(ProcessKernel.MAX_ATTEMPTS.toLong()))
        }

        /** Die Instanz [before] wartet: Allein `step_deferrals` und `next_run_at` weichen ab, um [seconds]. */
        fun assertWaits(tenant: TenantId, before: Record, seconds: Long = 2) {
            assertEquals(world.deferred(tenant, before), now(tenant, before))
            assertEquals(world.clock.now().plusSeconds(seconds), due(now(tenant, before)))
        }

        fun due(row: Record): Instant = (row.fields.getValue("next_run_at") as RecordValue.DateTime).value

        fun status(tenant: TenantId, row: Record) = world.field(now(tenant, row), "status")

        fun ref(tenant: TenantId, row: Record) = ProcessExecutionRef(
            tenant, (row.fields.getValue("instance_id") as RecordValue.Uuid).value, world.field(row, "correlation_id"),
        )

        fun signals(): List<ReceivedSignal> {
            observability.export()
            return observability.received()
        }
    }

    /**
     * @spec SPEC-455 Nr. 2 b) und Nr. 4
     * @spec SPEC-124 Aufschub vor der Übernahme
     * @spec SPEC-486 Nr. 1 b)
     */
    @Test
    fun `bei fehlender Deklaration bleibt die Wiederholung vor der fehlerhaften Meldung gebucht`() {
        for (point in listOf("count", "log")) for (advance in listOf(false, true)) {
            for (problem in listOf(IllegalStateException(), LinkageError(), OutOfMemoryError())) {
                val case = Case()
                val a = case.tenant("a")
                val row = case.instance(a, REPORTING)
                val signals = WorkerSignals(point, problem)
                val kernel = case.kernel(observer = signals)
                fun checkWait() {
                    val result = kernel.advance(case.ref(a, row))
                    assertEquals(ProcessNext.WAIT to Duration.ofSeconds(2), result.next to result.delay)
                }
                fun call() {
                    if (advance) checkWait()
                    else assertEquals(WorkResult(1, false), steps(kernel, WorkScope.Tenant(a)))
                }
                if (problem is Error) assertSame(problem, assertThrows<Error> { call() }) else call()
                checkWait()
                case.assertWaits(a, row)
                val stops = problem is Error && point == "count"
                assertEquals(if (stops) listOf("count") else listOf("count", "log"), signals.reports)
                assertTrue(signals.tenants.isEmpty())
            }
        }
    }

    /** @spec SPEC-486 Nr. 1 b) und Nr. 5 a) bis c) */
    @Test
    @Timeout(20)
    fun `Fehler der Meldung lassen den übrigen Entzug nur beim VM-Fehler aus`() {
        for (point in listOf("count", "log")) {
            for (kind in listOf("ohne", "abgelaufen", "daneben", "davor", "danach", "VM")) {
                deferral(point, kind, worker = false)
                deferral(point, kind, worker = true)
            }
        }
    }

    private fun deferral(point: String, kind: String, worker: Boolean) {
        val case = Case()
        val a = case.tenant("aa")
        val b = case.tenant("b")
        var row = case.instance(a, REPORTING)
        if (kind == "abgelaufen") {
            case.full.claim(a).single()
            case.world.offset = ProcessKernel.STEP_TIMEOUT
            row = case.now(a, row)
            assertEquals(RecordValue.DateTime(case.world.clock.now()), row.fields["lease_until"])
        }
        val other = if (kind == "daneben") {
            case.world.offset = Duration.ofSeconds(1)
            case.instance(a, REVOKING)
        } else null
        val counted = LinkageError()
        if (kind in setOf("davor", "danach")) {
            val id = case.tenant(if (kind == "davor") "a" else "c")
            val broken = case.instance(id, REVOKING)
            val subject = (broken.fields.getValue("subject_id") as RecordValue.Uuid).value
            case.world.beforeEvaluation = { if (it == subject) throw counted }
        }
        val revoke = case.instance(b, REVOKING)
        val failure = if (kind == "VM") OutOfMemoryError() else LinkageError()
        val signals = WorkerSignals(point, failure)
        val kernel = case.kernel(observer = signals)
        val first = if (kind == "davor") counted else failure
        if (worker) signals.checkStopped(kernel, BackgroundWork.PROCESS_STEP, first)
        else assertSame(first, assertThrows<Error> { steps(kernel, WorkScope.AllTenants) })
        assertEquals(if (point == "count") listOf("count") else listOf("count", "log"), signals.reports)
        assertTrue(signals.tenants.isEmpty())
        case.assertWaits(a, row)
        assertEquals(if (kind == "VM") emptyList() else listOf(b), case.revoked)
        if (kind == "VM") assertEquals(revoke, case.now(b, revoke))
        else assertEquals("COMPLETED", case.status(b, revoke))
        if (other != null) {
            val until = RecordValue.DateTime(case.world.clock.now() + ProcessKernel.STEP_TIMEOUT)
            val claim = mapOf("lease_until" to until, "next_run_at" to until,
                "lease_version" to TypedValue.Integer(1), "step_attempts" to TypedValue.Integer(1))
            assertEquals(Record(other.fields + claim), case.now(a, other))
        }
    }

    private fun tenantError(work: BackgroundWork, execution: ProcessExecution?, problem: Error) {
        val case = Case()
        val (a, b, c) = listOf("a", "b", "c").map(case::tenant)
        val seen = mutableListOf<TenantId>()
        val errors = mapOf(a to problem, b to IllegalStateException(), c to LinkageError())
        val unit = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (scope is TransactionScope.Tenant) {
                    seen += scope.tenantId
                    throw errors.getValue(scope.tenantId)
                }
                return case.world.satz.unit.execute(scope, work)
            }
        }
        val kernel = case.kernel(unit = unit, execution = execution)
        assertSame(problem, assertThrows<Error> { kernel.runDue(work, WorkScope.AllTenants) })
        val signals = case.signals()
        if (problem is VirtualMachineError) {
            assertEquals(listOf(a), seen)
            assertTrue(signals.isEmpty())
        } else {
            assertEquals(listOf(a, b, c), seen)
            assertEquals(listOf(ReceivedSignal.Counter(FAILED, 1, mapOf("work" to work.name))),
                signals.filterIsInstance<ReceivedSignal.Counter>())
            assertEquals(mapOf("operation" to work.name, "tenant_id" to b.value),
                signals.filterIsInstance<ReceivedSignal.Log>().single().fields)
        }
    }

    private fun steps(kernel: ProcessKernel, scope: WorkScope) = kernel.runDue(BackgroundWork.PROCESS_STEP, scope)

    /**
     * M1: Die Deklaration fehlt dem Kern. In A ist danach derselbe oder ein anderer, ladbarer Stand aktiv.
     *
     * @spec SPEC-005 Nr. 3 Übernahme ohne ladbaren Stand
     * @spec SPEC-124 Übernahme nicht möglich
     * @spec SPEC-486 Nr. 1 a)
     */
    @Test
    fun `eine nicht ladbare Instanz hält die übrigen Mandanten nicht auf`() {
        for (other in listOf(false, true)) {
            val case = Case()
            val (a, b, c) = listOf("a", "b", "c").map(case::tenant)
            val stuck = case.instance(a, REPORTING)
            if (other) case.world.activate(a, REVOKING, Actor("test", "aktivierung"))
            val running = listOf(b, c).associateWith { case.instance(it, REVOKING) }

            assertEquals(WorkResult(3, false), steps(case.without, WorkScope.AllTenants))

            assertEquals(listOf(b, c), case.revoked)
            for ((tenant, row) in running) assertEquals("COMPLETED", case.status(tenant, row))
            case.assertWaits(a, stuck)
        }
    }

    /**
     * M2 und M4: Zwei Pakete in einem Mandanten; die Instanz des ersten lädt aus je einem Grund nicht, die des zweiten
     * ist später fällig und entzieht im selben Aufruf.
     *
     * @spec SPEC-124 Übernahme nicht möglich, je Ursache
     * @spec SPEC-005 Nr. 4 a) ungeklärte Zuordnung
     * @spec LH-FA-04
     */
    @Test
    fun `ein Entzug aus einem anderen Paket wirkt neben jeder nicht ladbaren Instanz`() {
        val causes = mapOf<String, Case.(TenantId, Record) -> Record>(
            "Deklaration" to { _, row -> row },
            "Stand fehlt" to { _, row -> row.also { world.missingStands += "1" } },
            "Digest" to { _, row -> row.also { world.unavailableContent += "1" } },
            "Definition fehlt" to { tenant, row -> set(tenant, row, "definition_id" to TypedValue.Text("fehlt")) },
            "Zuordnung ungeklärt" to { tenant, row ->
                world.activate(tenant, reporting("2", emptyList(), aborts = true), Actor("test", "abbruch"))
                world.unavailableSequences += "1"
                row
            },
        )
        for ((cause, break_) in causes) {
            val case = Case()
            val tenant = case.tenant("ein-mandant")
            val stuck = case.break_(tenant, case.instance(tenant, REPORTING))
            case.world.offset = Duration.ofSeconds(1)
            val revoking = case.instance(tenant, REVOKING)
            val kernel = if (cause == "Deklaration") case.without else case.kernel(TYPES)

            assertEquals(WorkResult(2, false), steps(kernel, WorkScope.Tenant(tenant)), cause)

            assertEquals(listOf(tenant), case.revoked, cause)
            assertEquals("COMPLETED", case.status(tenant, revoking), cause)
            case.assertWaits(tenant, stuck)
        }
    }

    /**
     * M3: Fünf nicht ladbare Instanzen vor einer ladbaren, Gruppen zu zwei, ohne dass die Uhr weiterläuft.
     *
     * @spec SPEC-486 Nr. 1 Gruppe und `more`
     * @spec SPEC-124 die wiederholte zählt in der Gruppe
     */
    @Test
    fun `mehr nicht ladbare Instanzen als eine Gruppe verdecken keine ladbare`() {
        val case = Case()
        val tenant = case.tenant("gruppe")
        val stuck = List(5) { case.instance(tenant, REPORTING) }
        case.world.offset = Duration.ofSeconds(1)
        case.instance(tenant, REVOKING)
        val kernel = case.kernel(claimSize = 2)

        val results = List(4) { steps(kernel, WorkScope.Tenant(tenant)) }

        val expected = listOf(WorkResult(2, true), WorkResult(2, true), WorkResult(2, false), WorkResult(0, false))
        assertEquals(expected, results)
        assertEquals(listOf(tenant), case.revoked)
        stuck.forEach { case.assertWaits(tenant, it) }
    }

    /**
     * M5: Die Instanz steht an einem Warteschritt mit vorgemerktem Ereignis, an einer abgelaufenen Frist oder hält eine
     * abgelaufene Lease. Lädt der Stand wieder, geht sie von dort weiter.
     *
     * @spec SPEC-124 gleich welchen Typ ihr Schritt hat
     * @spec SPEC-454 Nr. 3 c)
     */
    @Test
    fun `Warteschritt und abgelaufene Lease bleiben wie sie sind`() {
        val event = """{"stepId":"erst","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2","change":"UPDATED",
            "timeoutSeconds":"3600"}"""
        val timer = """{"stepId":"erst","type":"WAIT_FOR_TIMER","durationSeconds":"60"}"""
        for (kind in listOf("Ereignis", "Frist", "Lease")) {
            val case = Case()
            val tenant = case.tenant("schritt")
            val first = mapOf("Ereignis" to event, "Frist" to timer)[kind]
            val created = case.instance(tenant, reporting("1", listOfNotNull(first, EMIT)))
            when (kind) {
                "Ereignis" -> {
                    steps(case.full, WorkScope.Tenant(tenant))
                    case.world.process(case.full, tenant, case.world.event(UUID.randomUUID(), "auftrag", "UPDATED"))
                }
                "Frist" -> {
                    steps(case.full, WorkScope.Tenant(tenant))
                    case.world.offset = Duration.ofSeconds(60)
                }
                else -> case.full.claim(tenant).also { case.world.offset = ProcessKernel.STEP_TIMEOUT }
            }
            val before = case.now(tenant, created)
            val awaited = JsonReader.read((before.fields.getValue("awaited") as RecordValue.Json).value) as List<*>
            assertEquals(if (kind == "Ereignis") 1 else 0, awaited.size, kind)
            assertEquals(kind != "Lease", before.fields["wait_until"] != null, kind)
            assertEquals(kind == "Lease", before.fields["lease_until"] != null, kind)

            assertEquals(WorkResult(1, false), steps(case.without, WorkScope.Tenant(tenant)), kind)

            case.assertWaits(tenant, before)
            case.world.offset += Duration.ofSeconds(2)
            repeat(2) { steps(case.full, WorkScope.Tenant(tenant)) }
            assertEquals("COMPLETED", case.status(tenant, created), kind)
        }
    }

    /**
     * M6: Zwölf Durchläufe bei höchstens zwei Versuchen; danach lädt der Stand wieder.
     *
     * @spec SPEC-124 kein Versuch, wachsende Wartezeit, keine Höchstzahl
     * @spec SPEC-166
     */
    @Test
    fun `die Instanz scheitert nie und wirkt nach der Behebung einmal`() {
        val case = Case()
        val tenant = case.tenant("dauer")
        val policy = ""","retryPolicy":{"maxAttempts":"2"}"""
        val created = case.instance(tenant, reporting("1", listOf(EMIT), policy))
        for (seconds in listOf<Long>(2, 4, 8, 16, 32, 64, 128, 256, 300, 300, 300, 300)) {
            val before = case.now(tenant, created)
            assertEquals(WorkResult(1, false), steps(case.without, WorkScope.Tenant(tenant)))
            case.assertWaits(tenant, before, seconds)
            assertEquals(WorkResult(0, false), steps(case.without, WorkScope.Tenant(tenant)))
            case.world.offset += Duration.ofSeconds(seconds)
        }
        assertEquals(TypedValue.Integer(0), case.now(tenant, created).fields["step_attempts"])

        repeat(3) { steps(case.full, WorkScope.Tenant(tenant)) }
        assertEquals("COMPLETED", case.status(tenant, created))
        assertEquals(1, case.world.outboxRows(tenant).size)
    }

    /**
     * M8 je Arbeit des Kerns: Jede Transaktion von B scheitert mit einem fremden Code oder ohne Code.
     *
     * @spec SPEC-486 Nr. 1 b) und c)
     * @spec SPEC-1011
     */
    @Test
    fun `ein scheiternder Mandant hält bei keiner Arbeit des Kerns die übrigen auf`() {
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) = Unit
            override fun cancel(execution: ProcessExecutionRef) = Unit
        }
        val works = mapOf(BackgroundWork.PROCESS_STEP to null, BackgroundWork.PROCESS_WAKE to adapter,
            BackgroundWork.PROCESS_ABORT to null, BackgroundWork.PROCESS_CLEANUP to null)
        for ((work, execution) in works) {
            for (problem in listOf(LinkageError(), OutOfMemoryError())) tenantError(work, execution, problem)
        }
        val failures = listOf(BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE), IllegalStateException("eingespielt"))
        for ((work, execution) in works) for (failure in failures) {
            val case = Case()
            val (a, b, c) = listOf("a", "b", "c").map(case::tenant)
            val seen = mutableListOf<TenantId>()
            val failing = object : UnitOfWork {
                override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                    if (scope is TransactionScope.Tenant) seen += scope.tenantId
                    if (scope == TransactionScope.Tenant(b)) throw failure
                    return case.world.satz.unit.execute(scope, work)
                }
            }
            val kernel = case.kernel(unit = failing, execution = execution)
            for (scope in listOf(WorkScope.AllTenants, WorkScope.Tenant(b))) {
                val ended = assertThrows<BlfException> { kernel.runDue(work, scope) }
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, ended.code, "$work")
                assertSame(failure, ended.cause, "$work")
            }
            assertEquals(listOf(a, b, c, b), seen, "$work")
            val code = (failure as? BlfException)?.let { mapOf("code" to it.code.name) }.orEmpty()
            val signals = case.signals()
            val counter = ReceivedSignal.Counter(FAILED, 1, mapOf("work" to work.name) + code)
            assertEquals(List(2) { counter }, signals.filterIsInstance<ReceivedSignal.Counter>())
            val log = signals.filterIsInstance<ReceivedSignal.Log>().single()
            val fields = mapOf("operation" to work.name, "tenant_id" to "b") + code
            assertEquals(LogLevel.WARN to fields, log.level to log.fields)
        }
    }

    /**
     * M11 und M14: `advance` und der Lauf buchen dieselbe Wiederholung und melden sie je einmal, der Mandant nicht.
     * Fehlt allein die Deklaration, entsteht kein Audit; eine Ladeabweisung mit Stand schreibt je Durchlauf eines.
     *
     * @spec SPEC-454 Nr. 3 b)
     * @spec SPEC-684
     * @spec SPEC-128
     * @spec SPEC-041 i)
     */
    @Test
    fun `jeder Durchlauf meldet die Instanz und nie den Mandanten`() {
        val codes = listOf(false to "RULE_SNAPSHOT_UNAVAILABLE", true to "RULE_PACKAGE_INTEGRITY_FAILED")
        for ((rejected, code) in codes) {
            val case = Case()
            val tenant = case.tenant("meldung")
            val created = case.instance(tenant, REPORTING)
            if (rejected) case.world.unavailableContent += "1"
            val at = List(2) { run ->
                val before = case.now(tenant, created)
                if (run == 0) assertEquals(WorkResult(1, false), steps(case.without, WorkScope.AllTenants))
                else {
                    val advanced = case.without.advance(case.ref(tenant, created))
                    assertEquals(ProcessNext.WAIT to Duration.ofSeconds(4), advanced.next to advanced.delay)
                }
                case.assertWaits(tenant, before, seconds = 2L shl run)
                case.world.clock.now().also { case.world.offset = Duration.ofSeconds(2) }
            }

            val ref = case.ref(tenant, created)
            val fields = mapOf("tenant_id" to "meldung", "correlation_id" to ref.correlationId,
                "instance_id" to ref.instanceId.toString(), "step_id" to "melden", "code" to code)
            assertEquals(at.flatMap { listOf(ReceivedSignal.Counter(DEFERRED, 1, mapOf("code" to code)),
                ReceivedSignal.Log(LogLevel.WARN, it, "Prozessschritt wird ohne Versuch wiederholt", fields)) },
                case.signals())
            val events = List(if (rejected) 2 else 0) { "RULE_PACKAGE_CHANGE" to code }
            assertEquals(events, case.world.audited.map { it.action to it.reasonCode })
        }
    }

    /**
     * M12: Der festgelegte Abbruch braucht den Stand nicht.
     *
     * @spec SPEC-005 Nr. 4 a) Abbruch ohne ladbaren Inhalt
     */
    @Test
    fun `ein festgelegter Abbruch wirkt an der nicht ladbaren Instanz`() {
        val case = Case()
        val tenant = case.tenant("abbruch")
        val created = case.instance(tenant, REPORTING)
        case.world.activate(tenant, reporting("2", emptyList(), aborts = true), Actor("test", "abbruch"))

        assertEquals(WorkResult(1, false), steps(case.without, WorkScope.Tenant(tenant)))

        assertEquals("ABORTED", case.status(tenant, created))
        assertEquals(listOf("PROCESS_INSTANCE_ABORT"), case.world.audited.map { it.action })
        assertEquals(emptyList<ReceivedSignal>(), case.signals())
    }

    /**
     * M12a: Der Abbruch wird festgeschrieben, nachdem die Übernahme geplant und bevor das Paket gesperrt ist, einmal an
     * einer Instanz mit erschöpftem Budget, einmal an einer mit offenem. Er gilt im selben Aufruf; die Befehlsschlüssel
     * entfernt dieselbe Transaktion, die ihn verbucht.
     *
     * @spec SPEC-005 Nr. 4 b) und c) Abbruch vor der Paketsperre eines nächsten Schritts
     */
    @Test
    fun `ein Abbruch zwischen Planung und Paketsperre beendet die Instanz statt der geplanten Übernahme`() {
        for (advance in listOf(false, true)) for (exhausted in listOf(true, false)) {
            val case = Case()
            val tenant = case.tenant("wettlauf")
            val created = case.instance(tenant, REPORTING)
            if (exhausted) case.exhaust(tenant, created)
            val kernel = case.racing {
                case.world.activate(tenant, reporting("2", emptyList(), aborts = true), Actor("test", "abbruch"))
            }
            val at = "advance=$advance exhausted=$exhausted"

            if (advance) assertEquals(ProcessNext.DONE, kernel.advance(case.ref(tenant, created)).next, at)
            else assertEquals(WorkResult(1, false), steps(kernel, WorkScope.Tenant(tenant)), at)

            assertEquals("ABORTED", case.status(tenant, created), at)
            assertEquals(listOf("PROCESS_INSTANCE_ABORT"), case.world.audited.map { it.action }, at)
            val caller = CommandCaller.Process(case.ref(tenant, created).instanceId)
            assertEquals(caller, case.cleared.single { it.first === case.world.auditTransactions.single() }.second, at)
            assertEquals(emptyList<ReceivedSignal>(), case.signals(), at)
        }
    }

    /**
     * M12a: Zwischen Planung und Paketsperre entsteht eine Festlegung, deren Zuordnung zum Stand der Instanz ungeklärt
     * ist. Die geplante Übernahme entfällt, die Instanz wartet.
     *
     * @spec SPEC-005 Nr. 4 a) ungeklärte Zuordnung vor einer Übernahme
     * @spec SPEC-124 Übernahme nicht möglich
     */
    @Test
    fun `eine vor der Paketsperre ungeklärte Zuordnung verhindert die geplante Übernahme`() {
        for (advance in listOf(false, true)) {
            val case = Case()
            val tenant = case.tenant("wettlauf")
            val created = case.instance(tenant, REPORTING)
            val kernel = case.racing {
                case.world.activate(tenant, reporting("2", emptyList(), aborts = true), Actor("test", "abbruch"))
                case.world.unavailableSequences += "1"
            }

            if (advance) assertEquals(ProcessNext.WAIT, kernel.advance(case.ref(tenant, created)).next)
            else assertEquals(WorkResult(1, false), steps(kernel, WorkScope.Tenant(tenant)))

            case.assertWaits(tenant, created)
        }
    }

    /**
     * M12b: Ein anderer Kern, dem die Deklaration nicht fehlt, übernimmt die Instanz, nachdem ihre Wiederholung
     * geplant und bevor das Paket gesperrt ist. Seine Übernahme bleibt unberührt, und nichts ist als Wiederholung
     * gemeldet.
     *
     * @spec SPEC-454 Nr. 11 Instanzsperre vor der Buchung
     * @spec SPEC-124 Übernahme nicht möglich
     */
    @Test
    fun `eine vor der Paketsperre übernommene Instanz wird nicht als Wiederholung gebucht`() {
        for (advance in listOf(false, true)) {
            val case = Case()
            val tenant = case.tenant("wettlauf")
            val created = case.instance(tenant, REPORTING)
            var taken: Record? = null
            val kernel = case.racing(TYPES.filterNot { it.declared }) {
                case.full.claim(tenant).single()
                taken = case.now(tenant, created)
            }

            if (advance) assertEquals(ProcessNext.WAIT, kernel.advance(case.ref(tenant, created)).next)
            else assertEquals(WorkResult(0, false), steps(kernel, WorkScope.Tenant(tenant)))

            assertEquals(taken, case.now(tenant, created), "advance=$advance")
            assertEquals(TypedValue.Integer(1), case.now(tenant, created).fields["step_attempts"])
            assertEquals(emptyList<ReceivedSignal>(), case.signals(), "advance=$advance")
        }
    }

    /**
     * M12: Ohne ladbare Definition ist das Budget nicht feststellbar; auch der letzte Versuch mit abgelaufener Lease
     * endet nicht.
     *
     * @spec SPEC-124 die Instanz gilt nicht als erschöpft
     * @spec SPEC-454 Nr. 3 b)
     */
    @Test
    fun `eine abgelaufene Lease an der Höchstzahl endet ohne ladbaren Stand nicht`() {
        for (advance in listOf(false, true)) {
            val case = Case()
            val tenant = case.tenant("budget")
            val created = case.instance(tenant, REPORTING)
            val before = case.exhaust(tenant, created)

            if (advance) assertEquals(ProcessNext.WAIT, case.without.advance(case.ref(tenant, created)).next)
            else assertEquals(WorkResult(1, false), steps(case.without, WorkScope.Tenant(tenant)))

            case.assertWaits(tenant, before)
        }
    }

    /**
     * M12: Lässt sich das Ereignis der Ladeabweisung nicht schreiben, ist nichts gebucht, und der Mandant scheitert;
     * der nächste läuft.
     *
     * @spec SPEC-442 Nr. 1 c) Ereignis und Buchung in einer Transaktion
     * @spec SPEC-486 Nr. 1 b)
     */
    @Test
    fun `ohne Audit der Ladeabweisung ist keine Wiederholung gebucht`() {
        val case = Case()
        val (a, b) = listOf("a", "b").map(case::tenant)
        val created = case.instance(a, REPORTING)
        case.world.unavailableContent += "1"
        case.world.auditFailure = IllegalStateException("Audit")
        case.instance(b, REVOKING)

        val ended = assertThrows<BlfException> { steps(case.without, WorkScope.AllTenants) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, ended.code)

        assertEquals(created, case.now(a, created))
        assertEquals(listOf(b), case.revoked)
        assertEquals(emptyList<AuditEventDraft>(), case.world.audited)
        assertEquals(listOf(FAILED), case.signals().filterIsInstance<ReceivedSignal.Counter>().map { it.name })
        assertThrows<BlfException> { case.without.advance(case.ref(a, created)) }
        assertEquals(created, case.now(a, created))
        assertTrue(case.signals().filterIsInstance<ReceivedSignal.Counter>().none { it.name == DEFERRED })
    }

    private companion object {
        const val MELDUNG = "Gemeldet.v1"
        const val EMIT = """{"stepId":"melden","type":"EMIT_EVENT","eventType":"$MELDUNG"}"""
        const val DEFERRED = "blf.process.step.deferred"
        const val FAILED = "blf.work.tenant.failed"
        val TYPES = listOf(EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false),
            EventTypeDeclaration(MELDUNG, declared = true))
        val REPORTING = reporting("1", listOf(EMIT))
        val REVOKING = file("entzug", "7", process("entziehen", """{"stepId":"entzug","type":"APPLY_COMMAND",
            "commandType":"END_ASSIGNMENT","fields":{"assignmentId":{"op":"attr","source":"resource",
            "name":"${'$'}id"}}}"""))

        fun reporting(version: String, steps: List<String>, policy: String = "", aborts: Boolean = false) = file(
            "meldung", version, if (steps.isEmpty()) "" else process("melden", steps.joinToString(), policy),
            if (aborts) """{"definitionId":"melden"}""" else "",
        )

        private fun process(id: String, steps: String, policy: String = "") = """{"id":"$id",
            "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
            "steps":[$steps]$policy}"""

        private fun file(packageId: String, version: String, processes: String, aborts: String = "") =
            """{"formatVersion":"1","packageId":"$packageId","version":"$version","schemaRefs":["identity"],
            "rules":[{"ruleId":"observe","typeId":"identity",
              "effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
            "processes":[$processes],"processAborts":[$aborts]}"""
    }
}
