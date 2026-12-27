package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditVerifier
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.testing.AuditCheckpointFixture
import io.github.pt9912.openiam.blf.testing.FixtureAuditVerifier
import io.github.pt9912.openiam.blf.testing.auditTenant
import java.time.Duration
import java.time.Instant

internal class MemoryAuditVerifier(
    private val defect: AuditDrivingDefect?,
    private val world: MemoryDrivingAudit = MemoryDrivingAudit(),
) : AuditVerifier, FixtureAuditVerifier, AuditCheckpointFixture by world {
    private val unloaded = mutableSetOf<TransactionScope>()
    private var lastPrepared: TransactionScope? = null

    override fun appendCheckpoint(
        scope: TransactionScope, signedAt: Instant, head: AuditHead?, archived: Boolean,
    ): AuditCheckpoint = world.appendCheckpoint(scope, signedAt, head, archived).also { lastPrepared = scope }

    override fun loseLatestCheckpointAndTail(scope: TransactionScope) = world.loseLatestCheckpointAndTail(
        scope, loseAllCheckpoints = defect == AuditDrivingDefect.VERIFY_SETUP_LOSES_EARLIER_CHECKPOINT,
    )

    override fun setVerificationKeysLoaded(scope: TransactionScope, loaded: Boolean) {
        if (loaded) unloaded -= scope else unloaded += scope
    }

    override fun verifyChain(tenantId: TenantId, lastKnownSequence: Long?): ChainVerification {
        val state = world.state(tenantId)
        if (state != TenantState.ACTIVE && defect == AuditDrivingDefect.VERIFY_ACTIVE_ONLY) {
            throw BlfException(ErrorCode.TENANT_UNKNOWN)
        }
        return verify(TransactionScope.Tenant(tenantId), lastKnownSequence)
    }

    override fun verifyInstallationChain(lastKnownSequence: Long?): ChainVerification =
        verify(TransactionScope.Installation, lastKnownSequence)

    private fun verify(scope: TransactionScope, lastKnown: Long?): ChainVerification {
        val tenant = if (scope == TransactionScope.Installation &&
            defect == AuditDrivingDefect.VERIFY_WRONG_INSTALLATION_SCOPE) TenantId("audit-example") else scope.auditTenant()
        if (scope in unloaded) return ChainVerification(tenant,
            if (defect == AuditDrivingDefect.VERIFY_OK_WITHOUT_KEYS) VerificationResult.OK
            else VerificationResult.NOT_EXECUTED)
        val storedScope = if (defect == AuditDrivingDefect.VERIFY_LAST_PREPARED_CHAIN) lastPrepared ?: scope else scope
        val records = world.chain(storedScope)
        val checkpoints = world.checkpoints(storedScope)
        val latest = checkpoints.lastOrNull()
        val problems = findings(storedScope, records, checkpoints, lastKnown).toMutableList()
        if (scope == TransactionScope.Installation && defect != AuditDrivingDefect.VERIFY_IGNORE_MISSING_TENANT) {
            world.missingTenants().forEach { problems.add(Finding(FindingCode.TENANT_RECORD_MISSING, tenantId = it)) }
        }
        return ChainVerification(tenant, result(problems), records.firstOrNull()?.event?.draft?.auditId,
            records.lastOrNull()?.event?.draft?.auditId, unprotected(records, latest), problems)
    }

    private fun result(problems: List<Finding>): VerificationResult {
        val noticeAsOk = defect == AuditDrivingDefect.VERIFY_NOTICE_AS_OK &&
            problems.all { it.severity == FindingSeverity.NOTICE }
        return if (problems.isEmpty() || noticeAsOk) VerificationResult.OK else VerificationResult.FINDINGS
    }

    private fun unprotected(records: List<AuditRecord>, latest: AuditCheckpoint?) =
        if (defect == AuditDrivingDefect.VERIFY_WRONG_UNPROTECTED) records.lastOrNull()?.event?.draft?.auditId
        else records.getOrNull(records.indexOfFirst { it.event.draft.auditId == latest?.headAuditId } + 1)
            ?.event?.draft?.auditId

    private fun findings(
        scope: TransactionScope, records: List<AuditRecord>, checkpoints: List<AuditCheckpoint>, lastKnown: Long?,
    ): List<Finding> = buildList {
        var previous = checkpoints.lastOrNull()?.anchorHash ?: records.firstOrNull()?.event?.previousHash
        records.forEach { record ->
            val event = record.event
            if (event.previousHash != previous) add(Finding(FindingCode.CHAIN_BROKEN, auditId = event.draft.auditId))
            if (event.eventHash != world.expectedHash(event)) add(Finding(FindingCode.HASH_MISMATCH,
                auditId = event.draft.auditId))
            previous = event.eventHash
        }
        checkpoints.mapNotNullTo(this) { inspectCheckpoint(scope, records, it) }
        checkpoints.zipWithNext().filter { (before, after) ->
            Duration.between(before.signedAt, after.signedAt) > Duration.ofHours(24)
        }.forEach { (before, after) ->
            add(Finding(FindingCode.CHECKPOINT_OVERDUE, windowFrom = before.signedAt, windowTo = after.signedAt))
        }
        val latest = checkpoints.lastOrNull()?.sequence ?: 0L
        if (lastKnown != null && lastKnown > latest && defect != AuditDrivingDefect.VERIFY_SKIP_LATEST) {
            add(Finding(FindingCode.CHECKPOINT_NEWEST_MISSING, lastKnown))
        }
    }

    private fun inspectCheckpoint(scope: TransactionScope, records: List<AuditRecord>, checkpoint: AuditCheckpoint): Finding? {
        if (!world.isSigned(scope, checkpoint)) return Finding(FindingCode.CHECKPOINT_SIGNATURE_INVALID, checkpoint.sequence)
        val stored = records.firstOrNull { it.event.draft.auditId == checkpoint.headAuditId }?.event ?: return null
        if (defect != AuditDrivingDefect.VERIFY_SKIP_HEAD && stored.eventHash != checkpoint.headHash) {
            return Finding(FindingCode.CHECKPOINT_HEAD_MISMATCH, checkpoint.sequence, checkpoint.headAuditId)
        }
        return null
    }
}
