package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.Rule

/**
 * Die vorbereiteten Lesesichten einer Validierung. [withoutDormant] ist gesetzt, wenn ein Pfad ruhende Kanten erreicht.
 */
internal data class ValidationViews(
    val all: Map<List<String>, ResolvedRelationPath>,
    val withoutDormant: Map<List<String>, ResolvedRelationPath>? = null,
    val equality: ProtectedEquality? = null,
)

internal data class ValidationFindings(
    val rejections: List<RuleRejection>,
    val evaluations: List<AuditEvaluation>,
)

/**
 * Wertet die Validierungen der bestätigten Stände am vorgesehenen Objektbild aus (SPEC-461 Nr. 3 b)). Jede Regel
 * läuft je Lesesicht mit dem vorhandenen Ausdrucksbudget; eine Ablehnung in einer der beiden lehnt ab (SPEC-340
 * Nr. 3 d)). Beide Durchläufe sind eine Auswertung und ergeben einen Eintrag, bei einem Fehler ohne Treffer.
 * Ein Auswertungsfehler behält seinen Fehlercode. Der Abnehmer von [evaluate] erhält auch die bis zum Fehler
 * ausgewerteten Stände für das Audit nach SPEC-123.
 */
internal object ValidationRules {
    fun evaluate(
        stands: List<LoadedStand>, resource: ObjectInstance, uuidAttributes: Set<String>,
        views: (LoadedStand, Rule) -> ValidationViews, onEvaluation: (AuditEvaluation) -> Unit,
        limits: EngineLimits = EngineLimits(),
    ): ValidationFindings {
        val rejections = mutableListOf<RuleRejection>()
        val evaluations = mutableListOf<AuditEvaluation>()
        for ((stand, rule) in applicable(stands, resource.typeId)) {
            val rejected = rejected(stand, rule, resource, uuidAttributes, views, limits) { observation ->
                evaluations += observation
                onEvaluation(observation)
            }
            if (rejected) {
                val code = (rule.effect as Effect.Reject).code
                rejections += RuleRejection(stand.stand.packageId, stand.stand.version, rule.ruleId, code)
            }
        }
        return ValidationFindings(rejections.toList(), evaluations.toList())
    }

    /** Die Validierungen für [typeId], aufsteigend nach Paket, Version und Regel. */
    fun applicable(stands: List<LoadedStand>, typeId: String): List<Pair<LoadedStand, Rule>> =
        stands.sortedWith(compareBy({ it.stand.packageId }, { it.stand.version })).flatMap { stand ->
            stand.rules.filter { it.effect is Effect.Reject && it.typeId == typeId }.sortedBy { it.ruleId }
                .map { stand to it }
        }

    private fun rejected(
        stand: LoadedStand, rule: Rule, resource: ObjectInstance, uuidAttributes: Set<String>,
        views: (LoadedStand, Rule) -> ValidationViews, limits: EngineLimits,
        record: (AuditEvaluation) -> Unit,
    ): Boolean {
        val condition = rule.condition
        if (condition == null) {
            record(evaluation(stand, rule, true))
            return true
        }
        val prepared = views(stand, rule)
        var rejected = false
        try {
            rejected = listOfNotNull(prepared.all, prepared.withoutDormant).map { related ->
                rejects(Evaluator.evaluate(
                    condition, resource, related, uuidAttributes, limits.budget(), stand.decimalChoices,
                    prepared.equality,
                ))
            }.any { it }
        } finally {
            record(evaluation(stand, rule, rejected))
        }
        return rejected
    }

    private fun rejects(value: ObjectValue?): Boolean = when (value) {
        null -> true
        is TypedValue.Bool -> value.value
        else -> throw BlfException(ErrorCode.EVALUATION_ERROR, "Validierung liefert keinen Wahrheitswert")
    }

    private fun evaluation(stand: LoadedStand, rule: Rule, matched: Boolean) = AuditEvaluation(
        stand.stand.packageId, stand.stand.version, matchedRuleIds = if (matched) listOf(rule.ruleId) else emptyList(),
    )
}
