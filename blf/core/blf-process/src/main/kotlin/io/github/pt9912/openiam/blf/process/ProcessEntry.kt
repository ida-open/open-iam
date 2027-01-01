package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.FrameworkLog

/**
 * Eingang der Portaufrufe des Prozesskerns: erst der Zustand des Frameworks (SPEC-428 Nr. 2), dann der
 * Ausführungskontext einer Activity (SPEC-401 Nr. 3 d)), danach die Zulässigkeit der Arbeit.
 */
internal class ProcessEntry(private val unitOfWork: LifecycleUnitOfWork, log: FrameworkLog) {
    private val barrier = ActivityBarrier(log)

    fun work(work: BackgroundWork, scope: WorkScope) {
        unitOfWork.requireReady()
        barrier.check(work.name, scope)
        if (work !in WORK) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")
    }

    fun step(execution: ProcessExecutionRef) {
        unitOfWork.requireReady()
        barrier.check("ProcessStepPort.advance", TransactionScope.Tenant(execution.tenantId))
    }

    private companion object {
        val WORK = setOf(
            BackgroundWork.PROCESS_STEP, BackgroundWork.PROCESS_WAKE, BackgroundWork.PROCESS_ABORT,
            BackgroundWork.PROCESS_CLEANUP,
        )
    }
}
