package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.engine.MutationReadView

private val UNCHANGED = PlannedChange(emptyList(), emptyList())

/**
 * Die Lesesicht, wie Entscheidung und Prüfung auf Vorteile sie lesen: das Bild ohne Änderung. [MutationReadView]
 * verwirft darin Zeilen eines anderen Mandanten, liest hinter ihnen weiter und meldet eine vertragswidrige Antwort als
 * `POLICY_UNAVAILABLE` (SPEC-300 Nr. 5, SPEC-441 Nr. 1 a)).
 *
 * Ein Prüffall liest allein Angaben des Pakets und bleibt als [CaseFormView] erkennbar (SPEC-385 Nr. 4 a)). Die Hülle
 * ist keine `BudgetedPolicyReadView`; die Zeitgrenze setzt der Aufrufer an der gelieferten Sicht.
 */
internal fun PolicyReadView.checked(tenantId: TenantId): PolicyReadView =
    this as? CaseFormView ?: MutationReadView(this, tenantId, UNCHANGED, after = false)
