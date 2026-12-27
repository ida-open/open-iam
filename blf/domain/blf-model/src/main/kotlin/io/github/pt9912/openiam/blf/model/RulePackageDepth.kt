package io.github.pt9912.openiam.blf.model

/** Tiefster Ausdruck einer Regel oder eines Prozessschritts. Die Kennungen bestimmen allein dessen Ort. */
data class ExpressionDepth(val depth: Int, val ruleId: String?, val definitionId: String?, val stepId: String?)

/** Je Regel und Befehls-Schritt höchstens eine Überschreitung der eingestellten Tiefe (SPEC-043 e)). */
fun RulePackage.overDepth(limit: Int): List<ExpressionDepth> {
    if (limit == RulePackageReader.MAX_EXPRESSION_DEPTH) return emptyList()
    return buildList {
        for (rule in rules) {
            val value = (rule.effect as? Effect.SetCalculated)?.value
            val depth = listOfNotNull(rule.condition, value).maxOfOrNull(RulePackageReader::depth) ?: continue
            if (depth > limit) add(ExpressionDepth(depth, rule.ruleId, null, null))
        }
        for (process in processes) {
            for (step in process.steps.filterIsInstance<Step.ApplyCommand>()) {
                val depth = step.fields.values.maxOfOrNull(RulePackageReader::depth) ?: continue
                if (depth > limit) add(ExpressionDepth(depth, null, process.id, step.stepId))
            }
        }
    }
}

/** Die kompositionsabhängige Prüfung gilt beim Veröffentlichen. [PackageLoad] hält die absolute Grenze beim Laden. */
fun RulePackage.requireDepth(limit: Int) {
    val first = overDepth(limit).firstOrNull() ?: return
    val rule = first.ruleId
    val path = if (rule != null) "rules.$rule" else "processes.${first.definitionId}.steps.${first.stepId}"
    throw PackageFormatException(path, "tiefer als maxDepth", processDefinition = rule == null)
}
