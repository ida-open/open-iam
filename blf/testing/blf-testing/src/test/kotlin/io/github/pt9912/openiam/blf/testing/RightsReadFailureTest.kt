package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.testing.RightsReadFailureWorld.Place
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Eine Lesung der Rechteprüfung endet mit Konflikt oder Verbindungsverlust: Der Befehl, die Neuberechnung und der
 * Prozessschritt behandeln sie wie jede gescheiterte Transaktion, nicht als Abweisung der Policy.
 */
internal class RightsReadFailureTest {
    private val conflict = TransactionFailed(TransactionFailed.Kind.CONFLICT)
    private val unavailable = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)

    /**
     * Der Konflikt trifft den ersten Lauf; der zweite schreibt eine Version und ein Audit-Ereignis.
     *
     * @spec SPEC-441 Nr. 2 e) Wiederholung nach einem Konflikt der Rechteprüfung
     */
    @Test
    fun `ein Konflikt der Rechteprüfung wiederholt den Objektbefehl`() {
        for (place in Place.entries) {
            val world = RightsReadFailureWorld()
            var failures = 0
            world.failing = { if (it == place && failures++ == 0) conflict else null }
            assertEquals(2, world.update(), "$place")
            assertTrue(failures > 1, "$place")
            assertEquals(2 to TypedValue.Integer(5), world.part().let { it.version.toInt() to it.properties["wert"] })
            assertEquals(1, world.audit().size, "$place ${world.audit()}")
        }
    }

    /**
     * Ein Konflikt in jedem Lauf endet nach der Höchstzahl der Läufe, ein Verbindungsverlust nach einem; beide
     * schreiben nichts.
     *
     * @spec SPEC-441 Nr. 2 e) Ende nach der letzten Wiederholung und ohne Wiederholung
     */
    @Test
    fun `eine gescheiterte Lesung der Rechteprüfung beendet den Objektbefehl ohne Wirkung`() {
        val runs = mapOf(conflict to ObjectComponent.TRANSACTION_MAX_ATTEMPTS, unavailable to 1)
        for (place in Place.entries) for ((failure, expected) in runs) {
            val world = RightsReadFailureWorld()
            val before = world.snapshot()
            world.failing = { failure.takeIf { _ -> it == place } }
            val rejected = assertThrows<BlfException> { world.update() }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, rejected.code, "$place ${failure.kind}")
            assertEquals(expected, world.reads.count { it == place }, "$place ${failure.kind}")
            assertEquals(before, world.snapshot(), "$place ${failure.kind}")
        }
    }

    /**
     * Der Konflikt trifft den ersten Lauf des Auftrags; der zweite schreibt die Stufe einmal, und der Auftrag zählt
     * allein seine Übernahme.
     *
     * @spec SPEC-004 h) Wiederholung nach einem Konflikt der Rechteprüfung
     */
    @Test
    fun `ein Konflikt des Wächters wiederholt die Neuberechnung ohne weiteren Versuch`() {
        val world = RightsReadFailureWorld().apply { update() }
        var failures = 0
        world.failing = { if (it == Place.GUARD && failures++ == 0) conflict else null }
        assertEquals(JobOutcome.COMPLETED, world.calculate())
        assertTrue(failures > 1)
        assertEquals(2 to TypedValue.Integer(5), world.file().let { it.version.toInt() to it.properties["stufe"] })
        assertEquals(RecalculationStatus.COMPLETED to 1, world.job().let { it.status to it.attempts })
    }

    /**
     * Ein Konflikt in jedem Lauf und ein Verbindungsverlust zählen einen Versuch mit Wartezeit; die Stufe bleibt.
     *
     * @spec SPEC-004 h) gezählter Versuch nach gescheiterter Rechteprüfung
     */
    @Test
    fun `eine gescheiterte Lesung des Wächters zählt einen Versuch der Neuberechnung`() {
        val runs = mapOf(conflict to ObjectComponent.TRANSACTION_MAX_ATTEMPTS, unavailable to 1)
        for ((failure, expected) in runs) {
            val world = RightsReadFailureWorld().apply { update() }
            val before = world.file()
            world.reads.clear()
            world.failing = { failure.takeIf { _ -> it == Place.GUARD } }
            assertEquals(JobOutcome.RETRY, world.calculate(), "${failure.kind}")
            assertEquals(expected, world.reads.count { it == Place.GUARD }, "${failure.kind}")
            assertEquals(before, world.file())
            assertEquals(RecalculationStatus.PENDING to 1, world.job().let { it.status to it.attempts })
            assertTrue(world.job().nextRunAt > world.now, "${world.job()}")
        }
    }

    /**
     * Der Schritt prüft die Rechte beim Vorbereiten. Ein Konflikt im ersten Lauf bleibt ohne gezählten Versuch, und die
     * Wirkung entsteht einmal; ein Konflikt in jedem Lauf und ein Verbindungsverlust zählen einen Versuch mit Wartezeit
     * und keinen Aufschub.
     *
     * @spec SPEC-401 Nr. 3 e) gescheiterte Rechteprüfung im Prozessschritt
     */
    @Test
    fun `der Prozessschritt behandelt die gescheiterte Lesung des Wächters als gescheiterte Transaktion`() {
        val rights = RightsReadFailureWorld()
        fun step() = ProcessDeferralWorld().apply {
            failPrepare = {
                rights.check()
                null
            }
        }
        var failures = 0
        rights.failing = { if (failures++ == 0) conflict else null }
        val once = step()
        assertEquals(ProcessDeferralWorld.State("danach", "RUNNING", 0, 0, null), once.run())
        assertEquals(2 to 1, once.prepared.size to once.applied.size)
        for ((failure, expected) in mapOf(conflict to ProcessKernel.TRANSACTION_MAX_ATTEMPTS, unavailable to 1)) {
            rights.failing = { failure }
            val failed = step()
            assertEquals(ProcessDeferralWorld.State("entzug", "RUNNING", 1, 0, Duration.ofSeconds(2)), failed.run())
            assertEquals(expected to 0, failed.prepared.size to failed.applied.size, "${failure.kind}")
        }
    }
}
