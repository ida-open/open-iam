package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Duration
import java.time.Instant
import java.util.TreeSet
import java.util.UUID

internal class CheckedAuditCheckpoint(val checkpoint: AuditCheckpoint, val signed: Boolean, val key: AuditSigningKey?) {
    var position: Long? = null
    var nextAuditId: UUID? = null
    var headMatches = false
}

internal class AuditCheckpointChecks(
    private val tenantId: TenantId?,
    private val signingInterval: Duration,
    private val findings: MutableList<Finding>,
) {
    fun check(
        checkpoints: List<AuditVerificationCheckpoint>,
        keys: List<AuditSigningKey>,
        lastKnownSequence: Long?,
        deletedAt: Instant?,
    ): List<CheckedAuditCheckpoint> {
        val scopedKeys = keys.filter { it.tenantId == tenantId }.groupBy { it.keyId }
        val checked = mutableListOf<CheckedAuditCheckpoint>()
        var previous: AuditCheckpoint? = null
        var previousSequence = 0L
        for (row in checkpoints) {
            when (row) {
                is AuditVerificationCheckpoint.Readable -> {
                    val checkpoint = row.checkpoint
                    val entry = checkSignature(checkpoint, scopedKeys[checkpoint.keyId].orEmpty())
                    checkSequence(entry, previousSequence)
                    previous?.let { checkOverdue(checkpoint, it, deletedAt) }
                    previous = checkpoint
                    checked += entry
                }
                is AuditVerificationCheckpoint.Damaged -> {
                    findings += Finding(FindingCode.CHECKPOINT_SIGNATURE_INVALID, row.sequence)
                    if (!nextSequence(previousSequence, row.sequence)) {
                        findings += Finding(FindingCode.CHECKPOINT_SEQUENCE_GAP, row.sequence)
                    }
                    previous = null
                }
            }
            previousSequence = row.sequence
        }
        checkNewest(lastKnownSequence, previousSequence)
        checkCompromiseWindows(checked)
        return checked
    }

    private fun checkSignature(checkpoint: AuditCheckpoint, matches: List<AuditSigningKey>): CheckedAuditCheckpoint {
        val key = matches.singleOrNull()
        val data = try {
            AuditCheckpointSignatures.bytes(checkpoint)
        } catch (_: IllegalArgumentException) {
            null
        }
        val failure = when {
            data == null || checkpoint.tenantId != tenantId -> FindingCode.CHECKPOINT_SIGNATURE_INVALID
            matches.isEmpty() -> FindingCode.CHECKPOINT_KEY_UNKNOWN
            key == null || !AuditCheckpointSignatures.verifies(checkpoint, key, data) ->
                FindingCode.CHECKPOINT_SIGNATURE_INVALID
            else -> null
        }
        failure?.let { findings.add(checkpoint.finding(it)) }
        return CheckedAuditCheckpoint(checkpoint, failure == null, key)
    }

    private fun checkSequence(entry: CheckedAuditCheckpoint, previous: Long) {
        val checkpoint = entry.checkpoint
        val sequence = checkpoint.sequence
        val next = nextSequence(previous, sequence)
        val gap = checkpoint.gap
        val validGap = entry.signed && gap != null && sequence > previous && sequence > 0 &&
            gap.fromSequence == previous + 1 && gap.from <= gap.to &&
            (gap.toSequence == sequence - 1 || (next && gap.toSequence < sequence))
        if (validGap) {
            checkNotNull(gap)
            findings += checkpoint.finding(FindingCode.RESTORE_GAP, gap.from, gap.to)
        } else if (!next || sequence <= 0 || gap != null) {
            findings += checkpoint.finding(FindingCode.CHECKPOINT_SEQUENCE_GAP)
        }
    }

    private fun nextSequence(previous: Long, sequence: Long): Boolean =
        previous < Long.MAX_VALUE && sequence > 0 && sequence == previous + 1

    private fun checkOverdue(checkpoint: AuditCheckpoint, previous: AuditCheckpoint, deletedAt: Instant?) {
        val end = deletedAt?.let { minOf(it, checkpoint.signedAt) } ?: checkpoint.signedAt
        if (Duration.between(previous.signedAt, end) > signingInterval) {
            findings += checkpoint.finding(FindingCode.CHECKPOINT_OVERDUE, previous.signedAt, end)
        }
    }

    private fun checkNewest(lastKnown: Long?, newest: Long) {
        if (lastKnown != null && lastKnown > newest) {
            findings += Finding(FindingCode.CHECKPOINT_NEWEST_MISSING, lastKnown)
        }
    }

    private fun checkCompromiseWindows(checked: List<CheckedAuditCheckpoint>) {
        val signed = checked.filter { it.signed }
        val trustedTimes = signed.filterNot(::isCompromised).mapTo(TreeSet()) { it.checkpoint.signedAt }
        val windows = mutableListOf<Finding>()
        var nextTrusted: Instant? = null
        for (entry in signed.asReversed()) {
            if (isCompromised(entry)) {
                val compromise = checkNotNull(entry.key?.compromisedFrom)
                windows += entry.checkpoint.finding(
                    FindingCode.KEY_COMPROMISED_WINDOW, trustedTimes.lower(compromise), nextTrusted,
                )
            } else {
                nextTrusted = entry.checkpoint.signedAt
            }
        }
        findings.addAll(windows.asReversed())
    }

    private fun isCompromised(entry: CheckedAuditCheckpoint): Boolean =
        entry.key?.compromisedFrom?.let { entry.checkpoint.signedAt >= it } == true
}

internal fun AuditCheckpoint.finding(code: FindingCode, from: Instant? = null, to: Instant? = null): Finding =
    Finding(code, sequence, headAuditId, from, to)
