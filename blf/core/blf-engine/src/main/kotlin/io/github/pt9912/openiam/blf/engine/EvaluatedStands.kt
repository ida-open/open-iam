package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuthorizationDenied
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Transaction

/**
 * Die für einen Befehl bisher ausgewerteten Stände (SPEC-123, „Ausgewertete Regeln“): je Auswertung einer Validierung,
 * eines Vorschauattributs und eines Regelschritts ein Eintrag, je Berechtigungsmodell einer ohne Regeln.
 * Die Regelschritte stehen in Schrittfolge vor den Prüfungen desselben Paketstands.
 */
internal class EvaluatedStands(private val decisions: List<AuditEvaluation> = emptyList()) {
    private val validations = mutableListOf<AuditEvaluation>()
    private val preview = mutableListOf<AuditEvaluation>()
    private val models = linkedSetOf<AuditEvaluation>()

    fun validation(evaluation: AuditEvaluation) {
        validations += evaluation
    }

    /** Ein Modellstand zählt einmal, gleiche Einträge verschiedener gescheiterter Attribute zählen einzeln. */
    fun rights(entries: List<AuditEvaluation>, active: ModelStand?) {
        val model = active?.let { AuditEvaluation(it.packageId, it.version, matchedRuleIds = emptyList()) }
        if (model != null && model in entries) {
            models += model
            preview += entries - model
        } else {
            preview += entries
        }
    }

    fun model(stand: ModelStand?) {
        if (stand != null) models += AuditEvaluation(stand.packageId, stand.version, matchedRuleIds = emptyList())
    }

    /** Aufsteigend nach Paket und Version, sonst in der Folge der Auswertung; `null` ohne Auswertung. */
    fun entries(): List<AuditEvaluation>? = (decisions + validations + preview + models)
        .sortedWith(compareBy({ it.packageId }, { it.rulePackageVersion })).takeIf { it.isNotEmpty() }

    /** Der Autorisierungsschritt [step], der das Modell jeder Entscheidung festhält, auch einer verneinten. */
    fun recording(step: AuthorizationStep): AuthorizationStep = object : AuthorizationStep by step {
        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> =
            try {
                step.authorize(tx, caller, questions).onEach { model(it.model) }
            } catch (denied: AuthorizationDenied) {
                model(denied.model)
                throw BlfException(denied.code)
            }
    }
}
