package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

/** Meldung aus finishStepFailure nach dem Commit, der den Versuch zurückgegeben hat. */
internal class ProcessStepDeferralErrorTest {
    /**
     * @spec SPEC-455 Nr. 2 b) und Nr. 4
     * @spec SPEC-124 Aufschub nach Übernahme
     * @spec SPEC-486 Nr. 1 b)
     */
    @Test
    fun `der Entzug wartet auch nach einem Fehler des Meldungsadapters`() {
        for (point in listOf("count", "log")) for (advance in listOf(false, true)) {
            for (problem in listOf(IllegalStateException(), LinkageError(), OutOfMemoryError())) {
                deferred(point, problem, advance)
            }
        }
    }

    /** @spec SPEC-486 Nr. 5 a) und c) Die Lease des zurückgegebenen Versuchs ist beim Melden bereits frei. */
    @Test
    @Timeout(20)
    fun `der Fehler nach der Rückgabe des Versuchs hält die Arbeit an`() {
        for (point in listOf("count", "log")) for (problem in listOf(LinkageError(), OutOfMemoryError())) {
            val signals = WorkerSignals(point, problem)
            val case = ProcessDeferralWorld(observability = { signals })
            case.failApply = { BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) }
            signals.checkStopped(case.kernel, BackgroundWork.PROCESS_STEP, problem)
            assertEquals(ProcessDeferralWorld.State("entzug", "RUNNING", 0, 1, Duration.ofSeconds(2)), case.state())
            assertNull(case.world.instances(case.tenant).single().fields["lease_until"])
            assertEquals(emptyList<String>(), case.applied)
            assertEquals(emptyList<String>(), signals.tenants)
        }
    }

    private fun deferred(point: String, problem: Throwable, advance: Boolean) {
        val signals = WorkerSignals(point, problem)
        val case = ProcessDeferralWorld(observability = { signals })
        case.failApply = { BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) }
        val wait = Duration.ofSeconds(2)
        fun checkWait() {
            val result = case.kernel.advance(case.instance)
            assertEquals(ProcessNext.WAIT to wait, result.next to result.delay)
        }
        fun call() {
            if (advance) checkWait()
            else assertEquals(WorkResult(1, false),
                case.kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(case.tenant)))
        }
        if (problem is Error) assertSame(problem, assertThrows<Error> { call() }) else call()
        checkWait()
        assertEquals(ProcessDeferralWorld.State("entzug", "RUNNING", 0, 1, wait), case.state())
        assertNull(case.world.instances(case.tenant).single().fields["lease_until"])
        assertEquals(emptyList<String>(), case.applied)
        val expected = if (problem is Error && point == "count") listOf("count") else listOf("count", "log")
        assertEquals(expected, signals.reports)
        assertEquals(emptyList<String>(), signals.tenants)
    }
}
