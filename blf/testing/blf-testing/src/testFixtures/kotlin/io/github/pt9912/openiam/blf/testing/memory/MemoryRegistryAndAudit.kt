package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCursorNotFound
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.AuditReader
import java.time.Instant
import java.util.UUID

/**
 * `TenantRegistry` im Speicher: Sperren auf dem Mandantensatz bis zum Ende der Transaktion; `insert` eines vorhandenen
 * Satzes ist `CONFLICT`; Geltungsraum nach SPEC-441 Nr. 3 f).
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
        var kept = tenant
        if (defect == Defect.REGISTRY_DROPS_LOCKS) kept = kept.copy(locks = emptyList())
        if (defect == Defect.REGISTRY_DROPS_SINCE) kept = kept.copy(since = Instant.EPOCH)
        if (defect == Defect.REGISTRY_DROPS_DELETION_DUE_AT) kept = kept.copy(deletionDueAt = null)
        if (defect == Defect.REGISTRY_DROPS_ERASURE_STARTED_AT) kept = kept.copy(erasureStartedAt = null)
        if (defect == Defect.REGISTRY_DROPS_KEY_DESTRUCTION_PENDING) kept = kept.copy(keyDestructionPending = null)
        if (defect == Defect.REGISTRY_DROPS_DESTROYED_KEYS) kept = kept.copy(recordedDestroyedKeys = null)
        if (defect == Defect.REGISTRY_SORTS_DESTROYED_KEYS) {
            kept = kept.copy(recordedDestroyedKeys = kept.recordedDestroyedKeys?.sorted())
        }
        return if (defect == Defect.CHANGES_VALUE) kept.copy(version = kept.version + 1) else kept
    }

    override fun insert(tx: Transaction, tenant: Tenant) {
        tx.requireSet(tenant.tenantId, Defect.REGISTRY_INSERT_FOREIGN_SET)
        tx.memory().lock(key(tenant.tenantId), LockMode.EXCLUSIVE)
        if (tx.memory().get(key(tenant.tenantId)) != null && defect != Defect.REGISTRY_INSERT_OVERWRITES) {
            throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
        }
        tx.memory().put(key(tenant.tenantId), stored(tenant))
    }

    override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean {
        tx.requireSet(tenant.tenantId, Defect.REGISTRY_UPDATE_FOREIGN_SET)
        val current = tx.memory().get(key(tenant.tenantId)) as Tenant? ?: return false
        if (current.version != expectedVersion && defect != Defect.STALE_VERSION_ACCEPTED) return false
        val next = stored(tenant)
        tx.memory().put(key(tenant.tenantId),
            if (defect == Defect.REGISTRY_UPDATE_KEEPS_OPTIONALS) keep(current, next) else next)
        return true
    }

    private fun keep(current: Tenant, next: Tenant) = next.copy(
        deletionDueAt = next.deletionDueAt ?: current.deletionDueAt,
        erasureStartedAt = next.erasureStartedAt ?: current.erasureStartedAt,
        keyDestructionPending = next.keyDestructionPending ?: current.keyDestructionPending,
        recordedDestroyedKeys = next.recordedDestroyedKeys ?: current.recordedDestroyedKeys,
    )

    override fun list(tx: Transaction, state: TenantState?): List<Tenant> {
        if (tx.scope != TransactionScope.Installation && defect != Defect.REGISTRY_LIST_IN_TENANT) {
            throw ScopeViolation()
        }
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
        else -> TransactionScope.Installation
    },
)

private fun Transaction.checkChainScope(defect: Defect?, scope: TransactionScope) {
    if (defect != Defect.SCOPE_NOT_CHECKED) requireChainScope(scope)
}

/**
 * `AuditLog` im Speicher: eine Kette je Geltungsraum, der Kopf bis zum Ende der Transaktion gesperrt. Der Kopf ist
 * ein eigener Bestand, den `append` fortschreibt und `AuditChainStore.remove` nicht ändert.
 */
class MemoryAuditLog(
    private val database: MemoryDatabase,
    private val installationId: String? = null,
) : AuditLog {
    private val defect = database.defect

    override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord {
        tx.checkChainScope(defect, scope)
        if (scope == TransactionScope.Installation && installationId == null) {
            throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
        }
        val key = auditKey(defect, scope)
        val headKey = auditKey(defect, scope, "audit-head")
        if (defect != Defect.HEAD_NOT_LOCKED) tx.memory().lock(key, LockMode.EXCLUSIVE)
        val chain = (tx.memory().get(key) as List<*>?).orEmpty().filterIsInstance<AuditRecord>()
        val head = tx.memory().get(headKey) as AuditHead? ?: AuditHead(null, null)
        val record = seal(head)
        if (defect != Defect.APPEND_FOREIGN_EVENT) requireOwnEvent(scope, record.event.draft)
        tx.memory().put(key, chain + record)
        tx.memory().put(headKey, AuditHead(record.event.draft.auditId, record.event.eventHash))
        return record
    }

    /** Das Ereignis gehört zur Kette von [scope]: der Mandant allein, oder die Installation ohne Mandant. */
    private fun requireOwnEvent(scope: TransactionScope, draft: AuditEventDraft) {
        val matches = when (scope) {
            is TransactionScope.Tenant -> draft.tenantId == scope.tenantId && draft.installationId == null
            TransactionScope.Installation -> draft.tenantId == null && draft.installationId != null &&
                (defect == Defect.APPEND_FOREIGN_INSTALLATION || draft.installationId == installationId)
        }
        if (!matches) throw ScopeViolation()
    }

    /** Lesemittel des Aufrufers: die festgeschriebene Kette je Geltungsraum. */
    val reader = AuditReader { scope ->
        (database.committedValue(auditKey(defect, scope)) as List<*>?).orEmpty().filterIsInstance<AuditRecord>()
    }
}

/**
 * `AuditChainStore` im Speicher über denselben Bestand wie [MemoryAuditLog]. Archiv und Online-Speicher sind ein
 * Bestand: `archive` ändert nicht, was `records` liefert.
 */
class MemoryAuditChainStore(private val database: MemoryDatabase) : AuditChainStore {
    private val defect = database.defect

    override fun chainTenantIds(tx: Transaction): List<String> {
        tx.checkChainScope(defect, TransactionScope.Installation)
        val memory = tx.memory()
        return buildSet {
            for (kind in listOf("audit", "audit-checkpoint", "audit-head")) {
                if (kind == "audit-checkpoint" && defect == Defect.CHAIN_IDS_SKIP_CHECKPOINTS) continue
                for ((key, value) in memory.entries(kind)) {
                    val populated = when (value) {
                        is AuditHead -> value.auditId != null
                        is List<*> -> value.isNotEmpty()
                        else -> false
                    }
                    if (populated && key.id is String) add(key.id)
                }
            }
        }.sorted()
    }

    private fun chain(tx: Transaction, scope: TransactionScope): List<AuditRecord> {
        if (defect == Defect.IGNORES_TENANT_READ) {
            return tx.memory().entries("audit").values.flatMap { (it as List<*>).filterIsInstance<AuditRecord>() }
        }
        return (tx.memory().get(auditKey(defect, scope)) as List<*>?).orEmpty().filterIsInstance<AuditRecord>()
    }

    override fun lockHead(tx: Transaction, scope: TransactionScope): AuditHead {
        tx.checkChainScope(defect, scope)
        if (defect != Defect.HEAD_NOT_LOCKED) tx.memory().lock(auditKey(defect, scope), LockMode.EXCLUSIVE)
        return readHead(tx, scope)
    }

    override fun readHead(tx: Transaction, scope: TransactionScope): AuditHead {
        tx.checkChainScope(defect, scope)
        if (defect == Defect.IGNORES_TENANT_READ) {
            val last = chain(tx, scope).lastOrNull()?.event
            return AuditHead(last?.draft?.auditId, last?.eventHash)
        }
        return tx.memory().get(auditKey(defect, scope, "audit-head")) as AuditHead? ?: AuditHead(null, null)
    }

    override fun records(tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int): List<AuditRecord> {
        tx.checkChainScope(defect, scope)
        val all = chain(tx, scope)
        val start = if (after == null || defect == Defect.RECORDS_IGNORE_AFTER) 0 else {
            val position = all.indexOfFirst { it.event.draft.auditId == after }
            if (position < 0 && defect != Defect.RECORDS_UNKNOWN_CURSOR_STARTS_OVER) throw AuditCursorNotFound()
            position + 1
        }
        val rest = all.drop(start)
        return if (defect == Defect.RECORDS_IGNORE_LIMIT) rest else rest.take(limit)
    }

    override fun checkpoints(tx: Transaction, scope: TransactionScope): List<AuditCheckpoint> {
        tx.checkChainScope(defect, scope)
        val stored = if (defect == Defect.IGNORES_TENANT_READ) {
            tx.memory().entries("audit-checkpoint").values
                .flatMap { (it as List<*>).filterIsInstance<AuditCheckpoint>() }
        } else {
            (tx.memory().get(auditKey(defect, scope, "audit-checkpoint")) as List<*>?).orEmpty()
                .filterIsInstance<AuditCheckpoint>()
        }
        return when (defect) {
            Defect.CHECKPOINTS_IN_SAVE_ORDER -> stored
            Defect.CHECKPOINTS_SORTED_AS_TEXT -> stored.sortedBy { it.sequence.toString() }
            else -> stored.sortedBy { it.sequence }
        }
    }

    override fun saveCheckpoint(tx: Transaction, scope: TransactionScope, checkpoint: AuditCheckpoint) {
        tx.checkChainScope(defect, scope)
        val expected = (scope as? TransactionScope.Tenant)?.tenantId
        if (checkpoint.tenantId != expected && defect != Defect.CHECKPOINT_TENANT_NOT_CHECKED) throw ScopeViolation()
        tx.memory().put(auditKey(defect, scope, "audit-checkpoint"), checkpoints(tx, scope) + checkpoint)
    }

    override fun removeCheckpoints(tx: Transaction, scope: TransactionScope) {
        tx.checkChainScope(defect, scope)
        val keys = if (defect == Defect.IGNORES_TENANT_WRITE) tx.memory().entries("audit-checkpoint").keys
        else listOf(auditKey(defect, scope, "audit-checkpoint"))
        keys.forEach { tx.memory().remove(it) }
    }

    override fun archive(tx: Transaction, scope: TransactionScope, throughAuditId: UUID) {
        tx.checkChainScope(defect, scope)
        requireKnown(tx, scope, throughAuditId)
        if (defect == Defect.ARCHIVE_DROPS_RECORDS) cut(tx, scope, throughAuditId, extra = 0)
    }

    override fun remove(tx: Transaction, scope: TransactionScope, throughAuditId: UUID) {
        tx.checkChainScope(defect, scope)
        requireKnown(tx, scope, throughAuditId)
        if (defect == Defect.REMOVE_NOTHING) return
        cut(tx, scope, throughAuditId, extra = if (defect == Defect.REMOVE_BEYOND) 1 else 0)
        if (defect == Defect.REMOVE_RESETS_HEAD) {
            val last = chain(tx, scope).lastOrNull()?.event
            tx.memory().put(
                auditKey(defect, scope, "audit-head"),
                AuditHead(last?.draft?.auditId, last?.eventHash),
            )
        }
    }

    /** Das Ereignis steht in der Kette von [scope]; sonst ein Programmfehler ohne Wirkung und ohne Kennung. */
    private fun requireKnown(tx: Transaction, scope: TransactionScope, auditId: UUID) {
        if (defect == Defect.UNKNOWN_THROUGH_ACCEPTED) return
        require(chain(tx, scope).any { it.event.draft.auditId == auditId }) {
            "das Ereignis steht nicht in der Kette"
        }
    }

    /** Entfernt den Anfang der Kette bis [throughAuditId]; mit [Defect.IGNORES_TENANT_WRITE] in jeder Kette. */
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
