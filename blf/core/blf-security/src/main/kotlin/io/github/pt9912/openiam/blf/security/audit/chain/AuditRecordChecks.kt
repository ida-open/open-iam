package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID

internal class AuditRecordChecks(
    private val scope: TransactionScope,
    private val installationId: String,
    root: String,
    private val checkpoints: List<CheckedAuditCheckpoint>,
    private val findings: MutableList<Finding>,
) {
    private val byHead = checkpoints.groupBy { it.checkpoint.headAuditId }
    private val latest = checkpoints.lastOrNull()
    private var previousHash = checkpoints.lastOrNull { it.signed }?.checkpoint?.anchorHash ?: root
    private var position = 0L

    var firstId: UUID? = null
        private set
    var lastId: UUID? = null
        private set
    var unprotectedFrom: UUID? = null
        private set

    fun accept(record: AuditRecord) {
        val event = record.event
        val auditId = event.draft.auditId
        if (firstId == null) firstId = auditId
        if (unprotectedFrom == null && (latest == null || latest.position != null)) unprotectedFrom = auditId
        position++
        if (!belongsToChain(event) || event.previousHash != previousHash) {
            findings += Finding(FindingCode.CHAIN_BROKEN, auditId = auditId)
        }
        if (!eventHashMatches(event)) {
            findings += Finding(FindingCode.HASH_MISMATCH, auditId = auditId)
        }
        lastId = auditId
        previousHash = event.eventHash
        byHead[auditId]?.forEach { checkpoint ->
            checkpoint.position = position
            if (event.eventHash != checkpoint.checkpoint.headHash) {
                findings += checkpoint.checkpoint.finding(FindingCode.CHECKPOINT_HEAD_MISMATCH)
            }
        }
    }

    fun finish(head: AuditHead) {
        val hash = previousHash.takeIf { lastId != null }
        if (head.auditId != lastId || head.eventHash != hash) {
            findings += Finding(FindingCode.CHAIN_BROKEN, auditId = head.auditId ?: lastId)
        }
        var lastPosition = 0L
        checkpoints.forEach { entry ->
            val current = entry.position
            val misplaced = if (current == null) lastPosition > 0 || entry === latest else current < lastPosition
            if (misplaced) {
                findings += entry.checkpoint.finding(FindingCode.CHECKPOINT_HEAD_MISMATCH)
            }
            if (current != null) lastPosition = maxOf(lastPosition, current)
        }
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
