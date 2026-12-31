package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.WorkResult
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class WorkFailureTest {
    private val clock = Clock { Instant.EPOCH }
    private val port = TenantRun(FrameworkLog(null, clock, "test"), clock, "blf.work.tenant.failed")
    private val tenants = listOf(TenantId("a"), TenantId("b"))
    private val work = "PROCESS_STEP"

    /** @spec SPEC-486 Nr. 5 b) und c) Jede Einheit entscheidet, auch mit demselben Fehler. */
    @Test
    fun `nur gezählte Fehler in allen Mandanten lassen die Arbeit offen`() {
        for (same in listOf(false, true)) for (counted in listOf(tenants, tenants.take(1), tenants.drop(1))) {
            val problem = LinkageError()
            val worker = WorkerErrors()
            assertNull(worker.run(work, { error("VM-Fehler") }) {
                port.all(work, tenants) { id ->
                    val failure = if (same || id == tenants.first()) problem else LinkageError()
                    if (id in counted) WorkFailure.counted<WorkResult> { throw failure } else throw failure
                }
            })
            if (counted == tenants) assertTrue(worker.allowed(work)) else assertFalse(worker.allowed(work))
            assertNull(worker.run(work, { error("VM-Fehler") }) { throw problem })
            assertFalse(worker.allowed(work))
        }
    }

    /** @spec SPEC-486 Nr. 5 c) Eine Verzweigung oder die Meldung nach dem Commit zählt nicht. */
    @Test
    fun `ein innerer Fehler ohne Zählung behält Vorrang vor der Lease des Schritts`() {
        val worker = WorkerErrors()
        assertNull(worker.run(work, { error("VM-Fehler") }) {
            WorkFailure.counted { WorkFailure.uncounted<WorkResult> { throw LinkageError() } }
        })
        assertFalse(worker.allowed(work))
    }
}
