package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.StepCauseEvaluation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.Step
import java.time.Instant

internal class ProcessClaimPlanner(
    private val definition: (Transaction, ProcessInstance) -> LoadedProcessDefinition,
    private val evaluation: StepCauseEvaluation,
) {
    /**
     * Lädt der gebundene Stand oder die Definition nicht, ist die Übernahme nicht möglich ([ClaimDeferral], SPEC-124).
     * Die Planung läuft in einem Vorgang von [LoadRejections]; allein eine vermerkte `RejectedRulePackageLoad` ist eine
     * Ladeabweisung mit Stand (SPEC-041 i)). Jeder andere Fehler verlässt die Planung.
     */
    fun plan(tx: Transaction, current: ProcessInstance, now: Instant): ProcessClaim = LoadRejections.within {
        val bound = try {
            definition(tx, current)
        } catch (failure: BlfException) {
            if (failure.code !in loadFailures) throw failure
            val rejection = (failure as? RejectedRulePackageLoad)?.takeIf(LoadRejections::noted)
            return@within ClaimDeferral(current, failure.code, rejection?.rejectedStand)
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
            else throw ClaimLoadRejected(current, rejection)
        } catch (failure: BlfException) {
            evaluationFailed(failure)
        }
    }

    private fun evaluationFailed(failure: BlfException) {
        if (failure.code !in evaluationFailures) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    private companion object {
        val loadFailures = setOf(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        val evaluationFailures = setOf(
            ErrorCode.EVALUATION_ERROR, ErrorCode.EVALUATION_BUDGET_EXCEEDED, ErrorCode.EVALUATION_TIMEOUT,
            ErrorCode.EVALUATION_BASIS_DORMANT, ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, ErrorCode.CAUSES_MISSING,
            ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
        )
    }
}

/** Was die Übernahme mit einer fälligen Instanz tut; [terminal] beendet sie. */
internal sealed interface ProcessClaim {
    val current: ProcessInstance
    val terminal: Boolean
}

/** Eine Instanz, die ohne Versuch wiederholt wird; [stand] nennt die Ladeabweisung, die ein Ereignis verlangt. */
internal class ClaimDeferral(
    override val current: ProcessInstance, val code: ErrorCode, val stand: RejectedStand?,
) : ProcessClaim {
    override val terminal: Boolean get() = false
}

internal data class ProcessClaimPlan(
    override val current: ProcessInstance,
    val loaded: LoadedProcessDefinition,
    val waitChanges: WaitChange?,
    val exhausted: Boolean,
    val invalidCauses: Boolean = false,
) : ProcessClaim {
    val definition get() = loaded.definition
    override val terminal: Boolean get() = exhausted || invalidCauses || waitChanges?.terminal == true
}

/** Ladeabweisung der Leseprobe am Ende des Versuchsbudgets. */
internal class ClaimLoadRejected(
    val instance: ProcessInstance, val failure: RejectedRulePackageLoad,
) : RuntimeException()
