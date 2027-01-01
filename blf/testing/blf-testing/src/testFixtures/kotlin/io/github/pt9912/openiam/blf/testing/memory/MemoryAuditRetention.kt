package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditRetention
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.RetentionFinding
import io.github.pt9912.openiam.blf.api.RetentionReport
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.AuditCheckpointFixture
import io.github.pt9912.openiam.blf.testing.FixtureAuditRetention
import io.github.pt9912.openiam.blf.testing.auditTime
import java.time.Instant
import java.time.ZoneOffset

internal class MemoryAuditRetention(
    private val defect: AuditDrivingDefect?,
    private val world: MemoryDrivingAudit = MemoryDrivingAudit(),
) : AuditRetention, FixtureAuditRetention, AuditCheckpointFixture by world {
    private data class Candidate(val archiving: List<AuditRecord>, val removing: List<AuditRecord>)

    private val verifier = MemoryAuditVerifier(null, world)
    private val signingUnavailable = mutableSetOf<TransactionScope>()
    private var now = auditTime
    private var onlineMonths = 12
    private var archiveMonths: Int? = null

    override fun retention(now: Instant, onlineMonths: Int, archiveMonths: Int?) {
        this.now = now
        this.onlineMonths = onlineMonths
        this.archiveMonths = archiveMonths
    }

    override fun setSigningAvailable(scope: TransactionScope, available: Boolean) {
        if (available) signingUnavailable -= scope else signingUnavailable += scope
    }

    override fun run(tenantId: TenantId): RetentionReport {
        refuseActivity()
        val state = world.state(tenantId)
        val scope = TransactionScope.Tenant(tenantId)
        val records = world.chain(scope)
        val candidates = candidates(scope, records)
        if (state == TenantState.DELETED && records.isNotEmpty() && records.size == candidates.removing.size &&
            defect != AuditDrivingDefect.RETAIN_KEEP_DELETED) return removeDeleted(scope, records)
        return retain(scope, records, candidates)
    }

    override fun runInstallation(): RetentionReport {
        refuseActivity()
        val scope = TransactionScope.Installation
        val records = world.chain(scope)
        return retain(scope, records, candidates(scope, records))
    }

    private fun candidates(scope: TransactionScope, records: List<AuditRecord>): Candidate {
        val onlineCut = cutoff(onlineMonths)
        val archiveCut = archiveMonths?.let(::cutoff)
        val priorArchive = world.archive(scope).toSet()
        val archiving = records.takeWhile { it.appendedAt <= onlineCut }.filterNot { it in priorArchive }
        val removing = records.takeWhile { archiveCut != null && it.appendedAt <= archiveCut }
        return Candidate(archiving, removing)
    }

    private fun cutoff(months: Int) = now.atOffset(ZoneOffset.UTC).minusMonths(months.toLong()).toInstant()

    private fun retain(scope: TransactionScope, records: List<AuditRecord>, candidates: Candidate): RetentionReport {
        if (scope in signingUnavailable) return unsigned(scope, candidates)
        val oldHead = records.lastOrNull()?.event
        world.transact(scope) { tx -> writeRetention(tx, scope, records, candidates) }
        val verified = verify(scope)
        return RetentionReport(candidates.archiving.size.toLong(), candidates.removing.size.toLong(), verification =
            if (defect == AuditDrivingDefect.RETAIN_CHECKS_OLD_HEAD) verified.copy(checkedToAuditId = oldHead?.draft?.auditId)
            else verified)
    }

    private fun writeRetention(tx: Transaction, scope: TransactionScope, records: List<AuditRecord>, due: Candidate) {
        val oldHead = records.lastOrNull()?.event
        val prefix = if (defect == AuditDrivingDefect.RETAIN_DELETE_UNEXPIRED && due.removing.isNotEmpty())
            records.take(due.removing.size + 1) else due.removing
        due.archiving.lastOrNull()?.let { world.archiveThrough(tx, scope, it.event.draft.auditId) }
        prefix.lastOrNull()?.let { world.removeThrough(tx, scope, it.event.draft.auditId) }
        val draft = world.nextDraft(scope, now)
        world.append(tx, scope, draft.copy(actor = ACTOR, action = "AUDIT_RETENTION", outcome = "EXECUTED",
            reasonCode = null, objectRef = ObjectRef("RETENTION_RUN", null, draft.auditId.toString(), null)), now)
        val anchor = if (defect == AuditDrivingDefect.RETAIN_WRONG_ANCHOR && due.removing.isNotEmpty())
            records.first().event.previousHash else world.records(tx, scope).first().event.previousHash
        val wrongHead = if (defect == AuditDrivingDefect.RETAIN_WRONG_HEAD && oldHead != null)
            AuditHead(oldHead.draft.auditId, oldHead.eventHash) else null
        world.appendCheckpoint(tx, scope, now, anchor, wrongHead)
        if (defect == AuditDrivingDefect.RETAIN_DELETE_OUTSIDE_PREFIX) {
            val laterExpired = archiveMonths?.let(::cutoff)?.let { cut ->
                records.drop(prefix.size).filter { it.appendedAt <= cut }
            }.orEmpty()
            world.loseRecords(tx, scope, laterExpired)
        }
    }

    private fun unsigned(scope: TransactionScope, due: Candidate): RetentionReport {
        if (defect == AuditDrivingDefect.RETAIN_DELETE_WITHOUT_KEY) world.transact(scope) { tx ->
            due.removing.lastOrNull()?.let { world.removeThrough(tx, scope, it.event.draft.auditId) }
        }
        if (defect == AuditDrivingDefect.RETAIN_ARCHIVE_YOUNG_WITHOUT_KEY) world.transact(scope) { tx ->
            world.chain(scope).lastOrNull()?.let { world.archiveThrough(tx, scope, it.event.draft.auditId) }
        }
        val verification = if (defect == AuditDrivingDefect.RETAIN_VERIFY_WITHOUT_COMMIT) verify(scope) else null
        return RetentionReport(0, 0, RetentionFinding.CHECKPOINT_SIGNING_UNAVAILABLE, verification)
    }

    private fun removeDeleted(scope: TransactionScope.Tenant, records: List<AuditRecord>): RetentionReport {
        val installation = TransactionScope.Installation
        val sequence = world.checkpoints(scope).last().sequence
        world.transact(installation) { tx ->
            world.removeThrough(tx, scope, records.last().event.draft.auditId)
            world.removeAllCheckpoints(tx, scope)
            if (defect != AuditDrivingDefect.RETAIN_NO_REMOVAL_RECORD) {
                val draft = world.nextDraft(installation, now).copy(actor = ACTOR, action = "AUDIT_CHAIN_REMOVED",
                    outcome = "EXECUTED", reasonCode = null,
                    objectRef = ObjectRef("AUDIT_CHAIN", null, scope.tenantId.value, sequence))
                world.append(tx, installation, draft, now)
            }
        }
        return RetentionReport(0, records.size.toLong())
    }

    private fun verify(scope: TransactionScope) = if (scope is TransactionScope.Tenant)
        verifier.verifyChain(scope.tenantId, null) else verifier.verifyInstallationChain(null)

    private companion object {
        val ACTOR = Actor("system", "audit-retention")
    }
}
