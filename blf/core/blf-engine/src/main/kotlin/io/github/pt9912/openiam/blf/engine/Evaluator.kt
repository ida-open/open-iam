package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import java.util.Locale

/**
 * Auswertung eines typgeprüften Ausdrucks an einem Objekt (SPEC-460): `null` ist ein fehlender Wert (Nr. 10). Jedes
 * Argument wird ausgewertet, ohne Kurzschluss; fehlt eines, fehlt das Ergebnis, außer bei `exists`, `isNull` und
 * `coalesce` (Nr. 10 a) bis c)). Text wird nicht normalisiert, `lower` und `upper` bilden ohne Gebietsschema ab, `trim`
 * entfernt Zeichen mit der Unicode-Eigenschaft `White_Space` an beiden Enden (Nr. 8). `$id` ist die Kennung des Objekts
 * als Text in Kleinschreibung.
 */
object Evaluator {
    fun evaluate(expr: Expr, resource: ObjectInstance): TypedValue? = when (expr) {
        is Expr.Literal -> expr.value
        is Expr.Attr ->
            if (expr.name == Expr.Attr.ID) TypedValue.Text(resource.id.toString())
            else when (val value = resource.properties[expr.name]) {
                null -> null
                is TypedValue -> value
                else -> throw BlfException(ErrorCode.EVALUATION_ERROR, "Attributtyp wird nicht ausgewertet")
            }
        is Expr.Call -> call(expr.op, expr.args.map { evaluate(it, resource) }, expr.args)
    }

    private fun call(op: String, args: List<TypedValue?>, nodes: List<Expr>): TypedValue? = when (op) {
        "isNull" -> TypedValue.Bool(args.single() == null)
        "exists" -> TypedValue.Bool(args.single() != null).also { check(nodes.single() is Expr.Attr) }
        "coalesce" -> args.firstOrNull { it != null }
        else -> if (args.any { it == null }) null else present(op, args.map { it!! })
    }

    private fun present(op: String, args: List<TypedValue>): TypedValue = when (op) {
        "concat" -> TypedValue.Text(args.joinToString("") { text(it) })
        "trim" -> TypedValue.Text(trim(text(args.single())))
        "lower" -> TypedValue.Text(text(args.single()).lowercase(Locale.ROOT))
        "upper" -> TypedValue.Text(text(args.single()).uppercase(Locale.ROOT))
        "and" -> TypedValue.Bool(args.all { bool(it) })
        "or" -> TypedValue.Bool(args.any { bool(it) })
        "not" -> TypedValue.Bool(!bool(args.single()))
        "eq" -> TypedValue.Bool(args[0] == args[1])
        "ne" -> TypedValue.Bool(args[0] != args[1])
        "if" -> if (bool(args[0])) args[1] else args[2]
        else -> error("Operation ohne Typprüfung: $op")
    }

    private fun text(value: TypedValue): String = (value as TypedValue.Text).value

    private fun bool(value: TypedValue): Boolean = (value as TypedValue.Bool).value

    private fun trim(value: String): String {
        var start = 0
        var end = value.length
        while (start < end && isWhiteSpace(value.codePointAt(start)))
            start += Character.charCount(value.codePointAt(start))
        while (end > start && isWhiteSpace(value.codePointBefore(end)))
            end -= Character.charCount(value.codePointBefore(end))
        return value.substring(start, end)
    }

    /** Unicode-Eigenschaft `White_Space` (PropList.txt). */
    private fun isWhiteSpace(codePoint: Int): Boolean =
        codePoint in 0x09..0x0D || codePoint == 0x20 || codePoint == 0x85 || codePoint == 0xA0 || codePoint == 0x1680 ||
            codePoint in 0x2000..0x200A || codePoint == 0x2028 || codePoint == 0x2029 || codePoint == 0x202F ||
            codePoint == 0x205F || codePoint == 0x3000
}
