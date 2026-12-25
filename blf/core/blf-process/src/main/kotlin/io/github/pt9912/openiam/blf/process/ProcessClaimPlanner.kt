package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.StepCauseEvaluation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.withoutStand
import java.time.Instant

internal class ProcessClaimPlanner(
    private val definition: (Transaction, ProcessInstance) -> LoadedProcessDefinition,
    private val evaluation: StepCauseEvaluation,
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
        if (current.results.any { it.causes == ResultCauses.Invalid }) {
            return@within ProcessClaimPlan(current, bound, null, exhausted = false, invalidCauses = true)
        }
        val step = bound.definition.step(current.currentStep)
        val waiting = step is Step.WaitForEvent || step is Step.WaitForTimer
        val changes = if (waiting) ProcessWaitingSteps.advance(current, bound.definition, step, now) else null
        val exhausted = !waiting && current.stepAttempts >= (bound.definition.maxAttempts ?: ProcessKernel.MAX_ATTEMPTS)
        if (exhausted && step !is Step.EmitEvent && current.leaseUntil?.let { now >= it } == true) {
            verifyExpiredLease(tx, current, step)
        }
        ProcessClaimPlan(current, bound, changes, exhausted)
    }

    /**
     * Die Leseprobe am Ende des Versuchsbudgets benutzt denselben Stand wie der Schritt.
     * `StepEvaluation` schreibt nach SPEC-457 nichts. Ein `EMIT_EVENT` hat keine Auswertung (SPEC-457 Nr. 1) und keine
     * Leseprobe. Ein Prozessbefehl wird hier nicht ausgeführt. Eine
     * `RejectedRulePackageLoad`, die kein Ladevertrag vermerkt hat, wertet sie wie jede `BlfException` nach dem Code.
     */
    private fun verifyExpiredLease(tx: Transaction, current: ProcessInstance, step: Step) {
        try {
            evaluation.evaluateWithCauses(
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
            ErrorCode.EVALUATION_BASIS_DORMANT, ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, ErrorCode.CAUSES_MISSING,
            ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
        )
    }
}

internal data class ProcessClaimPlan(
    val current: ProcessInstance,
    val loaded: LoadedProcessDefinition,
    val waitChanges: WaitChange?,
    val exhausted: Boolean,
    val invalidCauses: Boolean = false,
) {
    val definition get() = loaded.definition
    val terminal: Boolean get() = exhausted || invalidCauses || waitChanges?.terminal == true
}

internal class ClaimLoadRejected(
    val instance: ProcessInstance, val failure: RejectedRulePackageLoad, val exhausted: Boolean = false,
) : RuntimeException()
