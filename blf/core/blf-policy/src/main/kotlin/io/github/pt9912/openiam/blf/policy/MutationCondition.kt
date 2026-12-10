package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr

/** Typisierte Restbedingung der Vorher-/Nachher-Prüfung (SPEC-386 Nr. 4 a)). */
internal sealed interface MutationCondition {
    data class Fixed(val value: ObjectValue?) : MutationCondition
    data class Open(val reference: String) : MutationCondition
    data class Call(val operator: String, val args: List<MutationCondition>) : MutationCondition

    fun certain(prohibited: Boolean): Boolean = this is Fixed &&
        (value == TypedValue.Bool(true) || prohibited && (value == null || value == UndeterminedValue))

    fun possible(prohibited: Boolean): Boolean = this !is Fixed || certain(prohibited)
}

internal class MutationConditionReader(
    private val values: (String) -> ObjectValue?,
    private val isUnbound: (String) -> Boolean,
    private val step: () -> Unit,
) {
    fun read(expression: Expr?): MutationCondition {
        step()
        return when (expression) {
            null -> fixed(true)
            is Expr.Attr -> readAttribute(expression.name)
            is Expr.Call -> evaluate(expression.op, expression.args.map(::read))
            is Expr.Literal -> MutationCondition.Fixed(expression.value)
            is Expr.DateTimeLiteral -> MutationCondition.Fixed(expression.value)
            is Expr.DecimalLiteral -> MutationCondition.Fixed(expression.value)
        }
    }

    private fun readAttribute(name: String): MutationCondition {
        if (isUnbound(name)) return MutationCondition.Open(name)
        val value = values(name)
        return MutationCondition.Fixed(if (value is PseudonymizedValue) UndeterminedValue else value)
    }

    private fun evaluate(op: String, args: List<MutationCondition>): MutationCondition {
        if (op == "and" || op == "or") logical(op, args)?.let { return it }
        if (args.any { it !is MutationCondition.Fixed }) return MutationCondition.Call(op, args)
        return MutationCondition.Fixed(apply(op, args.map { (it as MutationCondition.Fixed).value }))
    }

    private fun logical(op: String, args: List<MutationCondition>): MutationCondition? {
        val absorbing = fixed(op == "or")
        if (absorbing in args) return absorbing
        if (args.all { it == fixed(op == "and") }) return fixed(op == "and")
        val rest = args.filterNot { it == fixed(op == "and") }
        return rest.singleOrNull() ?: MutationCondition.Call(op, rest).takeIf {
            rest.any { value -> value !is MutationCondition.Fixed }
        }
    }

    private fun apply(op: String, args: List<ObjectValue?>): ObjectValue? {
        if (args.any { it == UndeterminedValue }) return UndeterminedValue
        if (op == "coalesce") return args.firstOrNull { it != null }
        if (op == "exists") {
            val value = args.single()
            return TypedValue.Bool(value != null && (value !is ObjectValue.TextList || value.values.isNotEmpty()))
        }
        if (op == "isNull") return TypedValue.Bool(args.single() == null)
        if (args.any { it == null }) return UndeterminedValue
        return applyToPresent(op, args.filterNotNull())
    }

    private fun applyToPresent(op: String, args: List<ObjectValue>): ObjectValue = TypedValue.Bool(when (op) {
        "eq" -> equal(args[0], args[1])
        "ne" -> !equal(args[0], args[1])
        "lt" -> compare(args) < 0
        "le" -> compare(args) <= 0
        "gt" -> compare(args) > 0
        "ge" -> compare(args) >= 0
        "not" -> !(args.single() as TypedValue.Bool).value
        "and" -> args.all { (it as TypedValue.Bool).value }
        "or" -> args.any { (it as TypedValue.Bool).value }
        "containsItem" -> {
            val list = (args[0] as ObjectValue.TextList).values
            list.forEach { step() }
            (args[1] as TypedValue.Text).value in list
        }
        else -> throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
    })

    private fun equal(left: ObjectValue, right: ObjectValue): Boolean =
        if (left is ObjectValue.Decimal && right is ObjectValue.Decimal) left.value.compareTo(right.value) == 0
        else left == right

    private fun compare(args: List<ObjectValue>): Int = when (val left = args[0]) {
        is TypedValue.Text -> java.util.Arrays.compareUnsigned(
            left.value.toByteArray(Charsets.UTF_8), (args[1] as TypedValue.Text).value.toByteArray(Charsets.UTF_8),
        )
        is ObjectValue.DateTime -> left.value.compareTo((args[1] as ObjectValue.DateTime).value)
        is ObjectValue.Decimal -> left.value.compareTo((args[1] as ObjectValue.Decimal).value)
        is TypedValue.Integer -> left.value.compareTo((args[1] as TypedValue.Integer).value)
        else -> throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
    }

    private fun fixed(value: Boolean) = MutationCondition.Fixed(TypedValue.Bool(value))
}
