package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.util.Locale

/**
 * Auswertung eines typgeprüften Ausdrucks an einem Objekt (SPEC-460): `null` ist ein fehlender Wert (Nr. 10). Jedes
 * Argument wird ausgewertet, ohne Kurzschluss; fehlt eines, fehlt das Ergebnis, außer bei `exists`, `isNull` und
 * `coalesce` (Nr. 10 a) bis c)). Text wird nicht normalisiert, `lower` und `upper` bilden ohne Gebietsschema ab, `trim`
 * entfernt Zeichen mit der Unicode-Eigenschaft `White_Space` an beiden Enden (Nr. 8). `$id` ist die Kennung des Objekts
 * als Text in Kleinschreibung.
 */
object Evaluator {
    fun evaluate(expr: Expr, resource: ObjectInstance): TypedValue? = evaluate(expr, resource, emptyMap())

    internal fun evaluate(
        expr: Expr,
        resource: ObjectInstance,
        related: Map<List<String>, ResolvedRelationPath>,
        uuidAttributes: Set<String> = emptySet(),
        budget: ExpressionBudget = ExpressionBudget(),
    ): TypedValue? {
        budget.input(resource, uuidAttributes)
        return evaluate(expr, Input(resource, related, uuidAttributes, budget), 1).value
    }

    private class Input(
        val resource: ObjectInstance,
        val related: Map<List<String>, ResolvedRelationPath>,
        val uuidAttributes: Set<String>,
        val budget: ExpressionBudget,
    )

    private class Evaluated(val value: TypedValue?, val uuid: Boolean = false)

    private fun evaluate(expr: Expr, input: Input, depth: Int): Evaluated {
        input.budget.step(depth + ((expr as? Expr.Attr)?.path?.size ?: 0))
        val result = when (expr) {
            is Expr.Literal -> Evaluated(expr.value, expr.type == AttributeType.UUID)
            is Expr.Attr -> readAttribute(expr, input)
            is Expr.Call -> {
                val args = expr.args.map { evaluate(it, input, depth + 1) }
                evaluatedCall(expr, args)
            }
        }
        input.budget.value(result.value, result.uuid)
        return result
    }

    private fun readAttribute(expr: Expr.Attr, input: Input): Evaluated {
        if (expr.path.isEmpty()) return readFrom(expr.name, input.resource, input.uuidAttributes, input.budget)
        val path = input.related[expr.path]
            ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED, "Vorbereiteter Relationspfad fehlt")
        input.budget.inputBytes(path.inputBytes)
        path.failure?.let { throw it }
        val target = path.target ?: return Evaluated(null)
        return readFrom(expr.name, target, path.uuidAttributes, input.budget)
    }

    private fun readFrom(
        name: String, resource: ObjectInstance, uuidAttributes: Set<String>, budget: ExpressionBudget,
    ): Evaluated {
        budget.step()
        if (name == Expr.Attr.ID) return Evaluated(TypedValue.Text(resource.id.toString()), uuid = true)
        return when (val value = resource.properties[name]) {
            null -> Evaluated(null)
            is TypedValue -> Evaluated(value, name in uuidAttributes)
            else -> throw BlfException(ErrorCode.EVALUATION_ERROR, "Attributtyp wird nicht ausgewertet")
        }
    }

    private fun evaluatedCall(expr: Expr.Call, args: List<Evaluated>): Evaluated {
        val values = args.map { it.value }
        return when (expr.op) {
            "coalesce" -> args.firstOrNull { it.value != null } ?: Evaluated(null)
            "if" -> when (val condition = values.first()) {
                null -> Evaluated(null)
                else -> if (values.any { it == null }) Evaluated(null) else args[if (bool(condition)) 1 else 2]
            }
            else -> Evaluated(call(expr.op, values, expr.args))
        }
    }

    private fun call(op: String, args: List<TypedValue?>, nodes: List<Expr>): TypedValue? = when (op) {
        "isNull" -> TypedValue.Bool(args.single() == null)
        "exists" -> TypedValue.Bool(args.single() != null).also { check(nodes.single() is Expr.Attr) }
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

/** Überschreitung mit dem Namen der ausgelösten Grenze nach SPEC-047. */
class EvaluationBudgetExceeded internal constructor(val limit: String) :
    BlfException(ErrorCode.EVALUATION_BUDGET_EXCEEDED, "limit=$limit")

/** Deterministische Grenzen einer Auswertung nach SPEC-043. */
internal class ExpressionBudget(
    private val maxSteps: Int = ENGINE_MAX_STEPS,
    private val maxInputBytes: Long = ENGINE_MAX_INPUT_BYTES,
    private val maxValueBytes: Long = ENGINE_MAX_VALUE_BYTES,
) {
    private var steps = 0
    private var inputBytes = 0L

    fun step(depth: Int = 1) {
        if (depth > RulePackageReader.MAX_EXPRESSION_DEPTH) throw EvaluationBudgetExceeded("maxDepth")
        if (++steps > maxSteps) throw EvaluationBudgetExceeded("maxSteps")
    }

    fun input(resource: ObjectInstance, uuidAttributes: Set<String> = emptySet()) =
        inputBytes(sizeOf(resource, uuidAttributes))

    fun inputBytes(bytes: Long) {
        inputBytes += bytes
        if (inputBytes > maxInputBytes) throw EvaluationBudgetExceeded("maxInputBytes")
    }

    fun value(value: TypedValue?, uuid: Boolean = false) {
        if (value != null && sizeOf(value, uuid) > maxValueBytes) throw EvaluationBudgetExceeded("maxValueBytes")
    }

    companion object {
        private const val ENGINE_MAX_STEPS = 100_000
        private const val ENGINE_MAX_INPUT_BYTES = 1_048_576L
        private const val ENGINE_MAX_VALUE_BYTES = 1_048_576L

        fun sizeOf(resource: ObjectInstance, uuidAttributes: Set<String>): Long =
            resource.properties.entries.sumOf { (name, value) -> sizeOf(value, name in uuidAttributes) }

        private fun sizeOf(value: ObjectValue, uuid: Boolean): Long = when (value) {
            is TypedValue.Text -> if (uuid) 16 else utf8Bytes(value.value)
            is PseudonymizedValue -> utf8Bytes(value.form)
            is TypedValue.Bool -> 1
            is TypedValue.Integer, is ObjectValue.Decimal, is ObjectValue.Date, is ObjectValue.DateTime -> 8
            is ObjectValue.TextList -> value.values.sumOf(::utf8Bytes)
            is ObjectValue.IntegerList -> value.values.size * 8L
            UndeterminedValue -> 0
        }

        private fun utf8Bytes(text: String): Long = text.toByteArray(Charsets.UTF_8).size.toLong()
    }
}
