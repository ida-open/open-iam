package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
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

    /**
     * Pseudonymisierter Wert im Restausdruck mit seinen Gleichheitsformen ([forms] leer, wo die Änderung sie nicht
     * nennt). Zwei sind gleich, wenn SPEC-385 Nr. 4 a) sie gleich nennt, sonst verschieden (SPEC-386 Nr. 4 a)).
     */
    class Pseudonym(val value: PseudonymizedValue, val forms: List<EqualityForm>) : MutationCondition {
        override fun equals(other: Any?): Boolean = other is Pseudonym &&
            PseudonymEquality.equal(value, { forms }, other.value, { other.forms }) == true

        override fun hashCode(): Int = Pseudonym::class.hashCode()

        override fun toString(): String = "Pseudonym"
    }

    fun certain(prohibited: Boolean): Boolean = this is Fixed &&
        (value == TypedValue.Bool(true) || prohibited && (value == null || value == UndeterminedValue))

    fun possible(prohibited: Boolean): Boolean = this !is Fixed || certain(prohibited)
}

/**
 * Liest eine Bedingung für eine Seite des Vergleichs (SPEC-386 Nr. 4 a)): Jedes Argument wird ausgewertet und jeder
 * Knoten zählt einen Schritt (SPEC-460 Nr. 10 b)). Sind alle Argumente bestimmt, rechnet [ExpressionValues] wie die
 * Entscheidung; `eq` und `ne` zweier pseudonymisierter Werte entscheidet [PseudonymEquality] mit den Formen aus
 * [pseudonyms], und mit einem Wert aus [PseudonymSource.Pending] bleibt der Aufruf offen. Mit einem offenen Teil macht
 * in `and` und `or` ein fehlender oder unbestimmter Wert das Ergebnis unbekannt, vor der Absorption nach den drei
 * Werten (SPEC-385 Nr. 4); in jeder anderen Funktion bleibt der Aufruf als Restausdruck stehen, außer ein Argument ist
 * unbestimmt oder fehlt außerhalb von `exists`, `isNull` und `coalesce` oder ist pseudonymisiert außerhalb von `eq` und
 * `ne`; dann ist das Ergebnis unbestimmt bzw. nach [ExpressionValues.YIELDS_MISSING] fehlend. Ein pseudonymisierter
 * Wert in `eq` oder `ne` neben einem offenen Teil steht als [MutationCondition.Pseudonym] im Restausdruck. Ein
 * bestimmter Aufruf aus [decimalChoices] trägt den Typ seines Knotens (SPEC-460 Nr. 5). [pseudonyms] nennt `null` für
 * einen Wert, der aus keinem Objekt der Lesesicht stammt.
 */
internal class MutationConditionReader(
    private val values: (String) -> ObjectValue?,
    private val isUnbound: (String) -> Boolean,
    private val pseudonyms: (String) -> PseudonymSource?,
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

    /** Ein pseudonymisierter Wert bleibt als Form stehen; was er in einer Funktion ergibt, sagt [evaluate]. */
    private fun readAttribute(name: String): MutationCondition {
        if (isUnbound(name)) return MutationCondition.Open(name)
        return MutationCondition.Fixed(expressions.checked(values(name)))
    }

    private fun evaluate(call: Expr.Call, args: List<MutationCondition>): MutationCondition {
        val op = call.op
        val comparison = op == "eq" || op == "ne"
        if (args.all { it is MutationCondition.Fixed }) {
            val values = args.map { (it as MutationCondition.Fixed).value }
            if (comparison && values.all { it is PseudonymizedValue }) return pseudonyms(call, values)
            val value = expressions.operation(op, values, call in decimalChoices)
            return MutationCondition.Fixed(expressions.checked(value))
        }
        if (op == "and" || op == "or") return logical(op, args)
        val known = args.filterIsInstance<MutationCondition.Fixed>().map { it.value }
        if (known.any { it == UndeterminedValue || it is PseudonymizedValue && !comparison }) {
            return MutationCondition.Fixed(UndeterminedValue)
        }
        if (null in known && op !in DETERMINING) {
            return MutationCondition.Fixed(if (op in ExpressionValues.YIELDS_MISSING) null else UndeterminedValue)
        }
        return MutationCondition.Call(op, args.mapIndexed { index, arg -> residual(call.args[index], arg) })
    }

    /** `eq` bzw. `ne` zweier bestimmter pseudonymisierter Werte: bestimmt, unbekannt oder mit `Pending` offen. */
    private fun pseudonyms(call: Expr.Call, values: List<ObjectValue?>): MutationCondition {
        val sources = call.args.map { (it as? Expr.Attr)?.name?.let(pseudonyms) }
        if (sources.any { it == PseudonymSource.Pending }) {
            return MutationCondition.Call(call.op, call.args.indices.map { index ->
                residual(call.args[index], MutationCondition.Fixed(values[index]))
            })
        }
        val stored = sources.filterIsInstance<PseudonymSource.Stored>()
        if (stored.size != 2) return MutationCondition.Fixed(UndeterminedValue)
        val (left, right) = stored
        val equal = PseudonymEquality.equal(
            values[0] as PseudonymizedValue, left.forms, values[1] as PseudonymizedValue, right.forms,
        ) ?: return MutationCondition.Fixed(UndeterminedValue)
        return fixed(equal == (call.op == "eq"))
    }

    /** Ein pseudonymisierter Wert steht im Restausdruck mit den Formen seiner Herkunft, ohne Herkunft mit keinen. */
    private fun residual(expression: Expr, arg: MutationCondition): MutationCondition {
        val value = (arg as? MutationCondition.Fixed)?.value as? PseudonymizedValue ?: return arg
        val source = (expression as? Expr.Attr)?.name?.let(pseudonyms) as? PseudonymSource.Stored
        return MutationCondition.Pseudonym(value, source?.forms?.invoke().orEmpty())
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
