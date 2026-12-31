package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.WorkResult
import java.time.Instant
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Der Lauf über die Mandanten A, B und C mit gestelltem Beobachtungs-Adapter und gestellter Uhr. */
class TenantRunTest {
    private val a = TenantId("a")
    private val b = TenantId("b")
    private val c = TenantId("c")

    /** Unsortiert, damit die Folge vom Lauf kommt. */
    private val tenants = listOf(c, a, b)
    private val counted = mutableListOf<Pair<String, Map<String, String>>>()
    private val logged = mutableListOf<LogEntry>()
    private var adapterFailure: Throwable? = null
    private var now = Instant.parse("2026-01-01T00:00:00Z")
    private val run = tenantRun()

    private fun tenantRun() = object : ObservabilityPort {
        override fun startSpan(span: SpanStart): Span = error("nicht erwartet")
        override fun record(name: String, value: Double, attributes: Map<String, String>) = error("nicht erwartet")
        override fun gauge(name: String, read: () -> List<Sample>): Registration = error("nicht erwartet")
        override fun currentTraceContext(): TraceContext? = null

        override fun count(name: String, delta: Long, attributes: Map<String, String>) {
            assertEquals(1, delta)
            counted += name to attributes
            adapterFailure?.let { throw it }
        }

        override fun log(entry: LogEntry) {
            logged += entry
            adapterFailure?.let { throw it }
        }
    }.let { port ->
        val clock = Clock { now }
        TenantRun(FrameworkLog(port, clock, "test"), clock, COUNTER)
    }

    @AfterEach
    fun clearInterrupt() {
        Thread.interrupted()
    }

    /** Läuft über alle Mandanten; [failure] trifft B. Die Liste nennt die begonnenen Mandanten. */
    private fun all(failure: Throwable?, seen: MutableList<TenantId> = mutableListOf()): WorkResult =
        run.all(WORK, tenants) { tenant ->
            seen += tenant
            if (tenant == b) failure?.let { throw it }
            WorkResult(1, tenant == a)
        }

    private fun nothingReported() {
        assertEquals(emptyList<Any>(), counted)
        assertEquals(emptyList<Any>(), logged)
    }

    /**
     * M8: Gleich ob B mit einem Fehlercode oder ohne scheitert, laufen A und C; der Fehler am Ende trägt die Ausnahme
     * des ersten gescheiterten Mandanten und nicht deren Text.
     *
     * @spec SPEC-486 Nr. 1 b)
     * @spec SPEC-486 Nr. 3
     */
    @Test
    fun `scheitert ein Mandant laufen die übrigen und der Aufruf endet mit seiner Ausnahme als Ursache`() {
        for (failure in listOf(BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, SECRET),
            BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, SECRET), BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE),
            IllegalStateException(SECRET))) {
            val seen = mutableListOf<TenantId>()
            val ended = assertThrows<BlfException> { all(failure, seen) }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, ended.code)
            assertSame(failure, ended.cause)
            assertTrue(SECRET !in ended.message.orEmpty())
            assertEquals(listOf(a, b, c), seen)

            val single = assertThrows<BlfException> { run.one(WORK, b) { throw failure } }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, single.code)
            assertSame(failure, single.cause)
        }
        val first = IllegalStateException("erster")
        val ended = assertThrows<BlfException> {
            run.all(WORK, tenants) { throw if (it == a) first else IllegalStateException("späterer") }
        }
        assertSame(first, ended.cause)
    }

    /** @spec SPEC-486 Nr. 1 a) Summe und Rest */
    @Test
    fun `ohne Scheitern summiert der Lauf und meldet nichts`() {
        val seen = mutableListOf<TenantId>()
        assertEquals(WorkResult(3, true), all(null, seen))
        assertEquals(listOf(a, b, c), seen)
        assertEquals(WorkResult(4, false), run.one(WORK, b) { WorkResult(4, false) })
        assertEquals(WorkResult(0, false), run.all(WORK, emptyList()) { error("nicht erwartet") })
        nothingReported()
    }

    /**
     * M8: Ein `VirtualMachineError` und `NOT_INITIALIZED` beenden den Aufruf an B, ohne C und ohne Meldung.
     *
     * @spec SPEC-486 Nr. 1 b) sofort und unverändert
     */
    @Test
    fun `Error und fehlende Bereitschaft verlassen den Aufruf sofort und unverändert`() {
        for (failure in listOf(StackOverflowError(), BlfException(ErrorCode.NOT_INITIALIZED))) {
            val seen = mutableListOf<TenantId>()
            assertSame(failure, assertThrows<Throwable> { all(failure, seen) })
            assertEquals(listOf(a, b), seen)
            assertSame(failure, assertThrows<Throwable> { run.one(WORK, b) { throw failure } })
        }
        nothingReported()
    }

    /** Prüft die Identität des geworfenen Fehlers und liefert die tatsächlich begonnenen Mandanten. */
    private fun failingRun(
        expected: Throwable,
        failures: Map<TenantId, Throwable>,
        interruptAt: TenantId? = null,
    ): List<TenantId> {
        val seen = mutableListOf<TenantId>()
        val thrown = assertThrows<Throwable> {
            run.all(WORK, tenants) { tenant ->
                seen += tenant
                if (tenant == interruptAt) Thread.currentThread().interrupt()
                failures[tenant]?.let { throw it }
                WorkResult(1, false)
            }
        }
        assertSame(expected, thrown)
        return seen
    }

    /**
     * W13a: Vor und nach einer Ausnahme hat der erste gewöhnliche `Error` Vorrang. Nur die Ausnahme zählt
     * und erzeugt eine Warnung für ihren Mandanten.
     *
     * @spec SPEC-486 Nr. 1 a) bis c)
     * @spec SPEC-1011
     */
    @Test
    fun `der erste Error erreicht den Aufrufer nach den übrigen Mandanten und nur die Ausnahme wird gemeldet`() {
        val first = LinkageError()
        val failure = IllegalStateException(SECRET)
        for (failures in listOf(
            mapOf(a to first, b to failure),
            mapOf(a to first, b to failure, c to AssertionError()),
            mapOf(a to failure, b to first),
        )) {
            assertEquals(listOf(a, b, c), failingRun(first, failures))
            assertEquals(listOf(COUNTER to mapOf("work" to WORK)), counted)
            val warning = logged.single()
            assertEquals(LogLevel.WARN, warning.level)
            val tenant = failures.entries.single { it.value === failure }.key
            assertEquals(mapOf("operation" to WORK, "tenant_id" to tenant.value), warning.fields)
            counted.clear()
            logged.clear()
            now = now.plusSeconds(300)
        }
    }

    /**
     * W13b: Der VM-Fehler beendet den Lauf auch nach einem gewöhnlichen `Error`. Im Einzelaufruf gehen beide
     * unverändert durch. Ein weiterer Lauf auf demselben Faden gelingt.
     *
     * @spec SPEC-486 Nr. 1 b)
     */
    @Test
    fun `ein VM-Fehler beendet den Lauf sofort und kein Error bleibt im nächsten Aufruf`() {
        val first = LinkageError()
        val fatal = OutOfMemoryError()
        assertEquals(listOf(a), failingRun(fatal, mapOf(a to fatal)))
        assertEquals(listOf(a, b), failingRun(fatal, mapOf(a to first, b to fatal)))
        assertEquals(WorkResult(3, true), all(null))
        for (failure in listOf(first, fatal)) {
            assertSame(failure, assertThrows<Error> { run.one(WORK, a) { throw failure } })
        }
        assertEquals(listOf(a, b, c), failingRun(first, mapOf(a to first)))
        assertEquals(WorkResult(3, true), all(null))
        nothingReported()
    }

    /**
     * W13c: Fehlende Bereitschaft und Fadenabbruch in B beenden den Lauf trotz des Fehlers in A sofort.
     *
     * @spec SPEC-486 Nr. 1 b)
     */
    @Test
    fun `fehlende Bereitschaft und Abbruch haben Vorrang vor einem früheren Error`() {
        val first = LinkageError()
        val unready = BlfException(ErrorCode.NOT_INITIALIZED)
        assertEquals(listOf(a, b), failingRun(unready, mapOf(a to first, b to unready)))
        val interrupted = InterruptedException()
        assertEquals(listOf(a, b), failingRun(interrupted, mapOf(a to first, b to interrupted)))
        assertTrue(Thread.interrupted())
        val aborted = LinkageError()
        assertEquals(listOf(a, b), failingRun(aborted, mapOf(a to first, b to aborted), interruptAt = b))
        assertTrue(Thread.interrupted())
        nothingReported()
    }

    /** @spec SPEC-486 Nr. 1 b) Mandant, der während des Aufrufs `DELETED` wird, und `TENANT_UNKNOWN` bei `TENANT` */
    @Test
    fun `ein unbekannter Mandant ist im Lauf ausgelassen und im Einzelaufruf ein Fehler des Aufrufs`() {
        val unknown = BlfException(ErrorCode.TENANT_UNKNOWN)
        val seen = mutableListOf<TenantId>()
        assertEquals(WorkResult(2, true), all(unknown, seen))
        assertEquals(listOf(a, b, c), seen)
        assertSame(unknown, assertThrows<BlfException> { run.one(WORK, b) { throw unknown } })
        nothingReported()
    }

    /**
     * M9: Zwei Scheitern innerhalb von 300 s, eines danach und eines mit anderem Code; danach ist B gesund. Ein
     * Scheitern ohne Fehlercode, eine andere Arbeit und ein anderer Mandant haben je ihre eigene Frist.
     *
     * @spec SPEC-486 Nr. 1 c)
     * @spec SPEC-1011
     * @spec SPEC-128
     */
    @Test
    fun `jedes Scheitern zählt und je Arbeit Mandant und Code entsteht in 300 Sekunden ein Eintrag`() {
        val snapshot = BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, SECRET)
        val start = now
        fun failing(failure: Exception) = assertThrows<BlfException> { all(failure) }
        failing(snapshot)
        now = start.plusMillis(299_999)
        failing(snapshot)
        now = start.plusSeconds(300)
        failing(snapshot)
        failing(BlfException(ErrorCode.EVALUATION_ERROR, SECRET))
        all(null)

        fun fields(code: String?, tenant: TenantId = b, work: String = WORK) =
            mapOf("operation" to work, "tenant_id" to tenant.value) + code?.let { mapOf("code" to it) }.orEmpty()
        val codes = List(3) { "RULE_SNAPSHOT_UNAVAILABLE" } + "EVALUATION_ERROR"
        assertEquals(codes.map { COUNTER to mapOf("work" to WORK, "code" to it) }, counted)
        assertEquals(listOf(start, now, now), logged.map { it.timestamp })
        assertEquals(codes.drop(1).map(::fields), logged.map { it.fields })
        assertEquals(setOf(LogLevel.WARN), logged.map { it.level }.toSet())

        counted.clear()
        logged.clear()
        failing(IllegalStateException(SECRET))
        assertThrows<BlfException> { run.one(WORK, a) { throw snapshot } }
        assertThrows<BlfException> { run.one("PROCESS_WAKE", b) { throw snapshot } }
        assertThrows<BlfException> { run.one("PROCESS_WAKE", b) { throw snapshot } }
        assertEquals(COUNTER to mapOf("work" to WORK), counted.first())
        assertEquals(4, counted.size)
        assertEquals(listOf(fields(null), fields(codes[0], a), fields(codes[0], work = "PROCESS_WAKE")),
            logged.map { it.fields })
        assertTrue(logged.none { SECRET in it.toString() } && counted.none { SECRET in it.toString() })
    }

    /**
     * M16: Der Abbruch des Fadens verlässt den Aufruf unverändert, als `InterruptedException` wie als jedes andere
     * Scheitern bei gesetztem Zeichen; das Zeichen steht danach.
     *
     * @spec SPEC-486 Nr. 1 b) Abbruch des aufrufenden Fadens
     */
    @Test
    fun `der Abbruch des Fadens beendet den Lauf ohne Meldung`() {
        val failures = listOf(InterruptedException(), IllegalStateException("beim Herunterfahren"),
            BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE), BlfException(ErrorCode.TENANT_UNKNOWN))
        for (failure in failures) {
            val seen = mutableListOf<TenantId>()
            val abort = { tenant: TenantId ->
                seen += tenant
                if (failure !is InterruptedException) Thread.currentThread().interrupt()
                throw failure
            }
            assertSame(failure, assertThrows<Exception> { run.all(WORK, tenants, abort) })
            assertTrue(Thread.interrupted(), "$failure")
            assertSame(failure, assertThrows<Exception> { run.one(WORK, a, abort) })
            assertTrue(Thread.interrupted(), "$failure")
            assertEquals(listOf(a, a), seen)
        }
        nothingReported()
    }

    /** @spec SPEC-486 Nr. 1 b) Abbruch des aufrufenden Fadens nach gelungener Arbeit */
    @Test
    fun `gelingt ein Mandant bei gesetztem Zeichen beginnt kein weiterer und ein Rest bleibt`() {
        val seen = mutableListOf<TenantId>()
        val result = run.all(WORK, tenants) {
            seen += it
            Thread.currentThread().interrupt()
            WorkResult(2, false)
        }
        assertTrue(Thread.interrupted())
        assertEquals(WorkResult(2, true), result)
        assertEquals(listOf(a), seen)
        nothingReported()
    }

    /**
     * M18: Zähler und Eintrag erreichen den Adapter je einmal, und seine Ausnahme ändert den Lauf nicht; ein `Error`
     * des Zählers verlässt ihn sofort, auch nach einem Fehler in A (W13c).
     *
     * @spec SPEC-455 Nr. 4
     * @spec SPEC-486 Nr. 1 b) Fehler außerhalb der Mandantenarbeit
     */
    @Test
    fun `eine Ausnahme des Beobachtungs-Adapters ändert den Lauf nicht`() {
        val failure = IllegalArgumentException("aus B")
        adapterFailure = IllegalStateException("Adapter")
        val seen = mutableListOf<TenantId>()
        assertSame(failure, assertThrows<BlfException> { all(failure, seen) }.cause)
        assertEquals(listOf(a, b, c), seen)
        assertEquals(1 to 1, counted.size to logged.size)

        val fatal = AssertionError("Adapter").also { adapterFailure = it }
        assertSame(fatal, assertThrows<AssertionError> { all(failure) })
        assertEquals(listOf(a, b), failingRun(fatal, mapOf(a to LinkageError(), b to failure)))
        assertEquals(3 to 1, counted.size to logged.size)
    }

    private companion object {
        const val WORK = "PROCESS_STEP"
        const val COUNTER = "blf.work.tenant.failed"
        const val SECRET = "Inhalt der Ausnahme"
    }
}
