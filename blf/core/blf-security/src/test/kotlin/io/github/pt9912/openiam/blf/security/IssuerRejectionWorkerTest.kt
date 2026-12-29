package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.security.adapter.driving.IssuerRejectionWorker
import io.github.pt9912.openiam.blf.security.rejection.RejectionLimits
import java.time.Duration
import java.util.concurrent.CountDownLatch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

@Timeout(10)
class IssuerRejectionWorkerTest {
    /**
     * @spec SPEC-533
     * @spec SPEC-534
     * @spec E2E-056 (e) typisierte Werte
     */
    @Test
    fun `Grenzen und Voreinstellungen der Installation`() {
        assertEquals(RejectionLimits(100, Duration.ofHours(1)), RejectionLimits())
        assertEquals(1L, RejectionLimits(1, Duration.ofSeconds(1)).limit)
        assertEquals(Duration.ofNanos(1), RejectionLimits(window = Duration.ofNanos(1)).window)
        for (invalid in listOf(0, -1)) {
            val limit = assertThrows<InitializationFailed> { RejectionLimits(limit = invalid) }
            val window = assertThrows<InitializationFailed> { RejectionLimits(window = Duration.ofSeconds(invalid.toLong())) }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, limit.code)
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, window.code)
            assertEquals("ISSUER_REJECTION_LIMIT", limit.parameter)
            assertEquals("ISSUER_REJECTION_WINDOW", window.parameter)
        }
    }

    /**
     * @spec SPEC-352 Nr. 7 g)
     * @spec SPEC-536
     */
    @Test
    fun `Fehler wartet einen Abstand und Rest läuft sofort weiter bis close`() {
        val calls = mutableListOf<Pair<BackgroundWork, WorkScope>>()
        val pauses = mutableListOf<Pair<Int, Duration>>()
        val idle = CountDownLatch(1)
        val block = CountDownLatch(1)
        val failed = IllegalStateException()
        lateinit var thread: Thread
        val port = BackgroundWorkPort { work, scope ->
            thread = Thread.currentThread()
            calls += work to scope
            if (calls.size == 1) throw failed
            WorkResult(1, calls.size == 2)
        }
        val worker = IssuerRejectionWorker(port) { duration ->
            pauses += calls.size to duration
            if (calls.size >= 3) {
                idle.countDown()
                block.await()
            }
        }
        worker.use {
            it.start()
            idle.await()
        }
        assertFalse(thread.isAlive)
        assertSame(failed, worker.lastFailure)
        assertEquals(List(3) { BackgroundWork.ISSUER_REJECTION_SUMMARY to WorkScope.Installation }, calls)
        assertEquals(listOf(1, 3).map { it to Duration.ofSeconds(60) }, pauses)
    }
}
