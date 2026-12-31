package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.security.adapter.driving.PseudonymizationRunWorker
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultPseudonymizationRuns
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CountDownLatch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

class PurgeGroupsTest {
    private val source = AbgleichWelt()
    private val world = source.welt
    private val a = TenantId("first")
    private val b = TenantId("second")
    private val objects = MemoryObjectStore(null)
    private val steps = mutableListOf<String>()
    private var effect: (TenantId, String, Int) -> Int = { _, _, _ -> 0 }

    private val removal = object : ObjectStore by objects {
        override fun removeForms(
            tx: Transaction, tenantId: TenantId, typeId: String, attributeId: String, keyId: String, limit: Int,
        ): Int {
            check((tx.scope as TransactionScope.Tenant).tenantId == tenantId)
            steps += keyId
            return effect(tenantId, keyId, limit)
        }
    }

    private val worker = PseudonymKeyWork(
        world.unit, world.tenants, world.counters, world.records, emptyList(), GestellteSicht(), world.writer,
        { source.now }, { true }, objects = removal, batchSize = 2,
    )

    private fun group(id: TenantId = a) = worker.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(id))

    /**
     * @spec SPEC-248 PSEUDONYM_REKEY_BATCH_SIZE
     * @spec SPEC-241 Nr. 2 d)
     */
    @Test
    fun `die Vorgabe zählt bis 500 und allein eine leere Gruppe schließt den Lauf ab`() {
        val standard = PseudonymKeyWork(
            world.unit, world.tenants, world.counters, world.records, emptyList(), GestellteSicht(), world.writer,
            { source.now }, { true }, objects = removal,
        )
        val scope = WorkScope.Tenant(a)
        val work = BackgroundWork.PSEUDONYMIZATION_RUN
        source.tenant(a)
        standard.runDue(work, scope)
        for (original in listOf(0, 499, 500, 501)) {
            val key = "mac-$original"
            seed(key = key)
            var remaining = original
            effect = { _, id, limit ->
                assertEquals(key, id)
                assertEquals(500, limit)
                minOf(remaining, limit).also { remaining -= it }
            }
            do {
                val expected = remaining > 0
                assertEquals(WorkResult(1, expected), standard.runDue(work, scope))
            } while (expected)
            val row = source.runs(a).single { it["destroyed_key_id"] == TypedValue.Text(key) }
            assertEquals(TypedValue.Integer(original.toLong()), row["processed"])
            assertEquals(TypedValue.Text("COMPLETED"), row["status"])
        }
    }

    private fun create(tenant: TenantId = a, state: TenantState = TenantState.ACTIVE) {
        source.tenant(tenant, state)
        assertEquals(WorkResult(1, false), group(tenant))
    }

    private fun remove(store: MutableList<String>, key: String, limit: Int): Int {
        var count = 0
        while (count < limit && store.remove(key)) count++
        return count
    }

    private fun seed(tenant: TenantId = a, key: String = "expired", vault: Boolean = false) {
        val fields = mapOf(
            "run_id" to RecordValue.Uuid(UUID.randomUUID()),
            "kind" to TypedValue.Text(if (vault) "REKEY_VAULT" else "PURGE_KEY_FORMS"),
            "type_id" to TypedValue.Text("person"), "attribute_id" to TypedValue.Text("mail"),
            (if (vault) "seal_key_id" else "destroyed_key_id") to TypedValue.Text(key),
            "status" to TypedValue.Text("PENDING"), "processed" to TypedValue.Integer(0),
            "started_at" to RecordValue.DateTime(source.now),
            "next_run_at" to RecordValue.DateTime(if (vault) source.now.plusSeconds(60) else source.now),
            "attempts" to TypedValue.Integer(0), "lease_version" to TypedValue.Integer(0),
            "causes" to TypedValue.Text("{}"),
        )
        world.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            world.records.insert(tx, tenant, "blf_pseudonymization_run", Record(fields))
        }
    }

    /** @spec SPEC-241 Nr. 2 c), d) */
    @Test
    fun `der Fortschritt zählt Formen bis zur leeren Gruppe`() {
        create()
        val current = mutableListOf("mac-1", "mac-1", "mac-2", "mac-1")
        val prior = mutableListOf("mac-1", "mac-2", "mac-1")
        effect = { _, key, limit ->
            val first = remove(current, key, limit)
            first + remove(prior, key, limit - first)
        }
        seed(key = "mac-1")
        for (n in listOf(2L, 4L, 5L, 5L)) {
            assertEquals(WorkResult(1, steps.size < 3), group())
            val fields = source.runs(a).single()
            assertEquals(TypedValue.Integer(n), fields["processed"])
            assertNull(fields["total"])
        }
        assertEquals(TypedValue.Text("COMPLETED"), source.runs(a).single()["status"])
        assertEquals(listOf("mac-2"), current)
        assertEquals(listOf("mac-2"), prior)
        assertEquals(WorkResult(0, false), group())
        val audit = world.records(TransactionScope.Tenant(a)).map { it.event.draft }
        assertEquals(listOf(0L, 5L), audit.map { it.pseudonymizationRun?.processed })
        assertTrue(audit.all { it.pseudonymizationRun?.total == null && it.action == "PSEUDONYMIZATION_RUN" })
        seed(key = "mac-2")
        assertEquals(WorkResult(1, true), group())
        assertEquals(WorkResult(1, false), group())
        assertTrue(current.isEmpty() && prior.isEmpty())
        val next = source.runs(a).single { it["destroyed_key_id"] == TypedValue.Text("mac-2") }
        assertEquals(TypedValue.Integer(2L), next["processed"])
        assertEquals(TypedValue.Text("COMPLETED"), next["status"])
    }

    /**
     * @spec SPEC-241 Nr. 2 a), d)
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `zwei Schlüssel bleiben getrennt, der erst später fällige Tresorlauf ist kein Rest`() {
        create()
        seed(key = "one")
        seed(key = "two")
        seed(key = "later", vault = true)
        assertEquals(WorkResult(1, true), group())
        assertEquals(1, steps.size)
        assertEquals(WorkResult(1, false), group())
        assertEquals(setOf("one", "two"), steps.toSet())
        assertEquals(WorkResult(0, false), group())
        val dormant = source.runs(a).single { it["kind"] == TypedValue.Text("REKEY_VAULT") }
        assertEquals(TypedValue.Integer(0), dormant["attempts"])
        assertEquals(TypedValue.Text("PENDING"), dormant["status"])
        assertEquals(4, source.events(a).size)
    }

    /**
     * @spec SPEC-241 Nr. 2 c)
     * @spec SPEC-213
     * @spec SPEC-004 e)
     */
    @Test
    fun `nach einem Leaseablauf bestimmt der letzte Datenhaltungsfehler den Code im Ereignis`() {
        exhausted("PERSISTENCE_UNAVAILABLE", lease, unavailable)
    }

    /**
     * @spec SPEC-241 Nr. 2 c)
     * @spec SPEC-213
     * @spec SPEC-004 e)
     */
    @Test
    fun `bei Leaseablauf des letzten Versuchs fehlt der frühere Fehlercode`() {
        exhausted("RECALCULATION_ATTEMPTS_EXHAUSTED", unavailable, lease)
    }

    /**
     * @spec SPEC-241 Nr. 2 c)
     * @spec SPEC-213
     */
    @Test
    fun `wiederholte Datenhaltungsfehler führen allein ihren Code ins Ereignis`() {
        exhausted("PERSISTENCE_UNAVAILABLE", unavailable, unavailable)
    }

    /**
     * @spec SPEC-241 Nr. 2 c)
     * @spec SPEC-213
     * @spec SPEC-004 e)
     * @spec SPEC-486 Nr. 5 b) Teil Wiederaufnahme nach Leaseablauf
     */
    @Test
    fun `durchgehend abgelaufene Leases erschöpfen die Versuche ohne Fehlercode`() {
        exhausted("RECALCULATION_ATTEMPTS_EXHAUSTED", lease, lease)
    }

    private val lease = AssertionError("Abbruch")
    private val unavailable = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE, IllegalStateException("geheim"))

    private fun exhausted(code: String, first: Throwable, last: Throwable) {
        create()
        seed()
        var attempt = 0
        effect = { _, _, _ -> throw if (++attempt == 8) last else first }
        repeat(7) {
            if (first === lease) assertSame(lease, assertThrows<AssertionError> { group() })
            else assertEquals(WorkResult(if (attempt == 0) 1 else 2, false), group())
            assertEquals(WorkResult(0, false), group())
            source.now = source.now.plusSeconds(301)
        }
        if (last === lease) {
            assertSame(lease, assertThrows<AssertionError> { group() })
            source.now = source.now.plusSeconds(301)
        }
        assertEquals(WorkResult(2, false), group())
        assertEquals(TypedValue.Text("QUARANTINED"), source.runs(a).single()["status"])
        val events = world.records(TransactionScope.Tenant(a)).map { it.event.draft }
        assertEquals(listOf("EXECUTED", "QUARANTINED"), events.map { it.outcome })
        assertEquals(code, events.last().reasonCode)
        assertEquals(8, attempt)
    }

    /**
     * @spec SPEC-486 Nr. 1 b)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `ein Fehler lässt den übrigen Mandanten und die übrigen Gruppen des ersten unberührt fällig`() {
        create()
        create(b)
        seed()
        seed(key = "other")
        seed(b, "second")
        val problem = AssertionError("Abbruch")
        effect = { id, _, _ -> if (id == a) throw problem else 0 }
        assertSame(problem, assertThrows<AssertionError> { all() })
        assertEquals(2, steps.size)
        assertEquals("second", steps.last())
        assertEquals(TypedValue.Text("COMPLETED"), source.runs(b).single()["status"])
        assertEquals(listOf(0L, 1L), source.runs(a).map { (it["attempts"] as TypedValue.Integer).value }.sorted())
        effect = { _, _, _ -> 0 }
        assertEquals(WorkResult(1, false), all())
    }

    /** @spec SPEC-486 Nr. 1 b) */
    @Test
    fun `ein VM-Fehler beendet den Aufruf sofort`() {
        create()
        create(b)
        seed()
        seed(b)
        val problem = OutOfMemoryError("Probe")
        effect = { _, _, _ -> throw problem }
        assertSame(problem, assertThrows<OutOfMemoryError> { all() })
        assertEquals(1, steps.size)
        assertEquals(TypedValue.Integer(0), source.runs(b).single()["attempts"])
    }

    /**
     * @spec SPEC-486 Nr. 1 b)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `TENANT übernimmt nach Unterbrechung im Abgleich keine Gruppe`() {
        interruptedReconciliation(WorkScope.Tenant(a))
    }

    /**
     * @spec SPEC-486 Nr. 1 b)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `ALL_TENANTS übernimmt nach Unterbrechung im Abgleich keine Gruppe`() {
        interruptedReconciliation(WorkScope.AllTenants)
    }

    private fun interruptedReconciliation(scope: WorkScope) {
        source.tenant(a)
        seed()
        val provider = object : PseudonymKeyProvider by GestellteSicht() {
            override fun keys(tenantId: TenantId): List<PseudonymKeyState> = throw InterruptedException()
        }
        val port = PseudonymKeyWork(
            world.unit, world.tenants, world.counters, world.records, emptyList(), provider, world.writer,
            { source.now }, { true }, objects = removal,
        )
        val before = source.runs(a)
        val result = try {
            port.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope)
        } finally {
            assertTrue(Thread.interrupted())
        }
        assertEquals(before, source.runs(a))
        assertTrue(steps.isEmpty())
        assertTrue(source.events(a).isEmpty())
        assertEquals(WorkResult(1, true), result)
        assertEquals(WorkResult(1, false), port.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope))
        assertEquals(listOf("expired"), steps)
    }

    /**
     * @spec SPEC-004 d)
     * @spec SPEC-241 Nr. 2 a)
     * @spec SPEC-484 Nr. 3
     * @spec SPEC-213
     */
    @Test
    fun `nach Transaktionsfehler bleibt der Lauf bis zur nächsten Fälligkeit in PENDING`() {
        pendingDuringBackoff(TransactionFailed(TransactionFailed.Kind.UNAVAILABLE))
    }

    /**
     * @spec SPEC-004 d)
     * @spec SPEC-241 Nr. 2 a)
     * @spec SPEC-484 Nr. 3
     * @spec SPEC-213
     */
    @Test
    fun `nach PERSISTENCE_UNAVAILABLE bleibt der Lauf bis zur nächsten Fälligkeit in PENDING`() {
        pendingDuringBackoff(BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE))
    }

    private fun pendingDuringBackoff(failure: RuntimeException) {
        create()
        val createdAt = source.now
        seed()
        effect = { _, _, _ -> throw failure }
        assertEquals(WorkResult(1, false), group())
        val clock = Clock { source.now }
        val port = DefaultPseudonymizationRuns(
            world.unit, PermissionAuthorization(setOf(a)), world.counters, world.writer, clock,
            DefaultCommandLedger(MemoryCommandStore(null), clock), world.records, { true }, CorrelationIdForm("128"),
        )
        val user = SecurityContext(
            "operator", "USER", "issuer", a.value, null, setOf("pseudonymization.run.read"), source.now, "corr",
        )
        val run = port.list(user, null, null).items.single()
        assertEquals(PseudonymizationRunStatus.PENDING, run.status)
        assertEquals(run, port.read(user, run.runId))
        val row = source.runs(a).single()
        assertEquals(TypedValue.Integer(1), row["attempts"])
        assertNull(row["lease_until"])
        val due = (row.getValue("next_run_at") as RecordValue.DateTime).value
        assertTrue(due > source.now)
        source.now = due.minusNanos(1)
        assertEquals(WorkResult(0, false), group())
        assertEquals(run, port.read(user, run.runId))
        source.now = due
        effect = { _, _, _ -> 0 }
        assertEquals(WorkResult(1, false), group())
        val completed = port.read(user, run.runId)
        assertEquals(PseudonymizationRunStatus.COMPLETED, completed.status)
        assertEquals(createdAt, completed.startedAt)
    }

    /**
     * @spec SPEC-486 Nr. 1 b) und Nr. 5 c)
     * @spec SPEC-236 Nr. 4
     */
    @Test
    @Timeout(20)
    fun `Abbruch im zweiten Mandanten hat Vorrang auch bei Fehlern auf beiden Seiten der Übernahme`() {
        for (leasedFirst in listOf(false, true)) for (interrupt in listOf(false, true)) {
            PurgeGroupsTest().mixed(leasedFirst, interrupt)
            if (!interrupt) PurgeGroupsTest().mixed(leasedFirst, false, threaded = true)
        }
    }

    private fun mixed(leasedFirst: Boolean, interrupt: Boolean, threaded: Boolean = false) {
        val c = TenantId("third")
        val tenants = listOf(a, b, c)
        tenants.forEach { source.tenant(it); seed(it, it.value) }
        val before = tenants.associateWith { source.runs(it) }
        val errors = mapOf(a to LinkageError(), b to LinkageError())
        val leased = if (leasedFirst) a else b
        val unleased = if (leasedFirst) b else a
        val reconciled = mutableListOf<TenantId>()
        fun fail(id: TenantId): Nothing {
            if (id == b && interrupt) Thread.currentThread().interrupt()
            throw errors.getValue(id)
        }
        val provider = object : PseudonymKeyProvider by GestellteSicht() {
            override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
                reconciled += tenantId
                if (tenantId == unleased) fail(tenantId)
                return emptyList()
            }
        }
        effect = { id, _, _ -> if (id == leased) fail(id) else 0 }
        val signals = WorkerSignals()
        val port = PseudonymKeyWork(
            world.unit, world.tenants, world.counters, world.records, emptyList(), provider, world.writer,
            { source.now }, { true }, objects = removal, observability = signals,
        )
        if (threaded) {
            signals.checkStopped(port, BackgroundWork.PSEUDONYMIZATION_RUN, errors.getValue(a))
        } else try {
            val thrown = assertThrows<Error> { port.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.AllTenants) }
            assertSame(errors.getValue(if (interrupt) b else a), thrown)
            assertEquals(interrupt, Thread.currentThread().isInterrupted)
        } finally {
            Thread.interrupted()
        }
        assertTrue(signals.tenants.isEmpty())
        assertEquals(if (interrupt) listOf(a, b) else tenants, reconciled)
        assertEquals(if (interrupt) listOf(leased.value) else listOf(leased.value, c.value), steps)
        assertEquals(before.getValue(unleased), source.runs(unleased))
        val claimed = source.runs(leased).single()
        assertEquals(TypedValue.Text("RUNNING"), claimed["status"])
        assertEquals(TypedValue.Integer(1), claimed["attempts"])
        assertEquals(TypedValue.Integer(0), claimed["processed"])
        assertTrue((claimed["lease_until"] as RecordValue.DateTime).value > source.now)
        if (interrupt) assertEquals(before.getValue(c), source.runs(c))
        else assertEquals(TypedValue.Text("COMPLETED"), source.runs(c).single()["status"])
    }

    /** @spec SPEC-486 Nr. 5 b) Die Wiederholung am Worker reicht bis zur Quarantäne. */
    @Test
    @Timeout(20)
    fun `der Worker schöpft nur die Versuche der übernommenen Gruppe aus`() {
        source.tenant(a)
        seed()
        val finished = CountDownLatch(1)
        val signals = WorkerSignals(stopped = finished)
        effect = { _, _, _ -> throw LinkageError() }
        val port = BackgroundWorkPort { type, scope ->
            try {
                worker.runDue(type, scope).also { finished.countDown() }
            } catch (problem: LinkageError) {
                source.now = source.now.plusSeconds(301)
                throw problem
            }
        }
        PseudonymizationRunWorker(port, Duration.ofMillis(15)).use {
            signals.bind(it.errors)
            it.start()
            finished.await()
            assertTrue(signals.values().isEmpty())
        }
        assertEquals(8, signals.lines.size)
        assertEquals(8, steps.size)
        assertEquals(TypedValue.Text("QUARANTINED"), source.runs(a).single()["status"])
    }

    /** @spec SPEC-486 Nr. 5 c) Der Fehler im Lesen vor oder nach der Gruppe hat keine eigene Lease. */
    @Test
    @Timeout(20)
    fun `Übernahme und Restprüfung gehören nicht zur Gruppe unter Lease`() {
        for (after in listOf(false, true)) PurgeGroupsTest().outside(after)
    }

    private fun outside(after: Boolean) {
        source.tenant(a)
        seed()
        var calls = 0
        val error = LinkageError()
        val unit = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (scope == TransactionScope.Tenant(a) && ++calls == (if (after) 4 else 2)) throw error
                return world.unit.execute(scope, work)
            }
        }
        val port = PseudonymKeyWork(
            unit, world.tenants, world.counters, world.records, emptyList(), GestellteSicht(), world.writer,
            { source.now }, { true }, objects = removal,
        )
        WorkerSignals().checkStopped(port, BackgroundWork.PSEUDONYMIZATION_RUN, error)
        val status = if (after) "COMPLETED" else "PENDING"
        assertEquals(TypedValue.Text(status), source.runs(a).single()["status"])
        assertEquals(if (after) listOf("expired") else emptyList(), steps)
    }

    private fun all() = worker.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.AllTenants)
}
