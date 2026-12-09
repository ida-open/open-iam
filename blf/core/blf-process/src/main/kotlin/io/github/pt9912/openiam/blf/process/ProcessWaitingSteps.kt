package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import java.time.Instant

/** Übergänge ohne Lease, mit Frist und einmaligem Ereignisverbrauch. */
internal object ProcessWaitingSteps {
    fun advance(
        current: ProcessInstance, def: ProcessDefinition, step: Step, now: Instant,
    ): Map<String, RecordValue?> {
        val deadline = current.waitUntil ?: checkNotNull(waitingDeadline(def, step.stepId, now)).value
        val event = (step as? Step.WaitForEvent)?.let { waiting ->
            current.awaited.filter { it.markedAt < deadline && it.matches(waiting) }
                .minWithOrNull(compareBy({ it.occurredAt }, { it.eventId.toString() }))
        }
        return when {
            event != null -> consume(current, def, step as Step.WaitForEvent, event, now)
            now < deadline -> mapOf("wait_until" to RecordValue.DateTime(deadline),
                "next_run_at" to RecordValue.DateTime(deadline))
            step is Step.WaitForTimer -> transition(current, def, step.next ?: def.following(step), now)
            else -> mapOf("status" to TypedValue.Text(ProcessKernel.FAILED), "wait_until" to null)
        }
    }

    private fun consume(
        current: ProcessInstance, def: ProcessDefinition, step: Step.WaitForEvent, event: AwaitedEvent, now: Instant,
    ): Map<String, RecordValue?> {
        val causes = CauseSet.of(current.causes.origins + event.causes.origins,
            current.causes.actors + event.causes.actors, current.causes.unknown || event.causes.unknown)
        return transition(current, def, step.next ?: def.following(step), now) + mapOf(
            "awaited" to AwaitedEvent.encode(current.awaited.map {
                if (it.eventId == event.eventId) it.copy(consumedBy = step.stepId) else it
            }),
            "causes" to TypedValue.Text(CauseSetCodec.write(causes)),
        )
    }

    private fun transition(
        current: ProcessInstance, def: ProcessDefinition, next: String, now: Instant,
    ): Map<String, RecordValue?> {
        val following = settleBranches(def, next, current.matched())
        return mapOf(
            "status" to TypedValue.Text(
                if (following == ProcessDefinition.END) ProcessKernel.COMPLETED else ProcessKernel.RUNNING,
            ),
            "current_step" to TypedValue.Text(following), "wait_until" to waitingDeadline(def, following, now),
            "step_attempts" to TypedValue.Integer(0), "next_run_at" to RecordValue.DateTime(now),
        )
    }

}

/** Folgt `BRANCH`-Schritten ab [from] bis zum ersten anderen Schritt oder `END` (SPEC-462 Nr. 3). */
internal fun settleBranches(definition: ProcessDefinition, from: String, matched: Map<String, Boolean>): String {
    var current = from
    while (current != ProcessDefinition.END) {
        val step = definition.step(current) as? Step.Branch ?: return current
        current = if (matched[step.on] == true) step.then else step.otherwise
    }
    return current
}

internal fun waitingDeadline(definition: ProcessDefinition, stepId: String, now: Instant): RecordValue.DateTime? {
    if (stepId == ProcessDefinition.END) return null
    val seconds = when (val step = definition.step(stepId)) {
        is Step.WaitForEvent -> step.timeoutSeconds
        is Step.WaitForTimer -> step.durationSeconds
        else -> return null
    }
    return RecordValue.DateTime(now.plusSeconds(seconds))
}
