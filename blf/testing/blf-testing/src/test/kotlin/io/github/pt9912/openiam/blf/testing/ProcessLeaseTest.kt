package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.adapter.driving.ProcessWorker
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

/** W4, W5, W14 und W15 über den Entzug am gebundenen Speicher. */
@Timeout(20)
internal class ProcessLeaseTest {
    private val ended = mutableListOf<UUID>()
    private val world = ProcessWorld(listOf(End()))
    private val active = AtomicReference(LifecycleState.READY)
    private var kernel = world.kernel(state = active::get)
    private val tenant = world.tenant("gruppe", file(3))
    private val scope = WorkScope.Tenant(tenant)

    private fun create(t: TenantId = tenant): ProcessExecutionRef = world.startWaiting(kernel, t)

    private fun row(ref: ProcessExecutionRef) = world.instances(ref.tenantId).single {
        it.fields["instance_id"] == RecordValue.Uuid(ref.instanceId)
    }

    private fun subject(ref: ProcessExecutionRef) = (row(ref).fields.getValue("subject_id") as RecordValue.Uuid).value
    private fun attempts(ref: ProcessExecutionRef) =
        (row(ref).fields.getValue("step_attempts") as TypedValue.Integer).value
    private fun status(ref: ProcessExecutionRef) = world.field(row(ref), "status")
    private fun group() = kernel.runDue(BackgroundWork.PROCESS_STEP, scope)

    /** Stellt Reihenfolge und bereits verbrauchte Versuche vor dem Aufruf ein. */
    private fun set(ref: ProcessExecutionRef, seconds: Long, used: Long, expired: Boolean = false) {
        val at = world.clock.now().plusSeconds(seconds)
        val fields = mapOf(
            "next_run_at" to RecordValue.DateTime(at), "step_attempts" to TypedValue.Integer(used),
            "lease_version" to TypedValue.Integer(used),
            "lease_until" to if (expired) RecordValue.DateTime(at) else null,
        )
        change(ref, fields)
    }

    private fun change(ref: ProcessExecutionRef, fields: Map<String, RecordValue?>) {
        world.satz.unit.execute(TransactionScope.Tenant(ref.tenantId)) { tx ->
            check(world.satz.records.update(tx, ref.tenantId, ProcessKernel.TABLE,
                listOf(RecordValue.Uuid(ref.instanceId)), Record(emptyMap()), Record(fields)))
        }
    }

    private fun three() = List(3) { create() }.sortedBy { it.instanceId.toString() }

    /** @spec SPEC-486 Nr. 5 b) und f) Schritt und abschließende Prüfung am Worker */
    @Test
    fun `ein Fehler der abschließenden Prüfung hält den Prozessworker nicht an`() {
        val a = create()
        world.beforeEvaluation = { throw LinkageError() }
        val finished = CountDownLatch(1)
        val signals = WorkerSignals(stopped = finished)
        val port = BackgroundWorkPort { work, all ->
            if (work != BackgroundWork.PROCESS_STEP) {
                // Der zweite Faden bleibt hier, bis die Instanz beendet ist oder die Arbeit anhält.
                if (work == BackgroundWork.PROCESS_ABORT) finished.await()
                WorkResult(0, false)
            } else try {
                kernel.runDue(work, all).also { finished.countDown() }
            } catch (problem: LinkageError) {
                world.offset += LEASE
                throw problem
            }
        }
        ProcessWorker(port, Duration.ofMillis(100)).use {
            signals.bind(it.errors)
            it.start()
            finished.await()
            assertTrue(signals.values().isEmpty())
        }
        assertEquals(4, signals.lines.size)
        assertEquals("FAILED", status(a))
    }

    /** @spec SPEC-486 Nr. 5 e) Einzelübernahme auch für den fälligen Entzug hinter dem Fehler */
    @Test
    fun `hinter dem Fehler verlieren die beiden übrigen Entzüge nur einen Versuch`() {
        for (error in listOf(LinkageError(), StackOverflowError())) ProcessLeaseTest().retry(error)
    }

    private fun retry(problem: Error) {
        val (a, b, c) = three()
        val broken = subject(a)
        fun restart() {
            if (problem is VirtualMachineError) {
                assertEquals(WorkResult(0, false), group())
                kernel = world.kernel()
            }
        }
        world.beforeEvaluation = { if (it == broken) throw problem }
        assertSame(problem, assertThrows<Error> { group() })
        assertEquals(listOf(1L, 1L, 1L), listOf(a, b, c).map(::attempts))
        assertEquals(emptyList<UUID>(), ended)
        world.offset = LEASE
        restart()
        assertSame(problem, assertThrows<Error> { group() })
        assertEquals(listOf(2L, 1L, 1L), listOf(a, b, c).map(::attempts))
        restart()
        assertEquals(WorkResult(1, true), group())
        assertEquals(WorkResult(1, false), group())
        assertEquals(listOf(subject(b), subject(c)), ended)
        repeat(2) {
            world.offset += LEASE
            if (it > 0) restart()
            assertSame(problem, assertThrows<Error> { group() })
        }
        assertEquals("FAILED", status(a))
    }

    /** @spec SPEC-486 Nr. 5 e) Fälligkeit vor Kennung bei einer abgelaufenen oder letzten Lease */
    @Test
    fun `die früher fällige größere Kennung läuft vor der Grenze`() {
        val (c, b, a) = three()
        set(a, -3, 0)
        set(b, -2, 2)
        set(c, -1, 0)
        val before = row(b)
        assertEquals(WorkResult(1, true), group())
        assertEquals(listOf(subject(a)), ended)
        assertEquals(before, row(b))
        assertEquals(WorkResult(1, true), group())
        assertEquals(listOf(subject(a), subject(b)), ended)
        assertEquals(WorkResult(1, false), group())
    }

    /** @spec SPEC-486 Nr. 5 e) Grenze der Gruppe vor einer abgelaufenen Lease mit übrigen Versuchen */
    @Test
    fun `die Gruppe endet vor einer abgelaufenen Lease mit übrigen Versuchen`() {
        val (a, b, c) = three()
        set(a, -3, 0)
        set(b, -2, 1, expired = true)
        set(c, -1, 0)
        val waiting = listOf(b, c).map(::row)
        assertEquals(WorkResult(1, true), group())
        assertEquals("COMPLETED", status(a))
        assertEquals(waiting, listOf(b, c).map(::row))
        assertEquals(WorkResult(1, true), group())
        assertEquals("COMPLETED", status(b))
        assertEquals(waiting.last(), row(c))
        assertEquals(WorkResult(1, false), group())
    }

    /** @spec SPEC-486 Nr. 5 f) Fehler bei der erneuten Prüfung über beide Eingänge */
    @Test
    fun `der Prüffehler beendet allein die erschöpfte Instanz ohne weiteres Laden`() {
        for (advance in listOf(false, true)) for (error in listOf(LinkageError(), StackOverflowError())) {
            val a = create()
            val b = create()
            val before = row(b)
            set(a, -1, 3, expired = true)
            val audit = world.audited.toList()
            var calls = 0
            world.beforeEvaluation = { calls++; throw error }
            assertSame(error, assertThrows<Error> { if (advance) kernel.advance(a) else group() })
            assertEquals(1, calls)
            assertEquals(audit, world.audited)
            assertEquals("FAILED", status(a))
            assertEquals(before, row(b))
            world.beforeEvaluation = {}
            if (error is VirtualMachineError) kernel = world.kernel()
            assertEquals(WorkResult(1, false), group())
            assertEquals("COMPLETED", status(b))
        }
    }

    /** @spec SPEC-486 Nr. 5 e) und f) Die dauerhafte Sperre des Platzes gilt allein für `runDue`. */
    @Test
    fun `bei advance endet der Schritt auch nach VM-Fehlern am selben Kern nach der Höchstzahl`() {
        for (error in listOf(LinkageError(), StackOverflowError())) ProcessLeaseTest().exhaustByAdvance(error)
    }

    private fun exhaustByAdvance(error: Error) {
        val a = create()
        world.beforeEvaluation = { throw error }
        for (used in 1L..3L) {
            assertSame(error, assertThrows<Error> { kernel.advance(a) })
            assertEquals(used, attempts(a))
            world.offset += LEASE
        }
        assertEquals("RUNNING", status(a))
        assertSame(error, assertThrows<Error> { kernel.advance(a) })
        assertEquals("FAILED", status(a))
    }

    /** @spec SPEC-486 Nr. 5 e) und f) VM-Fehler der Prüfung je Eingang, danach eine weitere abgelaufene Lease */
    @Test
    fun `nach einem VM-Fehler sperrt allein runDue den Platz und allein für runDue`() {
        for (entry in listOf("advance", "claim", "runDue")) ProcessLeaseTest().checkEntry(entry)
    }

    private fun checkEntry(entry: String) {
        val a = create()
        val b = create()
        set(a, -2, 3, expired = true)
        set(b, -1, 3, expired = true)
        val before = row(b)
        val fatal = StackOverflowError()
        world.beforeEvaluation = { throw fatal }
        assertSame(fatal, assertThrows<Error> {
            when (entry) {
                "advance" -> kernel.advance(a)
                "claim" -> kernel.claim(tenant)
                else -> group()
            }
        })
        assertEquals("FAILED", status(a))
        world.beforeEvaluation = {}
        assertEquals(WorkResult(0, false), group())
        if (entry == "runDue") {
            assertEquals(before, row(b))
            kernel.advance(b)
        }
        assertEquals("FAILED", status(b))
    }

    /** @spec SPEC-486 Nr. 5 e) Beendete Instanzen bilden keine eigene Gruppe. */
    @Test
    fun `verbrauchte Instanzen laufen in der Gruppe gewöhnlicher mit`() {
        val a = create()
        val b = create()
        val c = create()
        val d = create()
        set(a, -4, 0)
        set(b, -3, 3, expired = true)
        set(c, -2, 3)
        set(d, -1, 0)
        assertEquals(WorkResult(2, false), group())
        assertEquals(listOf("COMPLETED", "FAILED", "FAILED", "COMPLETED"), listOf(a, b, c, d).map(::status))
    }

    /** @spec SPEC-486 Nr. 5 e) Was der Aufruf ohne Übernahme beendet, steht einer Einzelübernahme nicht im Weg. */
    @Test
    fun `hinter einer beendeten Instanz läuft die abgelaufene Lease im selben Aufruf allein`() {
        for (kind in listOf("Lease", "Versuche", "Urheber", "Frist", "Abbruch")) ProcessLeaseTest().checkBehind(kind)
    }

    private fun checkBehind(kind: String) {
        val elapsed = create()
        val last = create()
        if (kind in setOf("Frist", "Abbruch")) world.activate(tenant, waiting("1", TIMER, ""), Actor("test", "neu"))
        val first = create()
        if (kind == "Abbruch") {
            world.activate(tenant, waiting("2", "", """{"definitionId":"zuvor"}"""), Actor("test", "abbruch"))
        }
        world.offset = Duration.ofSeconds(60)
        set(first, -3, if (kind in setOf("Lease", "Versuche")) 3 else 0, expired = kind == "Lease")
        if (kind == "Urheber") {
            val broken = """[{"stepId":"revoke","matched":true,"causes":{}}]"""
            change(first, mapOf("results" to RecordValue.Json(broken)))
        }
        set(elapsed, -2, 1, expired = true)
        set(last, -1, 0)
        val before = row(last)
        val finished = if (kind in setOf("Lease", "Versuche")) 0 else 1
        assertEquals(WorkResult(1 + finished, true), group(), kind)
        assertTrue(status(first) != "RUNNING", kind)
        assertEquals("COMPLETED", status(elapsed), kind)
        assertEquals(before, row(last), kind)
        assertEquals(WorkResult(1, false), group(), kind)
    }

    private fun afterRollback(problem: Error, action: () -> Unit) = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T = try {
            world.satz.unit.execute(scope, work)
        } catch (failure: Error) {
            if (failure === problem) action()
            throw failure
        }
    }

    /** @spec SPEC-486 Nr. 5 e) Die Vorbereitung der Prüfung verbraucht nichts von der Platzfrist. */
    @Test
    fun `der Prüfplatz bleibt nach langer Vorbereitung bis zum Ende seiner Frist belegt`() {
        for (advance in listOf(false, true)) ProcessLeaseTest().checkDeadline(advance)
    }

    private fun checkDeadline(advance: Boolean) {
        val a = create()
        val other = world.tenant("weitere", file(3))
        val b = create(other)
        set(a, -2, 3, expired = true)
        set(b, -1, 1, expired = true)
        val before = row(b)
        val problem = LinkageError()
        val start = Duration.ofSeconds(290)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val unit = afterRollback(problem) { entered.countDown(); release.await() }
        val records = object : RecordStore by world.satz.records {
            override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
                if (tenantId == tenant && table == "blf_process_abort" && world.offset.isZero) world.offset = start
                return world.satz.records.find(tx, tenantId, table, query)
            }
        }
        kernel = world.kernel(unit, records)
        world.beforeEvaluation = { world.beforeEvaluation = {}; throw problem }
        fun second() = kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(other))
        Executors.newSingleThreadExecutor().use { pool ->
            val first = pool.submit<Error> { assertThrows<Error> { if (advance) kernel.advance(a) else group() } }
            try {
                entered.await()
                assertEquals(start, world.offset)
                world.offset = start.plusSeconds(300).minusNanos(1)
                assertEquals(WorkResult(0, false), second())
                assertEquals(before, row(b))
                world.offset = start.plusSeconds(300)
                assertEquals(WorkResult(1, false), second())
                assertEquals("COMPLETED", status(b))
            } finally {
                release.countDown()
            }
            assertSame(problem, first.get())
        }
    }

    /** @spec SPEC-486 Nr. 5 f) Die weitere Transaktion verlangt den aktiven Mandanten und dieselbe Lease. */
    @Test
    fun `bei Mandantensperre, Zurückstellung oder anderer Frist derselben Version unterbleibt der Abschluss`() {
        for (advance in listOf(false, true)) for (change in listOf("Sperre", "Zurückstellung", "Frist")) {
            ProcessLeaseTest().checkChanged(advance, change)
        }
    }

    private fun checkChanged(advance: Boolean, change: String) {
        val a = create()
        set(a, -2, 3, expired = true)
        val problem = LinkageError()
        lateinit var after: Record
        kernel = world.kernel(afterRollback(problem) {
            val now = world.clock.now()
            when (change) {
                "Sperre" -> suspendTenant()
                "Zurückstellung" -> change(a, mapOf("lease_until" to null, "step_attempts" to TypedValue.Integer(2)))
                else -> change(a, mapOf("lease_until" to RecordValue.DateTime(now.minusSeconds(1))))
            }
            after = row(a)
        })
        val before = row(a)
        world.beforeEvaluation = { throw problem }
        assertSame(problem, assertThrows<Error> { if (advance) kernel.advance(a) else group() })
        assertEquals(before.fields["lease_version"], after.fields["lease_version"])
        assertEquals(change == "Sperre", before == after)
        assertEquals(after, row(a), change)
    }

    private fun suspendTenant() = world.satz.unit.execute(TransactionScope.Installation) { tx ->
        val store = world.satz.tenants
        val current = checkNotNull(store.find(tx, tenant, LockMode.EXCLUSIVE))
        val now = world.clock.now()
        val suspended = current.copy(
            state = TenantState.SUSPENDED, version = current.version + 1, since = now,
            locks = current.locks + TenantLock(now),
        )
        check(store.update(tx, suspended, current.version))
    }

    /** @spec SPEC-486 Nr. 5 f) Nach gescheiterter Folge prüft der nächste Aufruf erneut, je Eingang */
    @Test
    fun `scheitert die weitere Transaktion ist die nächste Prüfung möglich`() {
        for (advance in listOf(false, true)) ProcessLeaseTest().checkRetry(advance)
    }

    private fun checkRetry(advance: Boolean) {
        val a = create()
        set(a, -1, 3, expired = true)
        val problem = LinkageError()
        var called = false
        var fail = false
        kernel = world.kernel(object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (fail) {
                    fail = false
                    called = true
                    throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                }
                return world.satz.unit.execute(scope, work)
            }
        })
        val before = row(a)
        world.beforeEvaluation = { fail = true; throw problem }
        assertSame(problem, assertThrows<Error> { if (advance) kernel.advance(a) else group() })
        assertEquals(true, called)
        assertEquals(before, row(a))
        world.beforeEvaluation = {}
        if (advance) kernel.advance(a) else group()
        assertEquals("FAILED", status(a))
    }

    /**
     * Hält je Instanz aus [refs] den Faden, dessen Transaktion ihre Lease geschrieben hat, einmal an: nach dem Commit,
     * vor der Ausführung und ohne Transaktionssperren. Andere Fäden laufen weiter, auch wenn sie die Lease schon sehen.
     */
    private fun afterClaim(
        entered: CountDownLatch, release: CountDownLatch, vararg refs: ProcessExecutionRef,
        size: Int = ProcessKernel.EVENT_CAUSES_CLEANUP_BATCH_SIZE,
    ) {
        val waiting = ConcurrentHashMap.newKeySet<UUID>().apply { addAll(refs.map { it.instanceId }) }
        val leased = ConcurrentHashMap<Transaction, UUID>()
        val records = object : RecordStore by world.satz.records {
            override fun update(
                tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
                changes: Record,
            ): Boolean {
                val written = world.satz.records.update(tx, tenantId, table, key, expected, changes)
                if (written && table == ProcessKernel.TABLE && changes.fields["lease_until"] != null) {
                    val id = (key.single() as RecordValue.Uuid).value
                    if (id in waiting) leased[tx] = id
                }
                return written
            }
        }
        kernel = world.kernel(object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                var own: UUID? = null
                val result = world.satz.unit.execute(scope) { tx -> work(tx).also { own = leased.remove(tx) } }
                if (own != null && waiting.remove(own)) {
                    entered.countDown()
                    release.await()
                }
                return result
            }
        }, records, claimSize = size, state = active::get)
    }

    /** @spec SPEC-486 Nr. 5 e) Bei belegtem Platz zählt die abgelaufene Lease weder zur Gruppe noch zum Rest. */
    @Test
    fun `der zweite Faden arbeitet neben der gesperrten Lease weiter`() {
        for (size in listOf(1, 4)) for (used in listOf(0L, 2L)) ProcessLeaseTest().besideHeld(size, used)
    }

    private fun besideHeld(size: Int, used: Long) {
        val (a, b, d) = three()
        val behind = create()
        set(a, -4, 1, expired = true)
        set(b, -3, 1, expired = true)
        set(d, -2, used)
        set(behind, -1, 1, expired = true)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val before = listOf(b, behind).map(::row)
        afterClaim(entered, release, a, size = size)
        Executors.newSingleThreadExecutor().use { pool ->
            val first = pool.submit<WorkResult> { group() }
            try {
                entered.await()
                assertEquals(WorkResult(1, false), group())
                assertEquals(before, listOf(b, behind).map(::row))
                assertEquals("COMPLETED", status(d))
            } finally {
                release.countDown()
            }
            first.get()
        }
        assertEquals(WorkResult(1, true), group())
        assertEquals(WorkResult(1, false), group())
    }

    /** @spec SPEC-486 Nr. 5 e) Der Platz endet mit der neuen Lease, auch wenn der Lauf nicht zurückkehrt. */
    @Test
    fun `kehrt ein Schritt nicht zurück beginnt die nächste abgelaufene Lease nach seiner Frist`() {
        val a = create()
        val b = create()
        set(a, -2, 1, expired = true)
        set(b, -1, 1, expired = true)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val before = row(b)
        afterClaim(entered, release, a)
        Executors.newSingleThreadExecutor().use { pool ->
            val first = pool.submit<WorkResult> { group() }
            try {
                entered.await()
                world.offset = LEASE.minusNanos(1)
                assertEquals(WorkResult(0, false), group())
                assertEquals(before, row(b))
                world.offset = LEASE
                assertEquals(WorkResult(1, true), group())
                assertEquals("COMPLETED", status(b))
                assertEquals("RUNNING", status(a))
            } finally {
                release.countDown()
            }
            assertEquals(WorkResult(0, true), first.get())
        }
        assertEquals(listOf(subject(b)), ended)
        assertEquals(WorkResult(1, false), group())
        assertEquals(listOf(subject(b), subject(a)), ended)
    }

    /**
     * @spec SPEC-486 Nr. 5 e) Nach dem Schließen vor dem letzten Versuch
     * @spec SPEC-428 Nr. 7 Der späte Schritt wirkt nicht
     */
    @Test
    fun `zwei Fäden lassen den letzten Versuch beim Abschalten für den neuen Kern übrig`() {
        for (max in listOf(3, 1)) ProcessLeaseTest().shutdown(max)
    }

    private fun shutdown(max: Int) {
        val other = world.tenant("anderer", file(3))
        val blocked = create(other)
        val a = create()
        val b = create()
        if (max == 1) world.activate(tenant, file(max), Actor("test", "wechsel"))
        val c = create()
        set(a, -3, 0)
        set(b, -2, 0)
        set(c, -1, max - 1L)
        val saved = row(c)
        val entered = CountDownLatch(2)
        val release = CountDownLatch(1)
        afterClaim(entered, release, a, blocked)
        val worker = ProcessWorker(kernel, Duration.ofMillis(10), threads = 2).start()
        try {
            entered.await()
            active.set(LifecycleState.SHUTTING_DOWN)
            assertEquals(2, worker.close(Duration.ZERO))
            active.set(LifecycleState.CLOSED)
            assertEquals(saved, row(c))
            assertEquals(listOf(1L, 1L), listOf(a, b).map(::attempts))
        } finally {
            release.countDown()
            worker.close()
        }
        assertEquals(emptyList<UUID>(), ended)
        kernel = world.kernel()
        world.beforeEvaluation = {}
        world.offset = LEASE
        repeat(3) { assertEquals(WorkResult(1, it != 2), group()) }
        assertEquals(subject(c), ended.first())
        assertEquals(setOf(subject(a), subject(b), subject(c)), ended.toSet())
    }

    /** Entzug als Double: Er vermerkt das Objekt, wenn der Schritt ihn anwendet. */
    private inner class End : ProcessCandidateCommandHandler {
        override val commandType = "END_ASSIGNMENT"
        override val fields = listOf(FieldDeclaration("identityId", AttributeType.UUID, required = true))

        override fun execute(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
        ): CommandResult = error("unter der Standwahl nicht erwartet")

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand = Prepared(UUID.fromString((fields.getValue("identityId") as TypedValue.Text).value))

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            ended += (prepared as Prepared).subject
            return CommandResult(CommandResult.Outcome.APPLIED)
        }
    }

    private class Prepared(val subject: UUID) : PreparedProcessCommand {
        override val outcome = CommandResult.Outcome.APPLIED
    }

    /** Paket `zuvor` mit einem Prozess aus [step] oder ohne Prozess und den Abbrüchen [aborts]. */
    private fun waiting(version: String, step: String, aborts: String): String {
        val trigger = """{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"}"""
        val process = if (step.isEmpty()) "" else """{"id":"zuvor","trigger":$trigger,"steps":[$step]}"""
        return """{"formatVersion":"1","packageId":"zuvor","version":"$version","schemaRefs":["identity"],
            "rules":[],"processes":[$process],"processAborts":[$aborts]}"""
    }

    private fun file(max: Int) = """
        {"formatVersion":"1","packageId":"entzug","version":"$max","schemaRefs":["identity"],
         "rules":[{"ruleId":"gesehen","typeId":"identity",
           "effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
         "processes":[{"id":"entzug",
           "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
           "retryPolicy":{"maxAttempts":"$max"},"timeoutPolicy":{"stepTimeoutSeconds":"30"},
           "steps":[{"stepId":"revoke","type":"APPLY_COMMAND","commandType":"END_ASSIGNMENT",
             "fields":{"identityId":{"op":"attr","source":"resource","name":"${'$'}id"}}}]}]}
    """.trimIndent()

    private companion object {
        val LEASE: Duration = Duration.ofSeconds(30)
        const val TIMER = """{"stepId":"warten","type":"WAIT_FOR_TIMER","durationSeconds":"60"}"""
    }
}
