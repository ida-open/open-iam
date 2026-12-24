package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.time.Instant
import java.util.Base64

/**
 * Erzeugt einen Prüfpunkt in der Transaktion des Aufrufers (SPEC-222 Nr. 2 d)): Kettenkopf sperren, signieren,
 * speichern und `AUDIT_CHECKPOINT` anfügen. Die Meldung nach dem Commit ist Sache des Aufrufers.
 */
internal class AuditCheckpointCreation(
    private val chain: AuditChainStore,
    private val audit: AuditWriter,
    private val keys: AuditKeyProvider,
    private val clock: Clock,
) {
    /**
     * `null`, wenn der Schlüssel nicht erreichbar ist: `keys` oder `sign` wirft, oder kein Schlüssel ist verwendbar
     * (SPEC-222 Nr. 3). Eine Zeichenkette außerhalb der signierten Form ist dagegen eine [IllegalArgumentException] vor
     * `sign`, und die Transaktion endet ohne Wirkung (SPEC-222 Nr. 2 c)).
     */
    fun create(tx: Transaction, chainId: AuditChainId, gap: AuditGap, correlationId: String): AuditCheckpoint? {
        val known = reachable { keys.keys(chainId.scope).toList() } ?: return null
        val now = clock.now()
        val key = signingKey(known, chainId.tenantId, now) ?: return null
        val head = chain.lockHead(tx, chainId.scope)
        val anchor = anchorHash(chain.verificationCheckpoints(tx, chainId.scope), known, chainId)
        val unsigned = AuditCheckpoint(
            chainId.tenantId, gap.toSequence + 1, checkNotNull(head.auditId), checkNotNull(head.eventHash), anchor,
            now, key.keyId, gap, signature = "",
        )
        val data = AuditCheckpointSignatures.bytes(unsigned)
        val signature = reachable { keys.sign(chainId.scope, key.keyId, data) } ?: return null
        val checkpoint = unsigned.copy(signature = Base64.getUrlEncoder().withoutPadding().encodeToString(signature))
        chain.saveCheckpoint(tx, chainId.scope, checkpoint)
        audit.append(tx, chainId.scope, listOf(
            chainId.event("AUDIT_CHECKPOINT", ACTOR, checkpoint.sequence, now, correlationId),
        ))
        return checkpoint
    }

    private fun <T : Any> reachable(call: () -> T): T? = try {
        call()
    } catch (_: Exception) {
        null
    }

    internal companion object {
        private val ACTOR = Actor("system", "audit-checkpoint")

        /** Der verwendbare Schlüssel des Geltungsraums mit dem spätesten `validFrom` (SPEC-458 Nr. 2). */
        fun signingKey(keys: List<AuditSigningKey>, tenantId: TenantId?, now: Instant): AuditSigningKey? = keys.filter {
            it.tenantId == tenantId && it.revokedAt == null && it.compromisedFrom == null &&
                it.validFrom <= now && it.validUntil?.isAfter(now) != false
        }.sortedWith(compareByDescending<AuditSigningKey> { it.validFrom }.thenBy { it.keyId }).firstOrNull()

        /**
         * Anker des jüngsten Prüfpunkts mit gültiger oder unbekannter Signatur, sonst die Kettenwurzel (SPEC-222 Nr. 5
         * (d)); ein beschädigter und einer mit ungültiger Signatur zählen nicht.
         */
        fun anchorHash(
            checkpoints: List<AuditVerificationCheckpoint>, keys: List<AuditSigningKey>, chainId: AuditChainId,
        ): String {
            val scoped = keys.filter { it.tenantId == chainId.tenantId }.groupBy { it.keyId }
            return checkpoints.asReversed().filterIsInstance<AuditVerificationCheckpoint.Readable>()
                .map { it.checkpoint }.firstOrNull {
                    val failure = AuditCheckpointSignatures.failure(it, chainId.tenantId, scoped[it.keyId].orEmpty())
                    failure == null || failure == FindingCode.CHECKPOINT_KEY_UNKNOWN
                }?.anchorHash ?: chainId.root
        }
    }
}
