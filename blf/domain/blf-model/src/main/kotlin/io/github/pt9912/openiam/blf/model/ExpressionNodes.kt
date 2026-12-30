package io.github.pt9912.openiam.blf.model

/** Eine Eingabe des Felds für `originalState` (SPEC-124). */
sealed interface InputNode

data class ResultNode(val stepId: String) : InputNode

/**
 * Ein `attr`-Knoten eines Ausdrucks. [expressionPath] ist der Weg von der Wurzel zum Knoten (SPEC-124,
 * `originalState`): je Stufe `args[<i>]` ab 0, mit `.` getrennt, leer, wenn der Ausdruck selbst der Knoten ist.
 */
data class AttributeNode(val expressionPath: String, val attr: Expr.Attr) : InputNode

/** Die `attr`-Knoten in der Reihenfolge der Auswertung, auch gleiche an mehreren Stellen (SPEC-460 Nr. 11). */
fun Expr.attributeNodes(): List<AttributeNode> = inputNodes().filterIsInstance<AttributeNode>()

/** Die gelesenen Regelschritte, je einmal in der Reihenfolge des ersten Bezugs. */
fun Expr.resultStepIds(): List<String> = inputNodes().filterIsInstance<ResultNode>().map { it.stepId }

/** Je Attributknoten und je Regelschritt eine Eingabe in der Reihenfolge des ersten Auftretens. */
fun Expr.inputNodes(): List<InputNode> = nodesBelow("").distinct()

private fun Expr.nodesBelow(path: String): List<InputNode> = when (this) {
    is Expr.Result -> listOf(ResultNode(stepId))
    is Expr.Attr -> listOf(AttributeNode(path, this))
    is Expr.Call -> args.flatMapIndexed { index, argument ->
        argument.nodesBelow(if (path.isEmpty()) "args[$index]" else "$path.args[$index]")
    }
    else -> emptyList()
}
