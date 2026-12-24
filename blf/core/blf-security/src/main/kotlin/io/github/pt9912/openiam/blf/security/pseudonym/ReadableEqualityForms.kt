package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.security.frist.KeysWithinDeadline
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Lesesicht der Policy und der Engine mit den Gleichheitsformen allein lesbarer `MAC`-Schlüssel (SPEC-388 Nr. 7 b),
 * SPEC-236 Nr. 3 a)). Beim ersten Abruf von `equalityForms` oder `valueEqualityForms` in einer Sicht liest der
 * Dekorator `keys` des Mandanten über [KeysWithinDeadline]; beide Operationen lassen jede Form eines Schlüssels weg,
 * der kein `MAC`-Schlüssel ist, `destroyedAt` trägt oder in `keys` fehlt. `null` aus `valueEqualityForms` der Quelle
 * bleibt `null`. In einer Sicht ohne Mandant (Bereich `INSTALLATION`) ist `equalityForms` die leere Liste und
 * `valueEqualityForms` `null`, ohne `keys` zu lesen. Frist: innerhalb von `withinPolicyBudget` die Restfrist, sonst
 * `POLICY_MAX_DURATION` ab dem Aufruf.
 * Wirft `keys` eine `Exception`, läuft es über die Frist, liefert es keine Liste oder fehlt der Provider ([keys]
 * `null`), wirft die gerufene Operation `POLICY_UNAVAILABLE`, auch wenn die Quelle `null` nennt; der Ausfall wird
 * nicht gehalten, der nächste Abruf liest neu. Einen `Error` aus `keys` wirft sie unverändert weiter. Die Sicht des
 * Dekorators ist stets eine [BudgetedPolicyReadView] (Nr. 7 e)): Ist die Sicht der Quelle eine, führt
 * `withinPolicyBudget` die Arbeit in deren Budget aus; sonst begrenzt die Restfrist allein den Aufruf von `keys`, und
 * die Arbeit läuft einmal unverändert. Die übrigen Lesezugriffe reicht er unverändert durch.
 */
class ReadableEqualityForms(
    private val source: PolicyDataSource,
    keys: PseudonymKeyProvider?,
    private val nanoTime: () -> Long = System::nanoTime,
) : PolicyDataSource {
    private val reader = keys?.let(::KeysWithinDeadline)

    override fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?): PolicyReadView {
        val view = source.view(tx, scope, restricted)
        val forms = Readable((view.scope as? TransactionScope.Tenant)?.tenantId)
        return BudgetedView(view, forms)
    }

    private inner class Readable(private val tenantId: TenantId?) {
        /** Ende der Restfrist in `nanoTime`, solange eine Entscheidung in `withinPolicyBudget` läuft. */
        var deadline: Long? = null
        private var readable: Set<String>? = null

        /** `null` ohne Mandant und für `null`; mit Mandant ist `keys` in jedem Fall gelesen. */
        fun filter(forms: List<EqualityForm>?): List<EqualityForm>? {
            val tenant = tenantId ?: return null
            val keyIds = readable ?: load(tenant).also { readable = it }
            return forms?.filter { it.keyId in keyIds }
        }

        private fun load(tenant: TenantId): Set<String> {
            val timeout = deadline?.let { it - nanoTime() } ?: MAX_NANOS
            val states = reader?.read(tenant, minOf(timeout, MAX_NANOS))
                ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            return states.filter { it.purpose == KeyPurpose.MAC && it.destroyedAt == null }
                .mapTo(HashSet()) { it.keyId }
        }

        fun <T> within(timeoutMillis: Long, work: () -> T): T {
            val previous = deadline
            val own = nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis)
            deadline = previous?.let { minOf(it, own) } ?: own
            try {
                return work()
            } finally {
                deadline = previous
            }
        }
    }

    private class BudgetedView(
        private val view: PolicyReadView,
        private val forms: Readable,
    ) : BudgetedPolicyReadView, PolicyReadView by view {
        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String): List<EqualityForm> =
            forms.filter(view.equalityForms(typeId, objectId, attributeId)).orEmpty()

        override fun valueEqualityForms(
            typeId: String, objectId: UUID, attributeId: String, form: String,
        ): List<EqualityForm>? = forms.filter(view.valueEqualityForms(typeId, objectId, attributeId, form))

        override fun <T> withinPolicyBudget(timeoutMillis: Long, work: () -> T): T =
            forms.within(timeoutMillis) {
                if (view is BudgetedPolicyReadView) view.withinPolicyBudget(timeoutMillis, work) else work()
            }
    }

    private companion object {
        const val POLICY_MAX_DURATION_MS = 1_000L
        val MAX_NANOS = TimeUnit.MILLISECONDS.toNanos(POLICY_MAX_DURATION_MS)
    }
}
