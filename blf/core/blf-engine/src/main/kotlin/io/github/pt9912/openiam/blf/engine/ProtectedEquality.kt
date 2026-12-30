package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import java.text.Normalizer

/**
 * Vergleich in Validierung, Berechnung und Prozessschritt (SPEC-238 Nr. 1). Der Vergleich hält die
 * gelesene Form je Position fest, auch wenn der gespeicherte Wert inzwischen gewechselt hat.
 */
internal class ProtectedEquality(
    private val stands: RuleStands,
    private val supplied: ObjectInstance? = null,
    private val clearForms: ((Calculated) -> Set<PseudonymizedValue>)? = null,
    private val read: (Stored) -> List<EqualityForm>?,
) {

    sealed class Operand(val resource: ObjectInstance, val name: String)

    class Stored(resource: ObjectInstance, name: String, val value: PseudonymizedValue) : Operand(resource, name)

    class Calculated(
        resource: ObjectInstance, name: String, val mode: Pseudonymization, val text: TypedValue.Text,
    ) : Operand(resource, name) {
        val attribute = AttributeContext(resource.tenantId, resource.typeId, name)
    }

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

    /** Vorgaben des Aufrufs sind Klartext, auch am Ende eines Pfads zurück zur Quelle. */
    fun supplied(resource: ObjectInstance) = ProtectedEquality(stands, resource, clearForms, read)

    fun operand(
        resource: ObjectInstance, name: String, value: ObjectValue?, evaluated: Boolean = false,
    ): Operand? {
        if (value == null) return null
        val mode = stands.snapshot(resource.typeId)?.propertyDefinitions
            ?.firstOrNull { it.attributeId == name }?.pseudonymization ?: Pseudonymization.NONE
        if (value !is PseudonymizedValue) {
            if (mode == Pseudonymization.NONE) return null
            val proposed = resource.typeId == supplied?.typeId && resource.id == supplied.id
            if ((evaluated || proposed) && value is TypedValue.Text) return Calculated(resource, name, mode, value)
            throw BlfException(ErrorCode.EVALUATION_ERROR)
        }
        if (!DETERMINISTIC.matches(value.form) && !TOKENIZED.matches(value.form)) {
            stands.damagedForm(resource, name)
            throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        }
        return Stored(resource, name, value)
    }

    /** Der Vorschlag zur Schreibung ist ein eigener Wert, auch wenn beide Seiten dieselbe Position nennen. */
    fun equal(left: Operand, right: Operand, budget: ExpressionBudget, proposed: Boolean = false): Boolean {
        if (token(left) != token(right)) throw BlfException(ErrorCode.EVALUATION_ERROR)
        val same = !proposed && left.resource === right.resource && left.name == right.name &&
            left::class == right::class
        val first = forms(left, budget)
        val second = if (same) first else forms(right, budget)
        if (token(left)) {
            if (first.isNotEmpty() || second.isNotEmpty()) return first == second
            return same || normalized(left) == normalized(right)
        }
        val common = second.keys.intersect(first.keys)
        if (common.isEmpty()) throw BlfException(ErrorCode.EVALUATION_ERROR)
        return common.any { first[it] == second[it] }
    }

    private fun token(operand: Operand) = when (operand) {
        is Stored -> operand.value.form.startsWith("T1.")
        is Calculated -> operand.mode == Pseudonymization.TOKENIZED
    }

    /** Zwei Klartexte ohne Tresoreintrag haben keine Form. Ihre Gleichheit folgt SPEC-237 Nr. 1. */
    private fun normalized(operand: Operand) = Normalizer.normalize(
        (operand as Calculated).text.value, Normalizer.Form.NFC,
    )

    private fun forms(operand: Operand, budget: ExpressionBudget): Map<String, String> {
        if (operand is Stored && token(operand)) return mapOf("T1" to operand.value.form)
        budget.finish()
        return try {
            when (operand) {
                is Stored -> (read(operand) ?: throw TransactionFailed(TransactionFailed.Kind.CONFLICT))
                    .associate { it.keyId to it.form }
                is Calculated -> {
                    val lookup = clearForms ?: throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
                    lookup(operand).associate {
                        (if (token(operand)) "T1" else it.form.substringAfter('.').substringBefore('.')) to it.form
                    }
                }
            }
        } catch (failure: BlfException) {
            if (failure.code != ErrorCode.POLICY_UNAVAILABLE) throw failure
            throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        } finally {
            budget.start()
        }
    }

    private companion object {
        const val BYTES = "[A-Za-z0-9_-]{42}[AEIMQUYcgkosw048]"
        val DETERMINISTIC = Regex("D1\\.[A-Za-z0-9_-]{1,64}\\.$BYTES")
        val TOKENIZED = Regex("T1\\.$BYTES")
    }
}
