package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.RejectedRevocation
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState

/** Maß zweier Zuordnungen, `ProvisioningTarget.sameGrant`. */
internal typealias GrantEquality = (TargetGrant, TargetGrant) -> Boolean

/**
 * Zielvorgabe allein der Entzüge (SPEC-137 Nr. 11 a)), wenn ein anderer Teil des Auftrags vor dem Aufruf abgewiesen
 * ist: `assignments` nennt allein verlangte Zuordnungen, die das Objekt schon trägt, `state` allein `DISABLED` oder,
 * wenn die Abbildung Löschen zulässt, `DELETED`. Ein Aktivieren und eine neue Zuordnung enthält sie nie (Nr. 11 e)).
 * Sie nennt jedes Feld einzeln; ein Feld, das `TargetObject` dazubekommt, fehlt in ihr, bis diese Stelle es zulässt.
 * Zuordnungen vergleicht sie allein über `same`, das `sameGrant` des Ziels (SPEC-138 Nr. 7). Sie rechnet aus der
 * Vorgabe, die der Aufrufer ihr reicht; die Positivliste greift im Aufrufer vor dem Aufruf
 * (`OrderProcessor.Attempt.permitted`, SPEC-137 Nr. 8).
 */
internal object Revocations {
    private fun sameOrAbsent(a: TargetGrant?, b: TargetGrant?, same: GrantEquality): Boolean =
        if (a == null || b == null) a == b else same(a, b)

    fun goal(
        desired: TargetObject,
        observed: ObservedObject,
        mapping: TargetMapping,
        same: GrantEquality,
    ): TargetObject = TargetObject(
        subjectId = desired.subjectId,
        objectClass = desired.objectClass,
        matchValue = desired.matchValue,
        externalId = desired.externalId,
        state = desired.state?.takeIf {
            it == TargetObjectState.DISABLED || it == TargetObjectState.DELETED && mapping.allowDelete
        },
        assignments = desired.assignments?.filter { wanted -> observed.assignments.any { same(wanted, it) } },
    )

    /**
     * Ein Entzug steht aus: eine getragene Zuordnung, die die Vorgabe nicht verlangt, oder ein anderer Zustand als
     * [goal]. Grenze: `pending` zählt das Entfernen eines Werts aus einem Feld (`ATTRIBUTE`) nicht, [outstanding] zählt
     * es. `goal` trägt keine Felder, ein `apply` mit ihr sendet diesen Entzug nicht; ein Auftrag mit verbotener
     * Zuordnung endet nach einem solchen Wert mit der Rechtegrenze, ohne `apply`. Solange `TargetObject` keine Felder
     * kennt, stimmen beide überein.
     */
    fun pending(goal: TargetObject, observed: ObservedObject): Boolean =
        observed.differences.any { it.kind == DifferenceKind.REVOKE } ||
            goal.state != null && goal.state != observed.state

    /**
     * Die Entzüge, die das Lesen noch in `differences` zeigt und die das Ziel nicht als abgewiesen nennt (SPEC-137 Nr.
     * 11 c) (3)): das Entziehen einer Zuordnung, das Deaktivieren, das Löschen und das Entfernen eines Werts aus einem
     * Feld. Zwei Entzüge sind gleich nach `kind`, `name` und `grant` (Art, `qualifier`, Name der Zuordnung; SPEC-138
     * Nr. 7).
     */
    fun outstanding(
        observed: ObservedObject,
        rejected: List<RejectedRevocation>,
        same: GrantEquality,
    ): List<Difference> =
        observed.differences.filter { difference ->
            revokes(difference) && rejected.none {
                it.kind == difference.kind &&
                    it.name == difference.name &&
                    sameOrAbsent(it.grant, difference.grant, same)
            }
        }

    /**
     * `ATTRIBUTE` ist ein Entzug, wenn ein Wert aus `old` in `new` fehlt (ohne `new`: jeder Wert, `new.orEmpty()` ist
     * leer); allein Hinzufügen ist keiner.
     */
    private fun revokes(difference: Difference): Boolean = when (difference.kind) {
        DifferenceKind.REVOKE, DifferenceKind.DEACTIVATE, DifferenceKind.DELETE -> true
        DifferenceKind.ATTRIBUTE -> difference.old.orEmpty().any { it !in difference.new.orEmpty() }
        DifferenceKind.ASSIGN, DifferenceKind.ACTIVATE -> false
    }
}
