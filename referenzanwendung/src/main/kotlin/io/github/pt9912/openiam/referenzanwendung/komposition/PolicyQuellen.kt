package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.security.pseudonym.ReadableEqualityForms

/**
 * Lesesichten der Policy, die die Basiskomposition übergibt: an die Autorisierung ([policy]), an den Vergleich vorher
 * und nachher ([comparison]) und an die Vorschau berechneter Werte ([preview]). Jede liegt im Dekorator
 * [ReadableEqualityForms] mit [keys] und nennt allein Gleichheitsformen lesbarer Schlüssel (SPEC-388 Nr. 7 b)).
 * Ohne [base] (keine ausgelieferte Policy) gibt es weder Vergleich noch Vorschau, und [policy] liest
 * [NoPolicyData]. [policy] bildet die Sicht mit der Quelle ruhender Beziehungen aus [dormancy], nicht mit der des
 * Aufrufers.
 */
internal class PolicyQuellen(
    base: PolicyDataSource?,
    keys: PseudonymKeyProvider?,
    dormancy: () -> RestrictedRelationSource,
) {
    val comparison: PolicyDataSource? = base?.let { ReadableEqualityForms(it, keys) }
    val preview: PolicyDataSource? = base?.let { ReadableEqualityForms(it, keys) }
    val policy: PolicyDataSource = base?.let { ReadableEqualityForms(it, keys) }?.let { source ->
        PolicyDataSource { tx, scope, _ -> source.view(tx, scope, dormancy()) }
    } ?: ReadableEqualityForms(NoPolicyData, keys)
}
