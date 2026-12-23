package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.Rule

/**
 * Die vorbereiteten Lesesichten einer Validierung. [withoutDormant] ist gesetzt, wenn ein Pfad ruhende Kanten erreicht.
 */
internal data class ValidationViews(
    val all: Map<List<String>, ResolvedRelationPath>,
    val withoutDormant: Map<List<String>, ResolvedRelationPath>? = null,
)

internal data class ValidationFindings(
    val rejections: List<RuleRejection>,
    val evaluations: List<AuditEvaluation>,
)

/**
 * Wertet die Validierungen der bestätigten Stände am vorgesehenen Objektbild aus (SPEC-461 Nr. 3 b)). Jede Regel
 * läuft mit dem vorhandenen Ausdrucksbudget; eine Ablehnung in einer der beiden Lesesichten lehnt ab (SPEC-340
 * Nr. 3 d)).
 * Ein Auswertungsfehler behält seinen Fehlercode. Der Abnehmer von [evaluate] erhält auch die bis zum Fehler
 * ausgewerteten Stände für das Audit nach SPEC-123.
 */
internal object ValidationRules {
    fun evaluate(
        stands: List<LoadedStand>, resource: ObjectInstance, uuidAttributes: Set<String>,
        views: (LoadedStand, Rule) -> ValidationViews, onEvaluation: (AuditEvaluation) -> Unit,
    ): ValidationFindings {
        val rejections = mutableListOf<RuleRejection>()
        val evaluations = mutableListOf<AuditEvaluation>()
        for (stand in stands.sortedWith(compareBy({ it.stand.packageId }, { it.stand.version }))) {
            for (rule in stand.rules.sortedBy { it.ruleId }) {
                val effect = rule.effect as? Effect.Reject ?: continue
                if (rule.typeId != resource.typeId) continue
                val rejected = rejected(stand, rule, resource, uuidAttributes, views) { observation ->
                    evaluations += observation
                    onEvaluation(observation)
                }
                if (rejected) {
                    rejections += RuleRejection(stand.stand.packageId, stand.stand.version, rule.ruleId, effect.code)
                }
            }
        }
        return ValidationFindings(rejections.toList(), evaluations.toList())
    }

    private fun rejected(
        stand: LoadedStand, rule: Rule, resource: ObjectInstance, uuidAttributes: Set<String>,
        views: (LoadedStand, Rule) -> ValidationViews, record: (AuditEvaluation) -> Unit,
    ): Boolean {
        val condition = rule.condition
        if (condition == null) {
            record(evaluation(stand, rule, true))
            return true
        }
        val prepared = views(stand, rule)
        val first = evaluateView(stand, rule, condition, resource, prepared.all, uuidAttributes, record)
        val second = prepared.withoutDormant?.let { without ->
            evaluateView(stand, rule, condition, resource, without, uuidAttributes, record)
        }
        return first || second == true
    }

    private fun evaluateView(
        stand: LoadedStand, rule: Rule, condition: Expr, resource: ObjectInstance,
        related: Map<List<String>, ResolvedRelationPath>, uuidAttributes: Set<String>,
        record: (AuditEvaluation) -> Unit,
    ): Boolean {
        var matched = false
        try {
            val value = Evaluator.evaluate(
                condition, resource, related, uuidAttributes, decimalChoices = stand.decimalChoices,
            )
            matched = rejects(value)
            return matched
        } finally {
            record(evaluation(stand, rule, matched))
        }
    }

    private fun rejects(value: ObjectValue?): Boolean = when (value) {
        null -> true
        is TypedValue.Bool -> value.value
        UndeterminedValue -> throw BlfException(ErrorCode.EVALUATION_BASIS_DORMANT)
        else -> throw BlfException(ErrorCode.EVALUATION_ERROR, "Validierung liefert keinen Wahrheitswert")
    }

    private fun evaluation(stand: LoadedStand, rule: Rule, matched: Boolean) = AuditEvaluation(
        stand.stand.packageId, stand.stand.version, matchedRuleIds = if (matched) listOf(rule.ruleId) else emptyList(),
    )
}
