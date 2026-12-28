package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.ReidentificationGrant
import io.github.pt9912.openiam.blf.api.ReidentifiedValues
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed

/** Öffnet ausschließlich die aktuellen Formen des gesperrten Objekts, nach allen Freigabeprüfungen. */
internal class GrantVault(
    private val vault: PseudonymVault,
    private val keys: PseudonymKeyProvider?,
    private val stock: RecordPseudonymKeyStore,
) {
    fun recover(tx: Transaction, grant: ReidentificationGrant, current: ObjectInstance): ReidentifiedValues {
        val values = mutableMapOf<String, ClearValue>()
        var unavailable = false
        for (attribute in grant.attributeIds) {
            val context = AttributeContext(grant.tenantId, grant.objectRef.typeId, attribute)
            val stored = current.properties[attribute] as? PseudonymizedValue ?: lost()
            try {
                values[attribute] = recoverOne(tx, context, stored.form)
            } catch (failure: BlfException) {
                if (failure.code != ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) throw failure
                unavailable = true
            }
        }
        // Der dauerhafte Verlust eines anderen Werts hat Vorrang vor einer vorübergehenden Störung.
        if (unavailable) unavailable()
        return ReidentifiedValues(values.toMap())
    }

    private fun recoverOne(tx: Transaction, context: AttributeContext, form: String): ClearValue {
        if (!form.startsWith("T1.")) lost()
        val token = form.removePrefix("T1.")
        val tenant = context.tenantId
        val entry = backend { vault.get(tx, tenant, context, token) } ?: lost()
        if (entry.context != context || entry.token != token || entry.refCount <= 0) unavailable()
        val id = entry.sealKeyId
        val provider = readableKey(tx, tenant, id)
        val bytes = backend { provider.open(tenant, id, entry.sealed, vaultAssociatedData(context, token)) }
        return try {
            backend { ClearValue(bytes.decodeToString(throwOnInvalidSequence = true)) }
        } finally {
            bytes.fill(0)
        }
    }

    private fun readableKey(tx: Transaction, tenant: TenantId, id: String): PseudonymKeyProvider {
        val recorded = stock.readKey(tx, tenant, id)
        if (recorded?.destroyedAt != null) lost()
        val provider = keys ?: unavailable()
        val state = backend { provider.keys(tenant).singleOrNull { it.keyId == id } } ?: unavailable()
        if (state.destroyedAt != null) lost()
        if (recorded?.revokedAt != null || recorded?.compromisedFrom != null ||
            state.revokedAt != null || state.compromisedFrom != null ||
            state.purpose != KeyPurpose.VAULT || (recorded != null && recorded.purpose != KeyPurpose.VAULT)) {
            unavailable()
        }
        return provider
    }

    private inline fun <T> backend(call: () -> T): T = try {
        call()
    } catch (failure: Exception) {
        if (failure is TransactionFailed || failure is ScopeViolation) throw failure
        if (failure is InterruptedException) Thread.currentThread().interrupt()
        unavailable()
    }

    private fun lost(): Nothing = throw BlfException(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE)

    private fun unavailable(): Nothing = throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
}
