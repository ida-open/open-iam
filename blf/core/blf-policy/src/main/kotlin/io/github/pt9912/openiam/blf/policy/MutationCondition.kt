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

/**
 * Liest eine Bedingung für eine Seite des Vergleichs (SPEC-386 Nr. 4 a)): Jedes Argument wird ausgewertet und jeder
 * Knoten zählt einen Schritt (SPEC-460 Nr. 10 b)). Sind alle Argumente bestimmt, rechnet [ExpressionValues] wie die
 * Entscheidung. Mit einem offenen Teil macht in `and` und `or` ein fehlender oder unbestimmter Wert das Ergebnis
 * unbekannt, vor der Absorption nach den drei Werten (SPEC-385 Nr. 4); in jeder anderen Funktion bleibt der Aufruf als
 * Restausdruck stehen, außer ein Argument ist unbestimmt oder pseudonymisiert oder fehlt außerhalb von `exists`,
 * `isNull` und `coalesce`; dann ist das Ergebnis unbestimmt bzw. nach [ExpressionValues.YIELDS_MISSING] fehlend. Ein
 * bestimmter Aufruf aus [decimalChoices] trägt den Typ seines Knotens (SPEC-460 Nr. 5).
 */
internal class MutationConditionReader(
    private val values: (String) -> ObjectValue?,
    private val isUnbound: (String) -> Boolean,
    private val decimalChoices: Set<Expr>,
    private val step: () -> Unit,
) {
    private val expressions = ExpressionValues { count -> repeat(count) { step() } }

    fun read(expression: Expr?): MutationCondition {
        step()
        return when (expression) {
            null -> fixed(true)
            is Expr.Attr -> readAttribute(expression.name)
            is Expr.Call -> evaluate(expression, expression.args.map(::read))
            is Expr.Literal -> MutationCondition.Fixed(expressions.checked(expression.value))
            is Expr.DateTimeLiteral -> MutationCondition.Fixed(expressions.checked(expression.value))
            is Expr.DecimalLiteral -> MutationCondition.Fixed(expressions.checked(expression.value))
        }
    }

    /** Ein pseudonymisierter Wert bleibt als Form stehen; was er in einer Funktion ergibt, sagt [ExpressionValues]. */
    private fun readAttribute(name: String): MutationCondition {
        if (isUnbound(name)) return MutationCondition.Open(name)
        return MutationCondition.Fixed(expressions.checked(values(name)))
    }

    private fun evaluate(call: Expr.Call, args: List<MutationCondition>): MutationCondition {
        val op = call.op
        if (args.all { it is MutationCondition.Fixed }) {
            val values = args.map { (it as MutationCondition.Fixed).value }
            val value = expressions.operation(op, values, call in decimalChoices)
            return MutationCondition.Fixed(expressions.checked(value))
        }
        if (op == "and" || op == "or") return logical(op, args)
        val known = args.filterIsInstance<MutationCondition.Fixed>().map { it.value }
        if (known.any { it == UndeterminedValue || it is PseudonymizedValue }) {
            return MutationCondition.Fixed(UndeterminedValue)
        }
        if (null in known && op !in DETERMINING) {
            return MutationCondition.Fixed(if (op in ExpressionValues.YIELDS_MISSING) null else UndeterminedValue)
        }
        return MutationCondition.Call(op, args)
    }

    private fun logical(op: String, args: List<MutationCondition>): MutationCondition {
        val known = args.filterIsInstance<MutationCondition.Fixed>().map { it.value }
        if (known.any { it == null || it == UndeterminedValue }) return MutationCondition.Fixed(UndeterminedValue)
        if (known.any { it !is TypedValue.Bool }) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        val absorbing = fixed(op == "or")
        if (absorbing in args) return absorbing
        val rest = args.filterNot { it == fixed(op == "and") }
        return rest.singleOrNull() ?: MutationCondition.Call(op, rest)
    }

    private fun fixed(value: Boolean) = MutationCondition.Fixed(TypedValue.Bool(value))

    private companion object {
        val DETERMINING = setOf("exists", "isNull", "coalesce")
    }
}
