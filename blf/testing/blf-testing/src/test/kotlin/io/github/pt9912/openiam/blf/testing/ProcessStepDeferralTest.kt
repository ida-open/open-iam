package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.PseudonymConflict
import io.github.pt9912.openiam.blf.testing.ProcessDeferralWorld.State
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Durchläufe eines Prozessschritts, die wegen eines Ausfalls ohne Versuch wiederholt werden, über
 * [ProcessDeferralWorld]: Zähler, Wartezeit, Wirkung nach der Behebung und Signale. Die Instanz erlaubt zwei Versuche.
 */
internal class ProcessStepDeferralTest {
    /** Woran der Durchlauf scheitert. */
    private enum class Way { EVALUATION, PREPARE, APPLY, CONFLICT }

    private fun ProcessDeferralWorld.fail(way: Way, code: ErrorCode = OUTAGE) {
        when (way) {
            Way.EVALUATION -> world.evaluationFailure = BlfException(code)
            Way.PREPARE -> failPrepare = { CommandRejected(code.name) }
            Way.APPLY -> failApply = { CommandRejected(code.name) }
            Way.CONFLICT -> failPrepare = { conflict() }
        }
    }

    private fun ProcessDeferralWorld.heal() {
        world.evaluationFailure = null
        failPrepare = { null }
        failApply = { null }
    }

    private fun conflict() = TransactionFailed(TransactionFailed.Kind.CONFLICT, PseudonymConflict())

    private fun seconds(value: Long) = Duration.ofSeconds(value)

    private fun ProcessDeferralWorld.log(code: ErrorCode, at: Instant) =
        ReceivedSignal.Log(LogLevel.WARN, at, MESSAGE, mapOf(
            "tenant_id" to tenant.value, "correlation_id" to instance.correlationId,
            "instance_id" to instance.instanceId.toString(), "step_id" to "entzug", "code" to code.name,
        ))

    /**
     * Ein Ausfall der Pseudonymisierung aus Auswertung, Vorbereitung, Anwendung und zweitem Konflikt zählt auch über
     * die erlaubten Versuche hinaus keinen; je Durchlauf entstehen ein Zählerstand mit dem Code und ein Logeintrag.
     *
     * @spec SPEC-124
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-684
     * @spec SPEC-128
     */
    @Test
    fun `ein Ausfall der Pseudonymisierung zählt auf keinem Weg einen Versuch`() {
        for (way in Way.entries) {
            val test = ProcessDeferralWorld()
            test.fail(way)
            val expected = mutableListOf<ReceivedSignal>()
            for (run in 1L..5L) {
                expected += ReceivedSignal.Counter(METRIC, 1, mapOf("code" to OUTAGE.name))
                expected += test.log(OUTAGE, at = test.world.clock.now())
                assertEquals(State("entzug", "RUNNING", 0, run, seconds(1L shl run.toInt())), test.run(), "$way $run")
            }
            assertEquals(expected, test.signals(), "$way")
            assertEquals(emptyList<String>(), test.applied, "$way")
        }
    }

    /**
     * Fällt der erste Konflikt der Pseudonymisierung in den letzten erlaubten Durchlauf, endet er als gewöhnlicher und
     * zählt als Versuch.
     *
     * @spec SPEC-237 Nr. 4 · erster Konflikt im letzten Durchlauf
     * @spec SPEC-124
     */
    @Test
    fun `der erste Konflikt im letzten erlaubten Durchlauf zählt als Versuch`() {
        val test = ProcessDeferralWorld(transactionAttempts = 1)
        test.fail(Way.CONFLICT)
        assertEquals(State("entzug", "RUNNING", 1, 0, seconds(2)), test.run())
        assertEquals("FAILED" to 2L, test.run().let { it.status to it.attempts })
        assertEquals(emptyList<ReceivedSignal>(), test.signals())
    }

    /**
     * Die Wartezeit verdoppelt sich mit jedem Durchlauf ab 2 s und bleibt auch nach dem Jitter bei höchstens 300 s, für
     * die Pseudonymisierung wie für die beiden Codes der Policy.
     *
     * @spec SPEC-166
     * @spec SPEC-124
     * @spec SPEC-382 Nr. 7
     * @spec SPEC-454 Nr. 3 c)
     */
    @Test
    fun `die Wartezeit wächst mit den Durchläufen ohne Versuch bis zur Grenze`() {
        val waits = mapOf(
            0.0 to listOf<Long>(2_000, 4_000, 8_000, 16_000, 32_000, 64_000, 128_000, 256_000, 300_000, 300_000),
            0.125 to listOf<Long>(2_250, 4_500, 9_000, 18_000, 36_000, 72_000, 144_000, 288_000, 300_000, 300_000),
            -0.125 to listOf<Long>(1_750, 3_500, 7_000, 14_000, 28_000, 56_000, 112_000, 224_000, 262_500, 262_500),
        )
        for (code in listOf(OUTAGE, ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            for ((jitter, expected) in waits) {
                val test = ProcessDeferralWorld(jitter = jitter)
                test.fail(Way.EVALUATION, code)
                assertEquals(expected.map(Duration::ofMillis), List(expected.size) { test.run().wait }, "$code $jitter")
                assertEquals(
                    List(expected.size) { ReceivedSignal.Counter(METRIC, 1, mapOf("code" to code.name)) },
                    test.signals().filterIsInstance<ReceivedSignal.Counter>(), "$code $jitter",
                )
            }
        }
    }

    /**
     * Nach der Behebung wirkt der Entzug genau einmal unter der `commandId` aller Durchläufe, auch nach mehr
     * Durchläufen als erlaubten Versuchen. Der nächste Schritt beginnt bei 0 und wartet wieder 2 s; ein Aufruf nach dem
     * Ende wirkt nicht.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `nach der Behebung wirkt der Entzug genau einmal`() {
        for (command in listOf("END_ASSIGNMENT", "DELETE_RELATION")) for (way in Way.entries) {
            val what = "$command $way"
            val test = ProcessDeferralWorld(command)
            test.fail(way)
            repeat(5) { test.run() }
            test.heal()
            assertEquals(State("danach", "RUNNING", 0, 0, null), test.run(), what)
            assertEquals(1, test.applied.size, what)
            assertEquals(setOf(test.applied.single()), test.prepared.toSet(), what)

            test.fail(Way.EVALUATION)
            assertEquals(State("danach", "RUNNING", 0, 1, seconds(2)), test.run(), what)
            test.heal()
            assertEquals("COMPLETED" to 0L, test.run().let { it.status to it.deferrals }, what)
            assertEquals(ProcessNext.DONE, test.kernel.advance(test.instance).next, what)
            assertEquals(1 to 1, test.applied.size to test.world.assigned.size, what)
        }
    }

    /**
     * Ein gezählter Versuch setzt den Zähler auf 0, die nächste Reihe ohne Versuch beginnt wieder bei 2 s, und der
     * gezählte Versuch bleibt gezählt.
     *
     * @spec SPEC-124
     */
    @Test
    fun `ein gezählter Versuch beginnt die Durchläufe ohne Versuch neu`() {
        val test = ProcessDeferralWorld(maxAttempts = 3)
        test.fail(Way.PREPARE)
        repeat(2) { test.run() }
        test.failPrepare = { IllegalStateException("aus") }
        assertEquals(State("entzug", "RUNNING", 1, 0, seconds(2)), test.run())
        test.fail(Way.PREPARE)
        assertEquals(State("entzug", "RUNNING", 1, 1, seconds(2)), test.run())
        assertEquals(State("entzug", "RUNNING", 1, 2, seconds(4)), test.run())
        test.failPrepare = { IllegalStateException("aus") }
        assertEquals(State("entzug", "RUNNING", 2, 0, seconds(4)), test.run())
    }

    /**
     * Eine abgelaufene Lease ist ein gezählter Versuch: Die nächste Übernahme beginnt die Durchläufe ohne Versuch neu.
     * Ist das Budget damit erschöpft, endet die Instanz trotz des Ausfalls `FAILED`.
     *
     * @spec SPEC-454 Nr. 3 c)
     * @spec SPEC-124
     * @spec SPEC-457 Nr. 2
     */
    @Test
    fun `ein Absturz zählt als Versuch und beginnt die Durchläufe neu`() {
        fun crashed(maxAttempts: Int) = ProcessDeferralWorld(maxAttempts = maxAttempts).also { test ->
            test.fail(Way.EVALUATION)
            repeat(2) { test.run() }
            assertEquals(1, test.kernel.claim(test.tenant).size)
            assertEquals(1L to 2L, test.state().let { it.attempts to it.deferrals })
            test.world.offset += seconds(LEASE_SECONDS)
        }
        assertEquals(State("entzug", "RUNNING", 1, 1, seconds(2)), crashed(2).run())
        val exhausted = crashed(1)
        assertEquals(ProcessNext.DONE, exhausted.kernel.advance(exhausted.instance).next)
        assertEquals("FAILED" to 0L, exhausted.state().let { it.status to it.deferrals })
    }

    /**
     * Ein gewöhnlicher Fehler, `EVALUATION_ERROR` und jede andere Abweisung zählen als Versuch, führen nach der
     * Höchstzahl nach `FAILED` und melden kein Signal.
     *
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-124
     */
    @Test
    fun `jeder andere Fehler zählt als Versuch`() {
        val failures = listOf(
            IllegalStateException("aus"), BlfException(ErrorCode.EVALUATION_ERROR), CommandRejected("OBJECT_NOT_FOUND"),
            TransactionFailed(TransactionFailed.Kind.UNAVAILABLE),
        )
        for (failure in failures) {
            val test = ProcessDeferralWorld()
            test.failPrepare = { failure }
            assertEquals(State("entzug", "RUNNING", 1, 0, seconds(2)), test.run(), "$failure")
            assertEquals(Triple("FAILED", 2L, 0L), test.run().let { Triple(it.status, it.attempts, it.deferrals) },
                "$failure")
            assertEquals(emptyList<ReceivedSignal>(), test.signals(), "$failure")
        }
    }

    /**
     * Ohne gültige Lease und ohne festgeschriebene Buchung bucht und meldet der Durchlauf nichts.
     *
     * @spec SPEC-124
     * @spec SPEC-455 Nr. 2 b)
     */
    @Test
    fun `ohne Lease und ohne Commit bleibt der Durchlauf ohne Buchung und Signal`() {
        val lost = ProcessDeferralWorld()
        lost.fail(Way.PREPARE)
        lost.afterRollback = {
            lost.world.offset += seconds(LEASE_SECONDS)
            assertEquals(1, lost.world.kernel().claim(lost.tenant).size)
        }
        lost.kernel.advance(lost.instance)
        assertEquals(State("entzug", "RUNNING", 2, 0, seconds(LEASE_SECONDS)), lost.state())
        assertEquals(emptyList<ReceivedSignal>(), lost.signals())

        val broken = ProcessDeferralWorld()
        broken.fail(Way.PREPARE)
        broken.afterRollback = { broken.unavailable = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) }
        broken.kernel.advance(broken.instance)
        assertEquals(1L to 0L, broken.state().let { it.attempts to it.deferrals })
        assertEquals(emptyList<ReceivedSignal>(), broken.signals())
    }

    /**
     * Zwischen dem Fehler des Schritts und seiner Buchung wird die Definition abgebrochen: Die Buchung beendet die
     * Instanz und zählt keinen Durchlauf ohne Versuch, und es entsteht kein Signal.
     *
     * @spec SPEC-124
     * @spec SPEC-455 Nr. 2 b)
     */
    @Test
    fun `ein Abbruch vor der Buchung beendet die Instanz ohne Signal`() {
        val test = ProcessDeferralWorld()
        test.fail(Way.PREPARE)
        test.afterRollback = { test.abortDefinition() }
        assertEquals(ProcessNext.DONE, test.kernel.advance(test.instance).next)
        assertEquals("ABORTED" to 0L, test.state().let { it.status to it.deferrals })
        assertEquals(emptyList<ReceivedSignal>(), test.signals())
    }

    /**
     * Wird der Mandant zwischen dem Fehler des Schritts und seiner Buchung gesperrt, bleibt die Instanz mit ihrer Lease
     * stehen, und es entsteht kein Signal.
     *
     * @spec SPEC-124
     * @spec SPEC-455 Nr. 2 b)
     */
    @Test
    fun `ein gesperrter Mandant lässt den Durchlauf ohne Buchung und Signal`() {
        val test = ProcessDeferralWorld()
        test.fail(Way.PREPARE)
        test.afterRollback = { test.suspendTenant() }
        test.kernel.advance(test.instance)
        assertEquals(State("entzug", "RUNNING", 1, 0, seconds(LEASE_SECONDS)), test.state())
        assertEquals(emptyList<ReceivedSignal>(), test.signals())
    }

    /**
     * Der Abbruch der Definition beendet eine Instanz, die auf die Wiederholung wartet; der Entzug wirkt nicht mehr.
     *
     * @spec SPEC-124
     * @spec SPEC-005 Nr. 4 c)
     */
    @Test
    fun `der Abbruch beendet die wartende Instanz`() {
        val test = ProcessDeferralWorld()
        test.fail(Way.EVALUATION)
        repeat(3) { test.run() }
        test.abortDefinition()
        test.kernel.runDue(BackgroundWork.PROCESS_ABORT, WorkScope.Tenant(test.tenant))
        test.heal()
        assertEquals(ProcessNext.DONE, test.kernel.advance(test.instance).next)
        assertEquals("ABORTED", test.state().status)
        assertEquals(emptyList<String>(), test.applied)
    }

    /**
     * Eine Abweisung mit Ereignis erfasst es in jedem Durchlauf, auch ohne Versuch.
     *
     * @spec SPEC-401 Nr. 3 e)
     */
    @Test
    fun `jeder Durchlauf erfasst das Ereignis seiner Abweisung`() {
        val test = ProcessDeferralWorld()
        val event = AuditEventDraft(
            test.tenant, UUID(0, 1), Actor("system", "process"), "assignment.end",
            ObjectRef("OBJECT", "group", "g", null), test.world.clock.now(), test.instance.correlationId,
            "REJECTED", OUTAGE.name,
        )
        test.failPrepare = { CommandRejected(OUTAGE.name, event) }
        test.world.audited.clear()
        repeat(3) { test.run() }
        assertEquals(List(3) { event }, test.world.audited)
        assertEquals(3L, test.state().deferrals)
    }

    /**
     * Ein Befehl, der mit `POLICY_UNAVAILABLE` abweist, wiederholt den Schritt ohne Versuch, aus der Vorbereitung und
     * aus der Anwendung. Je Durchlauf steht genau sein Ereignis mit den gemeldeten Auswertungen im Audit, bei leerer
     * Liste ohne Auswertung. Grenze: Der Fall reicht die fertige Abweisung ein; einen unbekannten Code bilden die
     * Prozessbefehle in `blf-engine` ab.
     *
     * @spec SPEC-388 Nr. 1 a) `POLICY_UNAVAILABLE` beim Prozess: Wiederholung ohne Versuch
     * @spec SPEC-124
     * @spec SPEC-401 Nr. 3 e)
     */
    @Test
    fun `eine nicht verfügbare Rechteprüfung wiederholt den Schritt ohne Versuch mit ihren Auswertungen`() {
        val model = AuditEvaluation("policy", "1", matchedRuleIds = emptyList())
        for (way in listOf(Way.PREPARE, Way.APPLY)) for (reported in listOf(null, listOf(model))) {
            val test = ProcessDeferralWorld()
            val event = AuditEventDraft(
                test.tenant, UUID(0, 1), Actor("system", "process"), "RELATION_DELETE",
                ObjectRef("OBJECT", "group", "g", null), test.world.clock.now(), test.instance.correlationId,
                "REJECTED", ErrorCode.POLICY_UNAVAILABLE.name, evaluations = reported,
            )
            val rejection = { CommandRejected(ErrorCode.POLICY_UNAVAILABLE.name, event) }
            if (way == Way.PREPARE) test.failPrepare = rejection else test.failApply = rejection
            test.world.audited.clear()
            for (run in 1L..3L) {
                assertEquals(State("entzug", "RUNNING", 0, run, seconds(1L shl run.toInt())), test.run(), "$way $run")
                assertEquals(List(run.toInt()) { event }, test.world.audited, "$way $run")
            }
            assertEquals(emptyList<String>(), test.applied, "$way")
        }
    }

    /**
     * Wirft der Adapter, läuft der Schritt gleich weiter, und der Hintergrundlauf zählt den Durchlauf mit. Ohne
     * Adapter geht der Eintrag mit denselben Feldern an den Logger des JDK.
     *
     * @spec SPEC-455 Nr. 4
     * @spec SPEC-455 Nr. 5
     */
    @Test
    fun `ein fehlender oder scheiternder Adapter hält den Schritt nicht auf`() {
        var called = 0
        val throwing = ProcessDeferralWorld(observability = { signals ->
            object : ObservabilityPort by signals {
                override fun count(name: String, delta: Long, attributes: Map<String, String>) {
                    called++
                    error("aus")
                }

                override fun log(entry: LogEntry) {
                    called++
                    error("aus")
                }
            }
        })
        throwing.fail(Way.APPLY)
        assertEquals(State("entzug", "RUNNING", 0, 1, seconds(2)), throwing.run())
        assertEquals(2, called)
        val due = throwing.kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(throwing.tenant))
        assertEquals(1, due.processed)
        assertEquals(State("entzug", "RUNNING", 0, 2, seconds(4)), throwing.state())
        assertEquals(4, called)

        val lines = mutableListOf<String>()
        val logger = Logger.getLogger("io.github.pt9912.openiam.blf.process.StepDeferralSignals")
        val collector = object : Handler() {
            override fun publish(record: LogRecord) { lines += record.message }
            override fun flush() = Unit
            override fun close() = Unit
        }
        logger.addHandler(collector)
        val bare = ProcessDeferralWorld(observability = { null })
        try {
            bare.fail(Way.APPLY)
            assertEquals(State("entzug", "RUNNING", 0, 1, seconds(2)), bare.run())
        } finally {
            logger.removeHandler(collector)
        }
        val line = lines.single { bare.instance.instanceId.toString() in it }
        assertTrue(line.startsWith(MESSAGE), line)
        for (field in listOf("step_id=entzug", "code=${OUTAGE.name}", "tenant_id=${bare.tenant.value}")) {
            assertTrue(field in line, line)
        }
    }

    private companion object {
        val OUTAGE = ErrorCode.PSEUDONYMIZATION_UNAVAILABLE
        const val METRIC = "blf.process.step.deferred"
        const val MESSAGE = "Prozessschritt wird ohne Versuch wiederholt"
        const val LEASE_SECONDS = 300L
    }
}
