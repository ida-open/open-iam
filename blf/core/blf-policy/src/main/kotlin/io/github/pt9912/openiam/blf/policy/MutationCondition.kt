package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ExpressionCollection
import io.github.pt9912.openiam.blf.model.ExpressionValue
import io.github.pt9912.openiam.blf.model.expressionValue
import io.github.pt9912.openiam.blf.model.objectValue

/** Typisierte Restbedingung der Vorher-/Nachher-Prüfung (SPEC-386 Nr. 4 a)). */
internal sealed interface MutationCondition {
    data class Fixed(val value: ObjectValue?) : MutationCondition
    data class FixedCollection(val value: ExpressionCollection) : MutationCondition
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

    fun possible(prohibited: Boolean): Boolean = this !is Fixed && this !is FixedCollection || certain(prohibited)
}

/**
 * Liest eine Bedingung für eine Seite des Vergleichs (SPEC-386 Nr. 4 a)): Jedes Argument wird ausgewertet und jeder
 * Knoten zählt einen Schritt (SPEC-460 Nr. 10 b)). Sind alle Argumente bestimmt, rechnet [ExpressionValues] wie die
 * Entscheidung; `eq` und `ne` zweier pseudonymisierter Werte entscheidet [PseudonymEquality] mit den Formen aus
 * [pseudonyms], und mit einem Wert aus [PseudonymSource.Pending] bleibt der Aufruf offen. Mit einem offenen Teil macht
 * in `and` und `or` ein unbestimmter Wert das Ergebnis unbestimmt und sonst ein fehlender es fehlend, vor der
 * Absorption nach den drei Werten (SPEC-385 Nr. 4, SPEC-460 Nr. 10 a) und b)); in jeder anderen Funktion bleibt der
 * Aufruf als Restausdruck stehen, außer ein Argument ist unbestimmt oder pseudonymisiert außerhalb von `eq` und `ne`
 * (Ergebnis unbestimmt) oder fehlt außerhalb von [ExpressionValues.DETERMINING] (Ergebnis fehlend). Ein
 * pseudonymisierter Wert in `eq` oder `ne` neben einem offenen Teil steht als [MutationCondition.Pseudonym] im
 * Restausdruck. Ein bestimmter Aufruf aus [decimalChoices] trägt den Typ seines Knotens (SPEC-460 Nr. 5).
 * [pseudonyms] nennt `null` für einen Wert, der aus keinem Objekt der Lesesicht stammt.
 */
internal class MutationConditionReader(
    private val values: (String) -> ObjectValue?,
    private val isUnbound: (String) -> Boolean,
    private val pseudonyms: (String) -> PseudonymSource?,
    private val decimalChoices: Set<Expr>,
    maxValueBytes: Long = 1_048_576L,
    private val step: () -> Unit,
) {
    private val expressions = ExpressionValues(maxValueBytes) { count -> repeat(count) { step() } }

    fun read(expression: Expr?): MutationCondition {
        step()
        return when (expression) {
            null -> fixed(true)
            is Expr.Result -> error("result nur im Prozess")
            is Expr.Attr -> readAttribute(expression.name)
            is Expr.Call -> evaluate(expression, expression.args.map(::read))
            is Expr.Literal -> MutationCondition.Fixed(expressions.checked(expression.value))
            is Expr.DateTimeLiteral -> MutationCondition.Fixed(expressions.checked(expression.value))
            is Expr.DecimalLiteral -> MutationCondition.Fixed(expressions.checked(expression.value))
            is Expr.DateLiteral -> MutationCondition.Fixed(expressions.checked(expression.value))
            is Expr.EnumLiteral -> MutationCondition.Fixed(expressions.checked(expression.value))
            is Expr.ListLiteral -> fixedValue(expressions.checkedValue(expression.value))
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
        if (args.all { it is MutationCondition.Fixed || it is MutationCondition.FixedCollection }) {
            val portable = args.map { (it as? MutationCondition.Fixed)?.value }
            if (comparison && portable.all { it is PseudonymizedValue }) return pseudonyms(call, portable)
            val values = args.map { arg ->
                if (arg is MutationCondition.FixedCollection) arg.value
                else (arg as MutationCondition.Fixed).value.expressionValue()
            }
            return fixedValue(expressions.checkedValue(expressions.operationValue(op, values, call in decimalChoices)))
        }
        if (op == "and" || op == "or") return logical(op, args)
        val known = args.filterIsInstance<MutationCondition.Fixed>().map { it.value }
        if (known.any { it == UndeterminedValue || it is PseudonymizedValue && !comparison }) {
            return MutationCondition.Fixed(UndeterminedValue)
        }
        if (null in known && op !in ExpressionValues.DETERMINING) return MutationCondition.Fixed(null)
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
        if (args.any { it is MutationCondition.FixedCollection }) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        val known = args.filterIsInstance<MutationCondition.Fixed>().map { it.value }
        if (UndeterminedValue in known) return MutationCondition.Fixed(UndeterminedValue)
        if (null in known) return MutationCondition.Fixed(null)
        if (known.any { it !is TypedValue.Bool }) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        val absorbing = fixed(op == "or")
        if (absorbing in args) return absorbing
        val rest = args.filterNot { it == fixed(op == "and") }
        return rest.singleOrNull() ?: MutationCondition.Call(op, rest)
    }

    private fun fixedValue(value: ExpressionValue?): MutationCondition =
        if (value is ExpressionCollection && value.elementType !in PORTABLE_ELEMENTS) {
            MutationCondition.FixedCollection(value)
        } else MutationCondition.Fixed(value.objectValue())

    private fun fixed(value: Boolean) = MutationCondition.Fixed(TypedValue.Bool(value))

    private companion object {
        val PORTABLE_ELEMENTS = setOf(DataType.TEXT, DataType.INTEGER, DataType.DECIMAL)
    }
}
