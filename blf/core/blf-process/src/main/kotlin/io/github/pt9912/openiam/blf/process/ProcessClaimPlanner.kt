package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.StepCauseEvaluation
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.Step
import java.time.Duration
import java.time.Instant

internal class ProcessClaimPlanner(
    private val definition: (Transaction, ProcessInstance) -> LoadedProcessDefinition,
    private val evaluation: StepCauseEvaluation,
) {
    /**
     * Lädt der gebundene Stand oder die Definition nicht, ist die Übernahme nicht möglich ([ClaimDeferral], SPEC-124).
     * Die Planung läuft in einem Vorgang von [LoadRejections]; allein eine vermerkte `RejectedRulePackageLoad` ist eine
     * Ladeabweisung mit Stand (SPEC-041 i)). Jeder andere Fehler verlässt die Planung. [locks] sind die Sperren des
     * Mandanten; Übernahme und Höchstzahl gehen von [attemptsBefore] aus.
     */
    fun plan(
        tx: Transaction, current: ProcessInstance, now: Instant, locks: List<TenantLock>,
    ): ProcessClaim = LoadRejections.within {
        val bound = try {
            definition(tx, current)
        } catch (failure: BlfException) {
            if (failure.code !in loadFailures) throw failure
            val rejection = (failure as? RejectedRulePackageLoad)?.takeIf(LoadRejections::noted)
            return@within ClaimDeferral(current, failure.code, rejection?.rejectedStand)
        }
        val attempts = attemptsBefore(current, bound.definition, locks)
        if (current.results.any { it.causes == ResultCauses.Invalid }) {
            return@within ProcessClaimPlan(current, bound, null, exhausted = false, attempts, invalidCauses = true)
        }
        val step = bound.definition.step(current.currentStep)
        val waiting = step is Step.WaitForEvent || step is Step.WaitForTimer
        val changes = if (waiting) ProcessWaitingSteps.advance(current, bound.definition, step, now) else null
        val exhausted = !waiting && attempts >= (bound.definition.maxAttempts ?: ProcessKernel.MAX_ATTEMPTS)
        ProcessClaimPlan(current, bound, changes, exhausted, attempts)
    }

    /** Die Prüfung beginnt erst innerhalb der gewählten Gruppe mit reserviertem Platz. */
    fun verify(tx: Transaction, candidate: ProcessClaimPlan) = LoadRejections.within {
        val step = candidate.definition.step(candidate.current.currentStep)
        if (step !is Step.EmitEvent) verifyExpiredLease(tx, candidate.current, step)
    }

    /**
     * Gezählte Versuche vor der nächsten Übernahme (SPEC-454 Nr. 3 c)): Eine abgelaufene Übernahme zählt nicht, wenn ab
     * ihrem Beginn und vor `leaseUntil` eine Sperre des Mandanten begann.
     */
    private fun attemptsBefore(current: ProcessInstance, definition: ProcessDefinition, locks: List<TenantLock>): Long {
        val until = current.leaseUntil ?: return current.stepAttempts
        val taken = until.minus(definition.stepTimeout())
        return if (locks.any { it.from >= taken && it.from < until }) current.stepAttempts - 1 else current.stepAttempts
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

/** Dauer der Lease eines Schritts (SPEC-454 Nr. 3 c)). */
internal fun ProcessDefinition.stepTimeout(): Duration =
    stepTimeoutSeconds?.let(Duration::ofSeconds) ?: ProcessKernel.STEP_TIMEOUT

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
    val attemptsBefore: Long,
    val invalidCauses: Boolean = false,
) : ProcessClaim {
    fun needsVerification(now: Instant) = exhausted && current.leaseUntil?.let { it <= now } == true
    val counted get() = waitChanges == null && !invalidCauses
    val lastAttempt get() = attemptsBefore + 1 >= (definition.maxAttempts ?: ProcessKernel.MAX_ATTEMPTS)
    val duration get() = if (exhausted) ProcessKernel.STEP_TIMEOUT else definition.stepTimeout()
    val definition get() = loaded.definition
    override val terminal: Boolean get() = exhausted || invalidCauses || waitChanges?.terminal == true
}

/** Ladeabweisung der Leseprobe am Ende des Versuchsbudgets. */
internal class ClaimLoadRejected(
    val instance: ProcessInstance, val failure: RejectedRulePackageLoad,
) : RuntimeException()
