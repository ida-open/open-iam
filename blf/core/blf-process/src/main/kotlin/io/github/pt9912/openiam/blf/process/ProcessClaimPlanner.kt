package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.withoutStand
import java.time.Instant

internal class ProcessClaimPlanner(
    private val definition: (Transaction, ProcessInstance) -> ProcessDefinition,
    private val evaluation: StepEvaluation,
) {
    /**
     * Die Planung läuft in einem Vorgang von [LoadRejections]; allein eine vermerkte `RejectedRulePackageLoad` ist eine
     * Ladeabweisung der Übernahme ([ClaimLoadRejected], SPEC-041 i)), eine andere verliert ihren Stand.
     */
    fun plan(tx: Transaction, current: ProcessInstance, now: Instant): ProcessClaimPlan = LoadRejections.within {
        val bound = try {
            definition(tx, current)
        } catch (rejection: RejectedRulePackageLoad) {
            if (!LoadRejections.noted(rejection)) throw withoutStand(rejection)
            throw ClaimLoadRejected(current, rejection)
        }
        val step = bound.step(current.currentStep)
        val waiting = step is Step.WaitForEvent || step is Step.WaitForTimer
        val changes = if (waiting) ProcessWaitingSteps.advance(current, bound, step, now) else null
        val exhausted = !waiting && current.stepAttempts >= (bound.maxAttempts ?: ProcessKernel.MAX_ATTEMPTS)
        if (exhausted && current.leaseUntil?.let { now >= it } == true) {
            verifyExpiredLease(tx, current, step)
        }
        ProcessClaimPlan(current, bound, changes, exhausted)
    }

    /**
     * Die Leseprobe am Ende des Versuchsbudgets benutzt denselben Stand wie der Schritt.
     * `StepEvaluation` schreibt nach SPEC-457 nichts. Ein Prozessbefehl wird hier nicht ausgeführt. Eine
     * `RejectedRulePackageLoad`, die kein Ladevertrag vermerkt hat, wertet sie wie jede `BlfException` nach dem Code.
     */
    private fun verifyExpiredLease(tx: Transaction, current: ProcessInstance, step: Step) {
        try {
            evaluation.evaluate(
                tx, current.tenantId, current.stepRef(step.stepId), current.subjectId,
                current.matched(), current.correlationId,
            )
        } catch (rejection: RejectedRulePackageLoad) {
            if (!LoadRejections.noted(rejection)) evaluationFailed(rejection)
            else throw ClaimLoadRejected(current, rejection, exhausted = true)
        } catch (failure: BlfException) {
            evaluationFailed(failure)
        }
    }

    private fun evaluationFailed(failure: BlfException) {
        if (failure.code !in evaluationFailures) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    private companion object {
        val evaluationFailures = setOf(
            ErrorCode.EVALUATION_ERROR, ErrorCode.EVALUATION_BUDGET_EXCEEDED, ErrorCode.EVALUATION_TIMEOUT,
            ErrorCode.EVALUATION_BASIS_DORMANT, ErrorCode.RULE_SNAPSHOT_UNAVAILABLE,
        )
    }
}

internal data class ProcessClaimPlan(
    val current: ProcessInstance,
    val definition: ProcessDefinition,
    val waitChanges: Map<String, RecordValue?>?,
    val exhausted: Boolean,
) {
    val terminal: Boolean get() = exhausted || waitChanges?.get("status") in setOf(
        TypedValue.Text(ProcessKernel.COMPLETED), TypedValue.Text(ProcessKernel.FAILED),
    )
}

internal class ClaimLoadRejected(
    val instance: ProcessInstance, val failure: RejectedRulePackageLoad, val exhausted: Boolean = false,
) : RuntimeException()
