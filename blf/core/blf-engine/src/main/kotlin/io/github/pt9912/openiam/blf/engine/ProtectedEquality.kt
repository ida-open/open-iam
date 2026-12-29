package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TransactionFailed

/**
 * Vergleich in Validierung, Berechnung und Prozessschritt (SPEC-238 Nr. 1). Der Vergleich hält die
 * gelesene Form je Position fest, auch wenn der gespeicherte Wert inzwischen gewechselt hat.
 */
internal class ProtectedEquality(
    private val stands: RuleStands,
    private val read: (Operand) -> List<EqualityForm>?,
) {

    class Operand(val resource: ObjectInstance, val name: String, val value: PseudonymizedValue)

    /**
     * Die Änderung liefert Formen für gesetzte Werte am vorgesehenen Objekt, auch am Ende eines Pfads zurück
     * zu diesem Objekt. Bei unveränderter Form und für alle anderen Objekte gilt der gespeicherte Wert.
     */
    fun planned(resource: ObjectInstance, forms: Map<String, List<EqualityForm>>): ProtectedEquality {
        if (forms.isEmpty()) return this
        return ProtectedEquality(stands) { operand ->
            if (operand.resource === resource) forms[operand.name] ?: read(operand) else read(operand)
        }
    }

    fun operand(resource: ObjectInstance, name: String, value: ObjectValue?): Operand? {
        if (value == null) return null
        val mode = stands.snapshot(resource.typeId)?.propertyDefinitions
            ?.firstOrNull { it.attributeId == name }?.pseudonymization ?: Pseudonymization.NONE
        if (value !is PseudonymizedValue) {
            if (mode != Pseudonymization.NONE) throw BlfException(ErrorCode.EVALUATION_ERROR)
            return null
        }
        if (!DETERMINISTIC.matches(value.form) && !TOKENIZED.matches(value.form)) {
            stands.damagedForm(resource, name)
            throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        }
        return Operand(resource, name, value)
    }

    fun equal(left: Operand, right: Operand, budget: ExpressionBudget): Boolean {
        if (left.value.form.startsWith("T1.") && right.value.form.startsWith("T1.")) {
            return left.value == right.value
        }
        if (!left.value.form.startsWith("D1.") || !right.value.form.startsWith("D1.")) {
            throw BlfException(ErrorCode.EVALUATION_ERROR)
        }
        val first = forms(left, budget)
        val same = left.resource === right.resource && left.name == right.name
        val second = if (same) first else forms(right, budget)
        val common = second.keys.intersect(first.keys)
        if (common.isEmpty()) throw BlfException(ErrorCode.EVALUATION_ERROR)
        return common.any { first[it] == second[it] }
    }

    private fun forms(operand: Operand, budget: ExpressionBudget): Map<String, String> {
        budget.finish()
        val forms = try {
            read(operand) ?: throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        } catch (failure: BlfException) {
            if (failure.code != ErrorCode.POLICY_UNAVAILABLE) throw failure
            throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        } finally {
            budget.start()
        }
        return forms.associate { it.keyId to it.form }
    }

    private companion object {
        const val BYTES = "[A-Za-z0-9_-]{42}[AEIMQUYcgkosw048]"
        val DETERMINISTIC = Regex("D1\\.[A-Za-z0-9_-]{1,64}\\.$BYTES")
        val TOKENIZED = Regex("T1\\.$BYTES")
    }
}
