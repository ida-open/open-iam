package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState

/**
 * Zielvorgabe allein der Entzüge (SPEC-137 Nr. 11 a)), wenn ein anderer Teil des Auftrags vor dem Aufruf abgewiesen ist:
 * `assignments` nennt allein verlangte Zuordnungen, die das Objekt schon trägt, `state` allein `DISABLED` oder, wenn die
 * Abbildung Löschen zulässt, `DELETED`. Ein Aktivieren und eine neue Zuordnung enthält sie nie (Nr. 11 e)). Sie nennt
 * jedes Feld einzeln; ein Feld, das `TargetObject` dazubekommt, fehlt in ihr, bis diese Stelle es zulässt.
 * Kopplung: Zuordnungen vergleicht sie nach Gleichheit von `TargetGrant`, wie die Prüfung der Positivliste im Aufrufer.
 */
internal object Revocations {
    fun goal(desired: TargetObject, observed: ObservedObject, mapping: TargetMapping): TargetObject = TargetObject(
        subjectId = desired.subjectId,
        objectClass = desired.objectClass,
        matchValue = desired.matchValue,
        externalId = desired.externalId,
        state = desired.state?.takeIf { it == TargetObjectState.DISABLED || it == TargetObjectState.DELETED && mapping.allowDelete },
        assignments = desired.assignments?.filter { it in observed.assignments },
    )

    /** Ein Entzug steht aus: eine getragene Zuordnung, die die Vorgabe nicht verlangt, oder ein anderer Zustand als [goal]. */
    fun pending(goal: TargetObject, observed: ObservedObject): Boolean =
        observed.differences.any { it.kind == DifferenceKind.REVOKE } || goal.state != null && goal.state != observed.state
}
