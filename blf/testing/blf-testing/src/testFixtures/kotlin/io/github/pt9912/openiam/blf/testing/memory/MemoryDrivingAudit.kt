package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.AuditCheckpointFixture
import io.github.pt9912.openiam.blf.testing.AuditLogContract
import io.github.pt9912.openiam.blf.testing.auditDraft
import io.github.pt9912.openiam.blf.testing.auditTenant
import io.github.pt9912.openiam.blf.testing.contractId
import java.security.MessageDigest
import java.security.Signature
import java.time.Instant
import java.util.Base64
import java.util.UUID

/** Gemeinsamer Bestand des Driving-Doubles und unabhängige Lesemittel auf festgeschriebenen Datensätzen. */
internal class MemoryDrivingAudit : AuditCheckpointFixture {
    private val database = MemoryDatabase()
    private val unitOfWork = MemoryUnitOfWork(database)
    private val log = MemoryAuditLog(database, AuditLogContract.INSTALLATION)
    private val store = MemoryAuditChainStore(database)
    private val states = mutableMapOf<TenantId, TenantState>()
    private val keys = MemoryAuditKeys(null)
    private val installedKeys = mutableSetOf<TransactionScope>()
    private var nextId = 50_000L

    override fun tenant(tenantId: TenantId, state: TenantState) {
        states[tenantId] = state
    }

    fun missingTenants() = transact(TransactionScope.Installation) { tx ->
        store.chainTenantIds(tx).map(::TenantId).filterNot(states::containsKey)
    }

    fun state(tenantId: TenantId) = states[tenantId] ?: throw BlfException(ErrorCode.TENANT_UNKNOWN)

    override fun chain(scope: TransactionScope) = log.reader.chain(scope)

    override fun archive(scope: TransactionScope) = chain(scope).filter { record ->
        database.committedValue(archiveKey(scope, record.event.draft.auditId)) != null
    }

    fun <T> transact(scope: TransactionScope, work: (Transaction) -> T): T = unitOfWork.execute(scope, work)

    fun records(tx: Transaction, scope: TransactionScope) = store.records(tx, scope, null, Int.MAX_VALUE)

    override fun append(draft: AuditEventDraft, committedAt: Instant, archived: Boolean): AuditRecord {
        val scope = draft.tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
        return transact(scope) { tx ->
            val record = append(tx, scope, draft, committedAt)
            if (archived) archiveThrough(tx, scope, draft.auditId)
            record
        }
    }

    fun append(tx: Transaction, scope: TransactionScope, draft: AuditEventDraft, committedAt: Instant): AuditRecord =
        log.append(tx, scope) { head ->
            val previousHash = head.eventHash ?: root(scope)
            AuditRecord(AuditEvent(draft, previousHash, digest(draft, previousHash)), committedAt)
        }

    fun nextDraft(scope: TransactionScope, now: Instant): AuditEventDraft = auditDraft(nextId++, scope, now)

    fun archiveThrough(tx: Transaction, scope: TransactionScope, id: UUID) {
        store.archive(tx, scope, id)
        val prefix = records(tx, scope).takeWhile { it.event.draft.auditId != id }
        (prefix.map { it.event.draft.auditId } + id).forEach { tx.memory().put(archiveKey(scope, it), true) }
    }

    fun removeThrough(tx: Transaction, scope: TransactionScope, id: UUID) {
        val prefix = records(tx, scope).takeWhile { it.event.draft.auditId != id }
        store.remove(tx, scope, id)
        (prefix.map { it.event.draft.auditId } + id).forEach { tx.memory().remove(archiveKey(scope, it)) }
    }

    private fun archiveKey(scope: TransactionScope, id: UUID) = Key("driving-audit-archive", scope.auditTenant()?.value, id)

    override fun checkpoints(scope: TransactionScope) = transact(scope) { store.checkpoints(it, scope) }

    fun loseLatestCheckpointAndTail(scope: TransactionScope, loseAllCheckpoints: Boolean) = transact(scope) { tx ->
        val checkpoints = store.checkpoints(tx, scope)
        val all = records(tx, scope)
        val lastProtected = all.indexOfFirst { it.event.draft.auditId == checkpoints.last().headAuditId }
        val retained = all.take(lastProtected + 1)
        loseRecords(tx, scope, all.drop(retained.size))
        val head = retained.last().event
        tx.memory().put(auditKey(null, scope, "audit-head"), AuditHead(head.draft.auditId, head.eventHash))
        val retainedCheckpoints = if (loseAllCheckpoints) emptyList() else checkpoints.dropLast(1)
        tx.memory().put(auditKey(null, scope, "audit-checkpoint"), retainedCheckpoints)
    }

    fun loseRecords(tx: Transaction, scope: TransactionScope, lost: List<AuditRecord>) {
        val retained = records(tx, scope) - lost.toSet()
        lost.forEach { tx.memory().remove(archiveKey(scope, it.event.draft.auditId)) }
        tx.memory().put(auditKey(null, scope), retained)
    }

    fun removeAllCheckpoints(tx: Transaction, scope: TransactionScope) = store.removeCheckpoints(tx, scope)

    override fun appendCheckpoint(
        scope: TransactionScope, signedAt: Instant, head: AuditHead?, archived: Boolean,
    ): AuditCheckpoint =
        transact(scope) { tx ->
            val anchor = records(tx, scope).first().event.previousHash
            val checkpoint = appendCheckpoint(tx, scope, signedAt, anchor, head)
            if (archived) archiveThrough(tx, scope, records(tx, scope).last().event.draft.auditId)
            checkpoint
        }

    fun appendCheckpoint(
        tx: Transaction, scope: TransactionScope, now: Instant, anchor: String, head: AuditHead? = null,
    ): AuditCheckpoint {
        val latest = store.checkpoints(tx, scope).lastOrNull()
        val chainHead = head ?: store.lockHead(tx, scope)
        val unsigned = AuditCheckpoint(scope.auditTenant(), (latest?.sequence ?: 0L) + 1L,
            requireNotNull(chainHead.auditId), requireNotNull(chainHead.eventHash), anchor, now, KEY_ID, null, "")
        val checkpoint = signed(scope, unsigned)
        store.saveCheckpoint(tx, scope, checkpoint)
        append(tx, scope, nextDraft(scope, now).copy(actor = Actor("system", "audit-checkpoint"),
            action = "AUDIT_CHECKPOINT", outcome = "EXECUTED", reasonCode = null,
            objectRef = ObjectRef("AUDIT_CHAIN", null, scope.auditTenant()?.value ?: AuditLogContract.INSTALLATION,
                checkpoint.sequence)), now)
        return checkpoint
    }

    fun isSigned(scope: TransactionScope, checkpoint: AuditCheckpoint): Boolean {
        val key = keys.keys(scope).firstOrNull { it.keyId == checkpoint.keyId } ?: return false
        return Signature.getInstance("Ed25519").run {
            initVerify(key.publicKey)
            update(signedFields(checkpoint))
            verify(Base64.getUrlDecoder().decode(checkpoint.signature))
        }
    }

    private fun signed(scope: TransactionScope, unsigned: AuditCheckpoint): AuditCheckpoint {
        if (installedKeys.add(scope)) keys.introduce(scope, KEY_ID, AuditKeyAlgorithm.ED25519, Instant.EPOCH, null)
        return unsigned.copy(signature = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(keys.sign(scope, KEY_ID, signedFields(unsigned))))
    }

    // Der Testbestand signiert seine eigene Darstellung; das kanonische Format gehört zur Umsetzung.
    private fun signedFields(checkpoint: AuditCheckpoint) = checkpoint.copy(signature = "").toString().toByteArray()

    fun expectedHash(event: AuditEvent) = digest(event.draft, event.previousHash)

    private fun digest(draft: AuditEventDraft, previousHash: String) = sha256("$draft|$previousHash")

    private fun root(scope: TransactionScope) = sha256(scope.auditTenant()?.value ?: "installation:${AuditLogContract.INSTALLATION}")

    private fun sha256(value: String) = java.util.HexFormat.of().formatHex(
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray()),
    )

    private companion object {
        const val KEY_ID = "contract-audit-key"
    }
}
