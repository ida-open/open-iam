package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.LoadRejections
import java.util.UUID
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Zähler und Logeintrag je Durchlauf eines Auftrags, der ohne Versuch wiederholt wird.
 *
 * @spec SPEC-004 h) Zähler und Logeintrag je Durchlauf ohne Versuch
 * @spec SPEC-1000 Name und Code
 */
internal class RecalculationDeferralSignalsTest : RecalculationFixture() {
    private val counted = mutableListOf<Triple<String, Long, Map<String, String>>>()
    private val logged = mutableListOf<LogEntry>()

    /** Zahl der offenen Transaktionen bei jedem Signal. */
    private val openAt = mutableListOf<Int>()
    private var open = 0
    private var commitFailure: RuntimeException? = null

    /** Läuft einmal vor dem nächsten Lesen des Mandantensatzes, also vor der Buchung eines Fehlers. */
    private var beforeBooking: (() -> Unit)? = null
    private val observed = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            open++
            try {
                return unitOfWork.execute(scope) { tx -> work(tx).also { commitFailure?.let { throw it } } }
            } finally {
                open--
            }
        }
    }

    private inner class Port(private val failure: RuntimeException? = null) : ObservabilityPort {
        override fun currentTraceContext(): TraceContext? = null
        override fun startSpan(span: SpanStart): Span = error("Span")
        override fun record(name: String, value: Double, attributes: Map<String, String>) = Unit
        override fun gauge(name: String, read: () -> List<Sample>): Registration = error("gauge")

        override fun count(name: String, delta: Long, attributes: Map<String, String>) {
            counted += Triple(name, delta, attributes)
            openAt += open
            failure?.let { throw it }
        }

        override fun log(entry: LogEntry) {
            logged += entry
            openAt += open
            failure?.let { throw it }
        }
    }

    private val limiting = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle = object : RightsChangeHandle {}

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck = RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, emptyList())
    }

    /** Der Vermerk des unbestimmt gesetzten Attributs; offene Urheber führt der Speicher nicht. */
    private val blocks = mutableListOf<RecalculationBlock>()
    private val noted = object : RecalculationStore by jobs {
        override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) =
            emptyList<OpenInputCause>()

        override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) =
            blocks.filter { it.objectId == objectId }

        override fun putBlock(tx: Transaction, tenantId: TenantId, block: RecalculationBlock, expectedVersion: Long?) =
            blocks.add(block)
    }

    private fun worker(
        port: ObservabilityPort?, rights: RecalculationRightsSource = noRights, guard: RightsChangeGuard? = null,
        jobStore: RecalculationStore = jobs, maxAttempts: Int = RecalculationRunner.MAX_RECALC_ATTEMPTS,
        counter: CounterStore = SharedCounter,
    ) = RecalculationRunner(
        observed, InMemoryTenants(tenantStates) { beforeBooking?.also { beforeBooking = null }?.invoke() },
        jobStore, objects,
        RuleStands(catalog, ProcessDeclarations(emptyList())), component, clock, counter, rights,
        maxAttempts = maxAttempts, guard = guard, observability = port,
    )

    private fun failing(failure: RuntimeException) = RecalculationRightsSource { _, _ ->
        if (failure is RejectedModelLoad) LoadRejections.model { throw failure } else throw failure
    }

    private val rejectedModel = RejectedModelLoad(
        RejectedStand("berechtigungen", "2", "sha256:" + "a".repeat(64)), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
    )

    private fun assertSignals(job: RecalculationJob, code: String, times: Int = 1) {
        assertEquals(List(times) { Triple("blf.recalculation.deferred", 1L, mapOf("code" to code)) }, counted)
        assertEquals(List(times) { LogLevel.WARN }, logged.map { it.level })
        assertEquals(List(times) {
            mapOf("tenant_id" to "a", "job_id" to job.jobId.toString(), "code" to code)
        }, logged.map { it.fields })
        assertTrue(openAt.isNotEmpty() && openAt.all { it == 0 }, "Signal vor dem Commit")
    }

    private fun clear() {
        counted.clear()
        logged.clear()
        openAt.clear()
    }

    private fun single() = jobsOf(a).single()

    /** @spec SPEC-382 Nr. 7 POLICY_UNAVAILABLE auch bei einem nicht ladbaren Modell */
    @Test
    fun `jeder Durchlauf ohne Versuch zaehlt einmal mit seinem Code`() {
        catalog.activate(a, anzeige)
        create()
        val cases = listOf(
            BlfException(ErrorCode.POLICY_UNAVAILABLE) to "POLICY_UNAVAILABLE",
            BlfException(ErrorCode.POLICY_LIMIT_EXCEEDED) to "POLICY_LIMIT_EXCEEDED",
            rejectedModel to "POLICY_UNAVAILABLE",
        )
        for ((failure, code) in cases) {
            val worker = worker(Port(), failing(failure))
            repeat(2) {
                assertEquals(1, worker.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)).processed)
                assertEquals(RecalculationStatus.PENDING to 0, single().status to single().attempts)
                now = single().nextRunAt
            }
            assertSignals(single(), code, times = 2)
            clear()
        }
    }

    /** @spec SPEC-386 Nr. 9 a) (3) Vermerk und Wiederholung nach POLICY_LIMIT_EXCEEDED in einem Commit */
    @Test
    fun `auch der Durchlauf mit unbestimmt gesetztem Attribut zaehlt`() {
        catalog.activate(a, anzeige)
        val created = create()
        val rights = RecalculationRightsSource { _, _ ->
            RecalculationRights(
                ModelRecalculationRights(
                    ModelStand("modell", "1", 1), mapOf("identity" to setOf("display_name")),
                ),
                emptyMap(),
            )
        }
        val worker = worker(Port(), rights, limiting, noted, counter = AnyMode)
        val job = checkNotNull(worker.claim(a)).single()
        assertEquals(JobOutcome.RETRY, worker.process(job))
        assertEquals(UndeterminedValue, stored(created).properties["display_name"])
        assertEquals(1, blocks.size)
        assertEquals(RecalculationStatus.PENDING to 0, single().status to single().attempts)
        assertSignals(job, "POLICY_LIMIT_EXCEEDED")
    }

    /** @spec SPEC-004 j) Prüfung des letzten Versuchs an einer abgelaufenen Lease */
    @Test
    fun `die Pruefung einer abgelaufenen letzten Lease zaehlt allein mit ihrer Buchung`() {
        catalog.activate(a, anzeige)
        create()
        val taken = checkNotNull(worker(Port(), maxAttempts = 1).claim(a)).single()
        now = checkNotNull(taken.leaseUntil)
        for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            assertEquals(emptyList<RecalculationJob>(),
                worker(Port(), failing(BlfException(code)), maxAttempts = 1).claim(a))
            assertEquals(taken, single())
        }
        assertEquals(0, counted.size + logged.size)
        assertEquals(emptyList<RecalculationJob>(), worker(Port(), failing(rejectedModel), maxAttempts = 1).claim(a))
        assertEquals(RecalculationStatus.PENDING to 0, single().status to single().attempts)
        assertSignals(taken, "POLICY_UNAVAILABLE")
    }

    /** @spec SPEC-1000 allein Durchläufe ohne Versuch */
    @Test
    fun `gezaehlter Versuch, verlorene Lease, ruhender Mandant und gescheiterte Buchung zaehlen nicht`() {
        catalog.activate(a, anzeige)
        create()
        val counting = worker(Port(), failing(BlfException(ErrorCode.EVALUATION_ERROR)))
        assertEquals(JobOutcome.RETRY, counting.process(checkNotNull(counting.claim(a)).single()))
        assertEquals(1, single().attempts)
        now = single().nextRunAt

        fun lost(before: (RecalculationJob) -> Unit): JobOutcome {
            lateinit var job: RecalculationJob
            val rights = RecalculationRightsSource { _, _ ->
                beforeBooking = { before(job) }
                throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            }
            val worker = worker(Port(), rights)
            job = checkNotNull(worker.claim(a)).single()
            return worker.process(job)
        }
        assertEquals(JobOutcome.DISCARDED, lost { taken ->
            state.jobs[a to taken.jobId] = taken.copy(leaseVersion = taken.leaseVersion + 1)
        })
        state.jobs[a to single().jobId] = single().copy(status = RecalculationStatus.PENDING, leaseUntil = null)
        assertEquals(JobOutcome.RESTING, lost { tenantStates[a] = TenantState.SUSPENDED })
        tenantStates[a] = TenantState.ACTIVE
        state.jobs[a to single().jobId] = single().copy(status = RecalculationStatus.PENDING, leaseUntil = null)
        assertEquals(JobOutcome.DISCARDED, lost {
            commitFailure = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        })
        assertEquals(0, counted.size + logged.size)
    }

    /** @spec SPEC-455 Nr. 4 Ausnahme des Adapters ohne Wirkung */
    @Test
    fun `ein werfender Port aendert Ausgang und Buchung nicht`() {
        catalog.activate(a, anzeige)
        create()
        val worker = worker(Port(IllegalStateException("Adapter")), failing(BlfException(ErrorCode.POLICY_UNAVAILABLE)))
        val job = checkNotNull(worker.claim(a)).single()
        assertEquals(JobOutcome.RETRY, worker.process(job))
        assertEquals(RecalculationStatus.PENDING to 0, single().status to single().attempts)
        assertSignals(job, "POLICY_UNAVAILABLE")
    }

    /** @spec SPEC-455 Nr. 5 ohne Port an den Logger des JDK, ohne Zähler */
    @Test
    fun `ohne Port geht der Eintrag an den Logger des JDK`() {
        catalog.activate(a, anzeige)
        create()
        val lines = mutableListOf<String>()
        val logger = Logger.getLogger(RecalculationDeferralSignals::class.java.name)
        val handler = object : Handler() {
            override fun publish(record: LogRecord) { lines += record.message }
            override fun flush() = Unit
            override fun close() = Unit
        }
        val parents = logger.useParentHandlers
        logger.useParentHandlers = false
        logger.addHandler(handler)
        try {
            val worker = worker(null, failing(BlfException(ErrorCode.POLICY_UNAVAILABLE)))
            val job = checkNotNull(worker.claim(a)).single()
            assertEquals(JobOutcome.RETRY, worker.process(job))
            assertEquals(listOf("Neuberechnung wird ohne Versuch wiederholt tenant_id=a job_id=${job.jobId} " +
                "code=POLICY_UNAVAILABLE"), lines)
        } finally {
            logger.removeHandler(handler)
            logger.useParentHandlers = parents
        }
    }

    private object AnyMode : CounterStore by SharedCounter {
        override fun lock(
            tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
        ) = 0L
    }
}
