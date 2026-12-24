package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.security.pseudonym.ReadableEqualityForms

/**
 * Lesesichten auf die Quelle [base], die die Basiskomposition bindet: für die Auswertung der Engine ([evaluation]), an
 * die Autorisierung ([policy]), an den Vergleich vorher und nachher ([comparison]) und an die Vorschau berechneter
 * Werte ([preview]). Jede liegt im Dekorator [ReadableEqualityForms] mit [keys] und nennt allein Gleichheitsformen
 * lesbarer Schlüssel (SPEC-388 Nr. 7 b)). [evaluation] folgt allein [base], auch ohne ausgelieferte Policy (Nr. 1).
 * Ohne ausgelieferte Policy ([modelPolicyBound] falsch) gibt es weder Vergleich noch Vorschau, und [policy] liest
 * [NoPolicyData]. [policy] bildet die Sicht mit der Quelle ruhender Beziehungen aus [dormancy], nicht mit der des
 * Aufrufers.
 */
internal class PolicyQuellen(
    base: PolicyDataSource?,
    keys: PseudonymKeyProvider?,
    modelPolicyBound: Boolean,
    dormancy: () -> RestrictedRelationSource,
) {
    private val modelBase = base?.takeIf { modelPolicyBound }
    val evaluation: PolicyDataSource? = base?.let { ReadableEqualityForms(it, keys) }
    val comparison: PolicyDataSource? = modelBase?.let { ReadableEqualityForms(it, keys) }
    val preview: PolicyDataSource? = modelBase?.let { ReadableEqualityForms(it, keys) }
    val policy: PolicyDataSource = modelBase?.let { ReadableEqualityForms(it, keys) }?.let { source ->
        PolicyDataSource { tx, scope, _ -> source.view(tx, scope, dormancy()) }
    } ?: ReadableEqualityForms(NoPolicyData, keys)
}
