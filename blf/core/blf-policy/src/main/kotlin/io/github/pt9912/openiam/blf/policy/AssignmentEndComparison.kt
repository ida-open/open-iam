package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.AssignmentState
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import java.time.Instant

/**
 * Beenden einer Zuweisung zu Gunsten (SPEC-386 Nr. 7 b)): Ein Berechtigungsname aus [prohibited] entfällt, wenn es ab
 * `at` einen Zeitpunkt gibt, zu dem ihn eine Zuweisung vorher verleiht und keine nachher. Es zählen allein Zuweisungen,
 * jede für `[validFrom, validTo)`, ohne Ende offen; eine beendete Zuweisung verleiht nachher nichts.
 */
internal object AssignmentEndComparison {
    fun favours(
        at: Instant,
        prohibited: Set<String>,
        before: List<RoleAssignmentCandidate.Assignment>,
        changes: Map<String, AssignmentState>,
    ): Boolean {
        val after = before.mapNotNull { assignment ->
            val changed = changes[assignment.assignmentId] ?: return@mapNotNull assignment
            assignment.takeUnless { changed.ended }?.copy(validFrom = changed.validFrom, validTo = changed.validTo)
        }
        val points = (before + after).flatMap { listOfNotNull(it.validFrom, it.validTo) }.filter { it > at } + at
        return prohibited.any { name ->
            points.any { point -> grants(before, name, point) && !grants(after, name, point) }
        }
    }

    private fun grants(assignments: List<RoleAssignmentCandidate.Assignment>, name: String, at: Instant): Boolean =
        assignments.any { name in it.permissions && !it.validFrom.isAfter(at) && (it.validTo?.isAfter(at) ?: true) }
}
