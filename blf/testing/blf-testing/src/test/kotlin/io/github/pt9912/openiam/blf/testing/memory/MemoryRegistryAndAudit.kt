package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.AuditReader
import java.util.UUID

/**
 * `TenantRegistry` im Speicher: Sperren auf dem Mandantensatz bis zum Ende der Transaktion; Geltungsraum nach
 * SPEC-441 Nr. 3 f).
 */
class MemoryTenantRegistry(private val defect: Defect?) : TenantRegistry {
    private fun key(tenantId: TenantId) = Key("tenant", null, tenantId.value)

    private fun Transaction.requireSet(tenantId: TenantId, ignored: Defect) {
        if (defect == Defect.REGISTRY_SCOPE_ERROR_UNTYPED) {
            runCatching { requireScope(tenantId) }.onFailure { throw IllegalStateException("falscher Geltungsraum") }
        } else if (defect != ignored) {
            requireScope(tenantId)
        }
    }

    override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
        if (defect == Defect.REGISTRY_FIND_NOT_IN_INSTALLATION && tx.scope == TransactionScope.Installation) {
            throw ScopeViolation()
        }
        tx.requireSet(tenantId, Defect.REGISTRY_FIND_FOREIGN_SET)
        val before = tx.memory().get(key(tenantId)) as Tenant?
        tx.memory().lock(key(tenantId), lock)
        if (defect == Defect.REGISTRY_READS_BEFORE_LOCK) return before
        return tx.memory().get(key(tenantId)) as Tenant?
    }

    private fun stored(tenant: Tenant): Tenant {
        val kept = if (defect == Defect.REGISTRY_DROPS_LOCKS) tenant.copy(locks = emptyList()) else tenant
        return if (defect == Defect.CHANGES_VALUE) kept.copy(version = kept.version + 1) else kept
    }

    override fun insert(tx: Transaction, tenant: Tenant) {
        tx.requireSet(tenant.tenantId, Defect.REGISTRY_INSERT_FOREIGN_SET)
        tx.memory().put(key(tenant.tenantId), stored(tenant))
    }

    override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean {
        tx.requireSet(tenant.tenantId, Defect.REGISTRY_INSERT_FOREIGN_SET)
        val current = tx.memory().get(key(tenant.tenantId)) as Tenant? ?: return false
        if (current.version != expectedVersion && defect != Defect.STALE_VERSION_ACCEPTED) return false
        tx.memory().put(key(tenant.tenantId), stored(tenant))
        return true
    }

    override fun list(tx: Transaction, state: TenantState?): List<Tenant> {
        if (tx.scope != TransactionScope.Installation && defect != Defect.REGISTRY_LIST_IN_TENANT) throw ScopeViolation()
        val order = if (defect == Defect.REGISTRY_LIST_CASE_INSENSITIVE) {
            Comparator<Tenant> { left, right ->
                left.tenantId.value.lowercase().compareTo(right.tenantId.value.lowercase())
            }
        } else {
            Comparator { left, right ->
                java.util.Arrays.compareUnsigned(
                    left.tenantId.value.toByteArray(Charsets.UTF_8),
                    right.tenantId.value.toByteArray(Charsets.UTF_8),
                )
            }
        }
        return tx.memory().entries("tenant").values.map { it as Tenant }
            .filter { state == null || it.state == state }.sortedWith(order)
    }
}

/** Schlüssel der Kette eines Geltungsraums; bei [Defect.CHAIN_SHARED] teilen sich alle Ketten einen. */
internal fun auditKey(defect: Defect?, scope: TransactionScope, kind: String = "audit") = Key(
    kind,
    null,
    when {
        defect == Defect.CHAIN_SHARED -> "shared"
        scope is TransactionScope.Tenant -> scope.tenantId.value
        else -> "installation"
    },
)

/** `AuditLog` im Speicher: eine Kette je Geltungsraum, der Kopf bis zum Ende der Transaktion gesperrt. */
class MemoryAuditLog(private val database: MemoryDatabase) : AuditLog {
    private val defect = database.defect

    override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord {
        val key = auditKey(defect, scope)
        if (defect != Defect.HEAD_NOT_LOCKED) tx.memory().lock(key, LockMode.EXCLUSIVE)
        val chain = (tx.memory().get(key) as List<*>?).orEmpty().filterIsInstance<AuditRecord>()
        val last = chain.lastOrNull()?.event
        val record = seal(AuditHead(last?.draft?.auditId, last?.eventHash))
        tx.memory().put(key, chain + record)
        return record
    }

    /** Lesemittel des Aufrufers: die festgeschriebene Kette je Geltungsraum. */
    val reader = AuditReader { scope ->
        (database.committedValue(auditKey(defect, scope)) as List<*>?).orEmpty().filterIsInstance<AuditRecord>()
    }
}

/**
 * `AuditChainStore` im Speicher über denselben Bestand wie [MemoryAuditLog]. Online-Speicher und Archiv sind ein
 * Bestand: `archive` ändert, was `records` liefert, nicht.
 */
class MemoryAuditChainStore(private val database: MemoryDatabase) : AuditChainStore {
    private val defect = database.defect

    private fun chain(tx: Transaction, scope: TransactionScope): List<AuditRecord> {
        if (defect == Defect.IGNORES_TENANT_READ) {
            return tx.memory().entries("audit").values.flatMap { (it as List<*>).filterIsInstance<AuditRecord>() }
        }
        return (tx.memory().get(auditKey(defect, scope)) as List<*>?).orEmpty().filterIsInstance<AuditRecord>()
    }

    override fun lockHead(tx: Transaction, scope: TransactionScope): AuditHead {
        if (defect != Defect.HEAD_NOT_LOCKED) tx.memory().lock(auditKey(defect, scope), LockMode.EXCLUSIVE)
        val last = chain(tx, scope).lastOrNull()?.event
        return AuditHead(last?.draft?.auditId, last?.eventHash)
    }

    override fun records(tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int): List<AuditRecord> {
        val all = chain(tx, scope)
        val start = if (after == null || defect == Defect.RECORDS_IGNORE_AFTER) 0 else
            all.indexOfFirst { it.event.draft.auditId == after } + 1
        val rest = all.drop(start)
        return if (defect == Defect.RECORDS_IGNORE_LIMIT) rest else rest.take(limit)
    }

    override fun checkpoints(tx: Transaction, scope: TransactionScope): List<AuditCheckpoint> {
        val key = auditKey(defect, scope, "audit-checkpoint")
        if (defect == Defect.IGNORES_TENANT_READ) {
            return tx.memory().entries("audit-checkpoint").values.flatMap { (it as List<*>).filterIsInstance<AuditCheckpoint>() }
        }
        return (tx.memory().get(key) as List<*>?).orEmpty().filterIsInstance<AuditCheckpoint>()
    }

    override fun saveCheckpoint(tx: Transaction, scope: TransactionScope, checkpoint: AuditCheckpoint) {
        val key = auditKey(defect, scope, "audit-checkpoint")
        tx.memory().put(key, checkpoints(tx, scope) + checkpoint)
    }

    override fun removeCheckpoints(tx: Transaction, scope: TransactionScope) {
        val keys = if (defect == Defect.IGNORES_TENANT_WRITE) tx.memory().entries("audit-checkpoint").keys
        else listOf(auditKey(defect, scope, "audit-checkpoint"))
        keys.forEach { tx.memory().remove(it) }
    }

    override fun archive(tx: Transaction, scope: TransactionScope, throughAuditId: UUID) {
        if (defect == Defect.ARCHIVE_DROPS_RECORDS) cut(tx, scope, throughAuditId, extra = 0)
    }

    override fun remove(tx: Transaction, scope: TransactionScope, throughAuditId: UUID) {
        if (defect == Defect.REMOVE_NOTHING) return
        cut(tx, scope, throughAuditId, extra = if (defect == Defect.REMOVE_BEYOND) 1 else 0)
    }

    /** Entfernt den Anfang der Kette bis einschließlich [throughAuditId]; bei [Defect.IGNORES_TENANT_WRITE] in jeder. */
    private fun cut(tx: Transaction, scope: TransactionScope, throughAuditId: UUID, extra: Int) {
        val keys = if (defect == Defect.IGNORES_TENANT_WRITE) tx.memory().entries("audit").keys
        else listOf(auditKey(defect, scope))
        for (key in keys) {
            val all = (tx.memory().get(key) as List<*>?).orEmpty().filterIsInstance<AuditRecord>()
            val index = all.indexOfFirst { it.event.draft.auditId == throughAuditId }
            if (index >= 0) tx.memory().put(key, all.drop(index + 1 + extra))
        }
    }
}
