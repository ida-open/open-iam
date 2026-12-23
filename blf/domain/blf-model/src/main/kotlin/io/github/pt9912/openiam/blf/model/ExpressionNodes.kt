package io.github.pt9912.openiam.blf.model

/**
 * Ein `attr`-Knoten eines Ausdrucks. [expressionPath] ist der Weg von der Wurzel zum Knoten (SPEC-124,
 * `originalState`): je Stufe `args[<i>]` ab 0, mit `.` getrennt, leer, wenn der Ausdruck selbst der Knoten ist.
 */
data class AttributeNode(val expressionPath: String, val attr: Expr.Attr)

/** Die `attr`-Knoten in der Reihenfolge der Auswertung, auch gleiche an mehreren Stellen (SPEC-460 Nr. 11). */
fun Expr.attributeNodes(): List<AttributeNode> = nodesBelow("")

private fun Expr.nodesBelow(path: String): List<AttributeNode> = when (this) {
    is Expr.Attr -> listOf(AttributeNode(path, this))
    is Expr.Call -> args.flatMapIndexed { index, argument ->
        argument.nodesBelow(if (path.isEmpty()) "args[$index]" else "$path.args[$index]")
    }
    else -> emptyList()
}
