package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope

/** Bereinigt Referenzen und Neuberechnungsdaten unter der gesperrten Objektzeile (SPEC-125 d), SPEC-240 Nr. 1). */
internal class ObjectDeletionCleanup(
    private val objects: ObjectStoreReads,
    private val vault: PseudonymVault?,
    private val recalculation: RecalculationScheduler?,
) {
    fun remove(tx: Transaction, tenantId: TenantId, stored: ObjectInstance) {
        if (tx.scope != TransactionScope.Tenant(tenantId) || stored.tenantId != tenantId) throw ScopeViolation()
        val versions = objects.versions(tx, tenantId, stored.typeId, stored.id)
        val references = versions.flatMap { version ->
            if (version.tenantId != tenantId) throw ScopeViolation()
            check(version.typeId == stored.typeId && version.id == stored.id)
            version.properties.mapNotNull { (attributeId, value) ->
                (value as? PseudonymizedValue)?.let { form -> objectToken(form.form) {
                    throw AuditableObjectWriteRejection(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
                }?.let { Reference(attributeId, it) } }
            }
        }
        if (references.isNotEmpty()) {
            val store = vault ?: throw AuditableObjectWriteRejection(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
            references.sortedWith(compareBy(Reference::attributeId, Reference::token)).forEach { reference ->
                release(tx, store, AttributeContext(tenantId, stored.typeId, reference.attributeId), reference.token)
            }
        }
        recalculation?.removeDeletedObjectData(tx, stored)
    }

    private fun release(tx: Transaction, store: PseudonymVault, context: AttributeContext, token: String) {
        try {
            store.release(tx, context.tenantId, context, token)
        } catch (failure: RuntimeException) {
            if (failure is ScopeViolation) throw failure
            if (failure is TransactionFailed && failure.kind != TransactionFailed.Kind.UNAVAILABLE) throw failure
            throw AuditableObjectWriteRejection(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        }
    }

    private data class Reference(val attributeId: String, val token: String)

}

/** Nur die kanonische T1-Form bezeichnet einen Tresorverweis. D1 trägt keinen Verweis. */
internal fun objectToken(form: String, onInvalid: () -> Nothing): String? = when {
    form.startsWith("D1.") -> null
    form.startsWith("T1.") -> form.removePrefix("T1.").takeIf(TOKEN::matches) ?: onInvalid()
    else -> onInvalid()
}

private val TOKEN = Regex("[A-Za-z0-9_-]{42}[AEIMQUYcgkosw048]")
