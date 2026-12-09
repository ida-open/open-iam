package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID

internal class AuditRecordChecks(
    private val scope: TransactionScope,
    private val installationId: String,
    private val root: String,
    private val checkpoints: List<CheckedAuditCheckpoint>,
    private val findings: MutableList<Finding>,
) {
    private val byHead = checkpoints.groupBy { it.checkpoint.headAuditId }
    private var firstPreviousHash: String? = null
    private var previousHash: String? = null
    private var position = 0L

    var firstId: UUID? = null
        private set
    var lastId: UUID? = null
        private set
    var unprotectedFrom: UUID? = null
        private set

    fun accept(row: AuditVerificationRecord) {
        val auditId = row.auditId
        if (firstId == null) firstId = auditId
        lastId?.let { previous -> byHead[previous]?.forEach { it.nextAuditId = auditId } }
        position++
        val contentValid = when (row) {
            is AuditVerificationRecord.Readable -> acceptReadable(row.record.event)
            is AuditVerificationRecord.Damaged -> {
                findings += Finding(FindingCode.HASH_MISMATCH, auditId = auditId)
                previousHash = null
                false
            }
        }
        lastId = auditId
        byHead[auditId]?.forEach { checkpoint ->
            checkpoint.position = position
            val storedHashMatches = previousHash == checkpoint.checkpoint.headHash
            checkpoint.headMatches = contentValid && storedHashMatches
            if (row is AuditVerificationRecord.Readable && !storedHashMatches) {
                findings += checkpoint.checkpoint.finding(FindingCode.CHECKPOINT_HEAD_MISMATCH)
            }
        }
    }

    private fun acceptReadable(event: AuditEvent): Boolean {
        val auditId = event.draft.auditId
        if (position == 1L) firstPreviousHash = event.previousHash
        val expected = previousHash
        val inScope = belongsToChain(event)
        if (!inScope || (expected != null && event.previousHash != expected)) {
            findings += Finding(FindingCode.CHAIN_BROKEN, auditId = auditId)
        }
        val hashValid = eventHashMatches(event)
        if (!hashValid) {
            findings += Finding(FindingCode.HASH_MISMATCH, auditId = auditId)
        }
        previousHash = event.eventHash
        return inScope && hashValid
    }

    fun finish(head: AuditHead) {
        val hash = previousHash
        if (head.auditId != lastId || ((hash != null || lastId == null) && head.eventHash != hash)) {
            findings += Finding(FindingCode.CHAIN_BROKEN, auditId = head.auditId ?: lastId)
        }
        val anchor = checkpoints.lastOrNull { it.signed }?.checkpoint?.anchorHash ?: root
        if (firstPreviousHash != null && firstPreviousHash != anchor) {
            findings += Finding(FindingCode.CHAIN_BROKEN, auditId = firstId)
        }
        val protection = protectedHead()
        unprotectedFrom = if (protection == null) firstId else protection.nextAuditId
    }

    private fun protectedHead(): CheckedAuditCheckpoint? {
        var lastPosition = 0L
        var protection: CheckedAuditCheckpoint? = null
        val latest = checkpoints.lastOrNull()
        for (entry in checkpoints) {
            val current = entry.position
            val misplaced = if (current == null) lastPosition > 0 || entry === latest else current < lastPosition
            if (misplaced) {
                findings += entry.checkpoint.finding(FindingCode.CHECKPOINT_HEAD_MISMATCH)
            }
            if (current != null && !misplaced && entry.signed && entry.headMatches) {
                lastPosition = current
                protection = entry
            }
        }
        return protection
    }

    private fun belongsToChain(event: AuditEvent): Boolean = when (scope) {
        is TransactionScope.Tenant -> event.draft.tenantId == scope.tenantId
        TransactionScope.Installation -> event.draft.installationId == installationId
    }

    private fun eventHashMatches(event: AuditEvent): Boolean = try {
        event.eventHash == ChainedAuditWriter.eventHash(event.draft, event.previousHash)
    } catch (_: IllegalArgumentException) {
        false
    }
}
