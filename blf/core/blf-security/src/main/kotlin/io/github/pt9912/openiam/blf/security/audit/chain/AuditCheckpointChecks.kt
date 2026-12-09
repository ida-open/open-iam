package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Duration
import java.time.Instant

internal class CheckedAuditCheckpoint(val checkpoint: AuditCheckpoint, val signed: Boolean, val key: AuditSigningKey?) {
    var position: Long? = null
}

internal class AuditCheckpointChecks(
    private val tenantId: TenantId?,
    private val signingInterval: Duration,
    private val findings: MutableList<Finding>,
) {
    fun check(
        checkpoints: List<AuditCheckpoint>,
        keys: List<AuditSigningKey>,
        lastKnownSequence: Long?,
        deletedAt: Instant?,
    ): List<CheckedAuditCheckpoint> {
        val scopedKeys = keys.filter { it.tenantId == tenantId }.groupBy { it.keyId }
        val checked = checkpoints.map { checkSignature(it, scopedKeys[it.keyId].orEmpty()) }
        var previous: AuditCheckpoint? = null
        val gaps = mutableListOf<AuditGap>()
        for (entry in checked) {
            val checkpoint = entry.checkpoint
            checkSequence(entry, previous?.sequence ?: 0L)?.let(gaps::add)
            previous?.let { checkOverdue(checkpoint, it, deletedAt) }
            previous = checkpoint
        }
        checkNewest(lastKnownSequence, previous, gaps)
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

    private fun checkSequence(entry: CheckedAuditCheckpoint, previous: Long): AuditGap? {
        val checkpoint = entry.checkpoint
        val sequence = checkpoint.sequence
        val next = previous < Long.MAX_VALUE && sequence == previous + 1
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
        return gap.takeIf { validGap }
    }

    private fun checkOverdue(checkpoint: AuditCheckpoint, previous: AuditCheckpoint, deletedAt: Instant?) {
        val end = deletedAt?.let { minOf(it, checkpoint.signedAt) } ?: checkpoint.signedAt
        if (Duration.between(previous.signedAt, end) > signingInterval) {
            findings += checkpoint.finding(FindingCode.CHECKPOINT_OVERDUE, previous.signedAt, end)
        }
    }

    private fun checkNewest(lastKnown: Long?, newest: AuditCheckpoint?, gaps: List<AuditGap>) {
        if (lastKnown != null && lastKnown > (newest?.sequence ?: 0L) &&
            gaps.none { lastKnown in it.fromSequence..it.toSequence }
        ) {
            findings += Finding(FindingCode.CHECKPOINT_NEWEST_MISSING, lastKnown)
        }
    }

    private fun checkCompromiseWindows(checked: List<CheckedAuditCheckpoint>) {
        val signed = checked.filter { it.signed }
        val replacements = mutableMapOf<String, Instant>()
        val queued = mutableListOf<CheckedAuditCheckpoint>()
        for (entry in signed) {
            if (isCompromised(entry)) {
                queued += entry
            } else {
                reportCompromised(queued, replacements, entry)
                replacements[entry.checkpoint.keyId] = entry.checkpoint.signedAt
            }
        }
        reportCompromised(queued, replacements, null)
    }

    private fun isCompromised(entry: CheckedAuditCheckpoint): Boolean =
        entry.key?.compromisedFrom?.let { entry.checkpoint.signedAt >= it } == true

    private fun reportCompromised(
        queued: MutableList<CheckedAuditCheckpoint>,
        replacements: Map<String, Instant>,
        trusted: CheckedAuditCheckpoint?,
    ) {
        for (entry in queued) {
            val key = checkNotNull(entry.key)
            val compromise = checkNotNull(key.compromisedFrom)
            val start = replacements.values.filter { it < compromise }.maxOrNull()
            findings += entry.checkpoint.finding(
                FindingCode.KEY_COMPROMISED_WINDOW, start, trusted?.checkpoint?.signedAt,
            )
        }
        queued.clear()
    }
}

internal fun AuditCheckpoint.finding(code: FindingCode, from: Instant? = null, to: Instant? = null): Finding =
    Finding(code, sequence, headAuditId, from, to)
