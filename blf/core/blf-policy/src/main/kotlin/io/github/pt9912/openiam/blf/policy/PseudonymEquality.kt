package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import java.util.UUID

/** Herkunft eines gelesenen pseudonymisierten Werts für `eq` und `ne` (SPEC-385 Nr. 4 a), SPEC-386 Nr. 4 a)). */
internal sealed interface PseudonymSource {
    /** Wert eines Objekts der Lesesicht; [forms] liest seine Gleichheitsformen. */
    class Stored(val forms: () -> List<EqualityForm>) : PseudonymSource

    /** Wert, den die Änderung setzt und dessen Formen `afterEqualityForms` nicht nennt: der Vergleich ist offen. */
    data object Pending : PseudonymSource

    companion object {
        /** Attribut [attributeId] des Objekts ([typeId], [objectId]) der Sicht [view]. */
        fun of(view: PolicyReadView, typeId: String, objectId: UUID, attributeId: String): PseudonymSource =
            Stored { view.equalityForms(typeId, objectId, attributeId) }
    }
}

/**
 * Gleichheit zweier pseudonymisierter Werte desselben Attributs nach SPEC-385 Nr. 4 a); `null` ist unbekannt. Zwei
 * Formen `D1` sind gleich, wenn sie unter einem Schlüssel dieselbe Gleichheitsform haben, und ungleich, wenn sie unter
 * einem gemeinsamen Schlüssel verschiedene haben. Zwei Formen `T1` sind genau bei gleicher Form gleich; ihre
 * Gleichheitsformen liest der Vergleich nicht. Ohne gemeinsamen Schlüssel, bei `D1` neben `T1` und bei einer anderen
 * Form ist der Vergleich unbekannt.
 */
internal object PseudonymEquality {
    private const val DETERMINISTIC = "D1."
    private const val TOKENIZED = "T1."

    fun equal(
        left: PseudonymizedValue, leftForms: () -> List<EqualityForm>,
        right: PseudonymizedValue, rightForms: () -> List<EqualityForm>,
    ): Boolean? {
        val tokens = listOf(left, right).count { it.form.startsWith(TOKENIZED) }
        if (tokens == 2) return left.form == right.form
        if (tokens == 1 || !left.form.startsWith(DETERMINISTIC) || !right.form.startsWith(DETERMINISTIC)) return null
        val byKey = leftForms().associate { it.keyId to it.form }
        val common = rightForms().filter { it.keyId in byKey }
        if (common.isEmpty()) return null
        return common.any { byKey[it.keyId] == it.form }
    }
}
