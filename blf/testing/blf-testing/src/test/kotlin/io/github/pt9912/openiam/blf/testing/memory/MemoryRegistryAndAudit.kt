package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.AuditReader

/** `TenantRegistry` im Speicher: Sperren auf dem Mandantensatz bis zum Ende der Transaktion. */
class MemoryTenantRegistry(private val defect: Defect?) : TenantRegistry {
    private fun key(tenantId: TenantId) = Key("tenant", null, tenantId.value)

    override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
        tx.memory().lock(key(tenantId), lock)
        return tx.memory().get(key(tenantId)) as Tenant?
    }

    override fun insert(tx: Transaction, tenant: Tenant) {
        val stored = if (defect == Defect.CHANGES_VALUE) tenant.copy(version = tenant.version + 1) else tenant
        tx.memory().put(key(tenant.tenantId), stored)
    }

    override fun list(tx: Transaction, state: TenantState?): List<Tenant> = tx.memory().entries("tenant").values
        .map { it as Tenant }.filter { state == null || it.state == state }.sortedBy { it.tenantId.value }
}

/** `AuditLog` im Speicher: eine Kette je Geltungsraum, der Kopf bis zum Ende der Transaktion gesperrt. */
class MemoryAuditLog(private val database: MemoryDatabase) : AuditLog {
    private val defect = database.defect

    private fun key(scope: TransactionScope) = Key(
        "audit",
        null,
        if (defect == Defect.CHAIN_SHARED) "shared" else (scope as? TransactionScope.Tenant)?.tenantId?.value ?: "installation",
    )

    override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord {
        val key = key(scope)
        if (defect != Defect.HEAD_NOT_LOCKED) tx.memory().lock(key, LockMode.EXCLUSIVE)
        val chain = (tx.memory().get(key) as List<*>?).orEmpty().filterIsInstance<AuditRecord>()
        val last = chain.lastOrNull()?.event
        val record = seal(AuditHead(last?.draft?.auditId, last?.eventHash))
        tx.memory().put(key, chain + record)
        return record
    }

    /** Lesemittel des Aufrufers: die festgeschriebene Kette je Geltungsraum. */
    val reader = AuditReader { scope ->
        (database.committedValue(key(scope)) as List<*>?).orEmpty().filterIsInstance<AuditRecord>()
    }
}
