package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import java.time.Instant

/** Die Warteschrittplanung benennt ihre möglichen Änderungen, einschließlich des verbrauchten tatsächlichen Ereignisses. */
internal sealed interface WaitChange {
    val terminal: Boolean
    fun fields(): Map<String, RecordValue?>

    class Until(private val deadline: Instant) : WaitChange {
        override val terminal get() = false
        override fun fields() = mapOf("wait_until" to RecordValue.DateTime(deadline), "next_run_at" to RecordValue.DateTime(deadline))
    }

    data object Timeout : WaitChange {
        override val terminal get() = true
        override fun fields() = mapOf("status" to TypedValue.Text(ProcessKernel.FAILED), "wait_until" to null)
    }

    class Consumed(val awaited: List<AwaitedEvent>, val causes: CauseSet) {
        fun fields() = mapOf("awaited" to AwaitedEvent.encode(awaited), "causes" to TypedValue.Text(CauseSetCodec.write(causes)))
    }

    class Move(
        private val following: String, private val deadline: RecordValue.DateTime?, private val now: Instant,
        private val consumed: Consumed? = null,
    ) : WaitChange {
        override val terminal get() = following == ProcessDefinition.END
        override fun fields() = mapOf(
            "status" to TypedValue.Text(if (terminal) ProcessKernel.COMPLETED else ProcessKernel.RUNNING),
            "current_step" to TypedValue.Text(following), "wait_until" to deadline,
            "step_attempts" to TypedValue.Integer(0), "step_deferrals" to TypedValue.Integer(0),
            "next_run_at" to RecordValue.DateTime(now),
        ) + consumed?.fields().orEmpty()
    }
}

/** Wegwechsel erhält ausschließlich die fachlich ermittelten Rückkehrgrenzen und die neue Wechselzahl. */
internal class PathProgress(private val pathChanges: Long, private val branchReturns: List<ProcessInstance.BranchReturn>) {
    fun fields() = mapOf(
        "path_changes" to TypedValue.Integer(pathChanges), "branch_returns" to ProcessInstances.encodeBranchReturns(branchReturns),
    )
}

/** Jede fachlich wirkende Instanzmutation trägt ihre eigene Tx und den autoritativen CAS-Stand. */
internal sealed interface InstanceTransition {
    val tx: Transaction
    val current: ProcessInstance
    fun fields(): Map<String, RecordValue?>

    sealed class Progress(val context: ContinueProcess) : InstanceTransition {
        final override val tx get() = context.tx
        final override val current get() = context.current
    }

    /**
     * Übernahme nach [attemptsBefore] gezählten Versuchen. Trägt [current] noch eine Lease und zählt ihr Versuch,
     * beginnt `stepDeferrals` neu; zählt er nach einer Sperre des Mandanten nicht, bleibt es.
     */
    class Claim(
        context: ContinueProcess, private val leaseUntil: Instant, private val attemptsBefore: Long,
    ) : Progress(context) {
        val taken get() = current.copy(
            stepAttempts = attemptsBefore + 1, leaseVersion = current.leaseVersion + 1,
            nextRunAt = leaseUntil, leaseUntil = leaseUntil,
            stepDeferrals =
                if (current.leaseUntil == null || attemptsBefore < current.stepAttempts) current.stepDeferrals else 0,
        )
        override fun fields() = mapOf(
            "step_attempts" to TypedValue.Integer(taken.stepAttempts),
            "step_deferrals" to TypedValue.Integer(taken.stepDeferrals),
            "lease_version" to TypedValue.Integer(taken.leaseVersion),
            "lease_until" to RecordValue.DateTime(leaseUntil), "next_run_at" to RecordValue.DateTime(leaseUntil),
        )
    }

    class WaitProgress(context: ContinueProcess, private val wait: WaitChange) : Progress(context) {
        override fun fields() = wait.fields()
    }

    class StepProgress(
        context: ContinueProcess, private val following: String, private val results: List<ProcessInstance.StepResult>,
        private val now: Instant, private val path: PathProgress?, private val recorded: List<OriginalStateEntry>,
    ) : Progress(context) {
        init { require(recorded.isEmpty() || current.originalState != null) }
        override fun fields() = mapOf(
            "status" to TypedValue.Text(if (following == ProcessDefinition.END) ProcessKernel.COMPLETED else ProcessKernel.RUNNING),
            "current_step" to TypedValue.Text(following), "results" to ProcessInstances.encodeResults(results),
            "step_attempts" to TypedValue.Integer(0), "step_deferrals" to TypedValue.Integer(0), "lease_until" to null,
            "wait_until" to waitingDeadline(context.definition, following, now), "next_run_at" to RecordValue.DateTime(now),
        ) + path?.fields().orEmpty() + originalState()

        /** Allein ein Schritt mit neuen Einträgen schreibt die Liste, verlängert um sie. */
        private fun originalState() = if (recorded.isEmpty()) emptyMap() else
            mapOf(
                "original_state" to
                    ProcessEvidenceJson.encodeOriginalState(current.originalState.orEmpty() + recorded),
            )
    }

    class EventProgress(
        context: ContinueProcess, private val event: AwaitedEvent, private val resume: Boolean,
        private val wake: DispatchMaintenance.Begin?,
    ) : Progress(context) {
        init { require(wake == null || wake.kind == ProcessDispatch.WAKE) }
        override fun fields(): Map<String, RecordValue?> {
            val awaited = mapOf("awaited" to AwaitedEvent.encode(current.awaited + event))
            return if (resume) awaited + ("next_run_at" to RecordValue.DateTime(event.markedAt)) + wake?.fields().orEmpty() else awaited
        }
    }

    class FailedAttempt(
        private val authority: ProcessAuthority.Package, override val current: ProcessInstance,
        private val attempts: Long, private val deferrals: Long, private val retryAt: Instant,
    ) : InstanceTransition {
        override val tx get() = authority.tx
        init { authority.requireInstance(current) }
        override fun fields() = mapOf(
            "lease_until" to null, "step_attempts" to TypedValue.Integer(attempts),
            "step_deferrals" to TypedValue.Integer(deferrals), "next_run_at" to RecordValue.DateTime(retryAt),
        )
    }

    /** Wiederholung ohne Übernahme (SPEC-124): Status, Schritt, Versuche und Lease bleiben. */
    class DeferredClaim(
        private val authority: ProcessAuthority.Package, override val current: ProcessInstance,
        private val retryAt: Instant,
    ) : InstanceTransition {
        override val tx get() = authority.tx
        init { authority.requireInstance(current) }
        override fun fields() = mapOf(
            "step_deferrals" to TypedValue.Integer(current.stepDeferrals + 1),
            "next_run_at" to RecordValue.DateTime(retryAt),
        )
    }

    /** Ende nach einem gezählten Versuch. */
    class ExpiredBudget(
        private val authority: ProcessAuthority.Package, override val current: ProcessInstance,
    ) : InstanceTransition {
        override val tx get() = authority.tx
        init { authority.requireInstance(current) }
        override fun fields() = mapOf(
            "status" to TypedValue.Text(ProcessKernel.FAILED), "lease_until" to null,
            "step_deferrals" to TypedValue.Integer(0),
        )
    }

    /** Ende ohne Versuchszählung bei einer ungültigen gespeicherten Menge eines Regelresultats (SPEC-457 Nr. 6 e)). */
    class InvalidCauses(
        private val authority: ProcessAuthority.Package, override val current: ProcessInstance,
    ) : InstanceTransition {
        override val tx get() = authority.tx
        init { authority.requireInstance(current) }
        override fun fields() = mapOf(
            "status" to TypedValue.Text(ProcessKernel.FAILED), "lease_until" to null, "wait_until" to null,
        )
    }

    class AbortInstance(val decision: AbortProcess, private val cancel: DispatchMaintenance.Begin?) : InstanceTransition {
        init { require(cancel == null || cancel.kind == ProcessDispatch.CANCEL) }
        override val tx get() = decision.tx
        override val current get() = decision.current
        override fun fields() = mapOf("status" to TypedValue.Text(ProcessKernel.ABORTED), "lease_until" to null, "wait_until" to null) +
            cancel?.fields().orEmpty()
    }

    class AdapterCancellation(
        override val tx: Transaction, override val current: ProcessInstance, private val cancel: DispatchMaintenance.Begin,
    ) : InstanceTransition {
        init { require(current.status == ProcessKernel.ABORTED && cancel.kind == ProcessDispatch.CANCEL) }
        override fun fields() = cancel.fields()
    }
}

/** Dispatcher-Übergaben tragen ausschließlich die vier Versandfelder. */
internal sealed interface DispatchMaintenance {
    fun fields(): Map<String, RecordValue?>

    class Begin private constructor(val kind: String, private val now: Instant) : DispatchMaintenance {
        private val generation = java.util.UUID.randomUUID()
        override fun fields() = mapOf(
            "execution_pending" to TypedValue.Text(kind), "execution_generation" to RecordValue.Uuid(generation),
            "execution_attempts" to TypedValue.Integer(0), "execution_retry_at" to RecordValue.DateTime(now),
        )
        companion object {
            fun of(kind: String, now: Instant): Begin {
                require(kind == ProcessDispatch.WAKE || kind == ProcessDispatch.CANCEL)
                return Begin(kind, now)
            }
        }
    }

    class Claimed(private val attempts: Long, private val dueAt: Instant) : DispatchMaintenance {
        override fun fields() = mapOf("execution_attempts" to TypedValue.Integer(attempts), "execution_retry_at" to RecordValue.DateTime(dueAt))
    }

    data object Acknowledged : DispatchMaintenance {
        override fun fields(): Map<String, RecordValue?> = mapOf(
            "execution_pending" to null, "execution_generation" to null, "execution_attempts" to null, "execution_retry_at" to null,
        )
    }

    class Retry(private val retryAt: Instant) : DispatchMaintenance {
        override fun fields() = mapOf("execution_retry_at" to RecordValue.DateTime(retryAt))
    }
}
