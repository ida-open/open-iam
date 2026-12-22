package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.model.Expr
import java.util.UUID

/** Identität aus `P` mit ihren Berechtigungen und vorgemerkten Beziehungen; [actorIndex] fehlt ohne Handelnden. */
internal data class MutationSubject(
    val id: UUID,
    val actorIndex: Int?,
    val before: Boolean,
    val after: Boolean,
    val permissions: Set<String>,
    val access: List<RelationRef>,
)

/**
 * Bestimmt bei unbekannten Urhebern die zu vergleichenden Identitäten des Mandanten vom geänderten Objekt aus
 * (SPEC-386 Nr. 3). Zu vergleichen ist eine Identität, die das geänderte Objekt selbst ist, zu der ein Weg einer Regel
 * von diesem Objekt führt, die vorgemerkte Beziehungen oder offene Anfragen trägt, oder für die die übrigen Teile einer
 * Regel ohne Weg von diesem Objekt nicht sicher falsch sind. Ruhende Beziehungen zählen. Jede gelesene Identität zählt
 * zum Aufwand wie eine geprüfte Beziehung.
 */
internal class UnknownCauseSearch(
    private val change: PlannedChange,
    private val before: PolicyReadView,
    private val after: PolicyReadView,
    private val budget: MutationEffort,
) {
    /** Regel, die den geänderten Wert liest, mit ihrem Weg vom geänderten Objekt [node]; leer ist er ohne Weg. */
    private class Reading(val rule: ModelRule, val node: PathNode, val path: List<ModelPathStep>)

    fun subjects(
        rules: List<ModelRule>, subject: (UUID) -> MutationSubject, relevant: (ModelRule, MutationSubject) -> Boolean,
    ): List<MutationSubject> {
        val own = change.objects.mapNotNull { it.before ?: it.after }
            .filter { it.typeId == IDENTITY }.mapTo(mutableSetOf()) { it.id }
        val readings = rules.filter { it.process == null }.flatMap(::readings)
        if (readings.isEmpty()) return own.map(subject)
        val (open, bound) = readings.partition { it.path.isEmpty() }
        val reached = own + bound.flatMap(::reached)
        val openRules = open.map { it.rule }.distinct()
        return identities().map(subject).filter { candidate ->
            candidate.id in reached || candidate.access.isNotEmpty() || openRules.any { relevant(it, candidate) }
        }.toList()
    }

    /** Ein in der Änderung angelegtes oder gelöschtes Objekt zählt nicht als `x` (SPEC-386 Nr. 4 e)). */
    private fun readings(rule: ModelRule): List<Reading> {
        val names = reads(rule)
        return change.objects.flatMap { entry ->
            val old = entry.before ?: return@flatMap emptyList()
            val new = entry.after ?: return@flatMap emptyList()
            val changed = changed(old, new)
            val node = PathNode(old.typeId, old.id)
            val target = rule.target?.takeIf { it.typeId == null || it.typeId == old.typeId }
            listOfNotNull(
                Reading(rule, node, rule.path).takeIf { rule.typeId == old.typeId && names.any { it in changed } },
                target?.takeIf { names.any { it.startsWith(TARGET) && it.removePrefix(TARGET) in changed } }
                    ?.let { Reading(rule, node, it.path) },
            )
        }
    }

    /** Namen, die Bedingung und Zielbedingung von [rule] lesen. */
    private fun reads(rule: ModelRule): Set<String> =
        (names(rule.condition) + names(rule.target?.condition)).toSet()

    private fun names(expression: Expr?): List<String> = when (expression) {
        is Expr.Attr -> listOf(expression.name)
        is Expr.Call -> expression.args.flatMap(::names)
        else -> emptyList()
    }

    private fun changed(old: ObjectInstance, new: ObjectInstance): Set<String> =
        (old.properties.keys + new.properties.keys)
            .filterTo(mutableSetOf()) { old.properties[it] != new.properties[it] }

    private fun reached(reading: Reading): Set<UUID> = listOf(before, after).flatMapTo(mutableSetOf()) { view ->
        ModelPath(view, includeDormant = true) { budget.step() }.ends(reading.node, reading.path, forward = true)
            .filter { it.typeId == IDENTITY }.map { it.id }
    }

    private fun identities(): Sequence<UUID> = sequence {
        var last: UUID? = null
        while (true) {
            val page = after.page(IDENTITY, last, PAGE_SIZE)
            for (identity in page) {
                budget.step()
                yield(identity.id)
            }
            if (page.size < PAGE_SIZE) break
            last = page.last().id
        }
    }

    private companion object {
        const val IDENTITY = "identity"
        const val TARGET = "target."
        const val PAGE_SIZE = 64
    }
}
